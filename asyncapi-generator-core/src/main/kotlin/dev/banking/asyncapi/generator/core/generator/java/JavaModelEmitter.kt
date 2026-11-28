package dev.banking.asyncapi.generator.core.generator.java

import dev.banking.asyncapi.generator.core.generator.configuration.QualifiedTypeName
import dev.banking.asyncapi.generator.core.generator.java.model.JavaClassTemplate
import dev.banking.asyncapi.generator.core.generator.java.model.JavaRecordTemplate
import dev.banking.asyncapi.generator.core.generator.jvm.ConstraintAnnotationMapper
import dev.banking.asyncapi.generator.core.generator.jvm.DocComments
import dev.banking.asyncapi.generator.core.generator.jvm.JsonPropertyAccessAnnotationMapper
import dev.banking.asyncapi.generator.core.generator.jvm.SourceAnnotation
import dev.banking.asyncapi.generator.core.generator.jvm.SourceLiteralEscaper
import dev.banking.asyncapi.generator.core.generator.jvm.imports
import dev.banking.asyncapi.generator.core.generator.output.GeneratedArtifact
import dev.banking.asyncapi.generator.core.generator.output.GeneratedArtifactKind
import dev.banking.asyncapi.generator.core.generator.output.GenerationResult
import dev.banking.asyncapi.generator.core.generator.output.TemplateRenderer
import dev.banking.asyncapi.generator.core.generator.sourcemodel.Constraints
import dev.banking.asyncapi.generator.core.generator.sourcemodel.EnumModel
import dev.banking.asyncapi.generator.core.generator.sourcemodel.ModelDefinition
import dev.banking.asyncapi.generator.core.generator.sourcemodel.ModelEmitter
import dev.banking.asyncapi.generator.core.generator.sourcemodel.ObjectModel
import dev.banking.asyncapi.generator.core.generator.sourcemodel.OpenObjectModel
import dev.banking.asyncapi.generator.core.generator.sourcemodel.PropertyDefinition
import dev.banking.asyncapi.generator.core.generator.sourcemodel.TypeRef
import dev.banking.asyncapi.generator.core.generator.sourcemodel.UnionModel
import dev.banking.asyncapi.generator.core.generator.sourcemodel.cascadesValidation
import dev.banking.asyncapi.generator.core.generator.sourcemodel.rejectReservedNames

/**
 * Renders payload models as Java sources: classes or records, enums, and interfaces for unions.
 *
 * Java has no type alias, so an open object gets no source and references to it are `Object`.
 *
 * @param javaModelType Whether objects become classes or records.
 * @param annotation Annotation added to every object class or record; null for none.
 */
internal class JavaModelEmitter(
    private val javaModelType: JavaModelType = JavaModelType.CLASS,
    private val annotation: QualifiedTypeName? = null,
) : ModelEmitter {
    private val templates = TemplateRenderer("java", GeneratedArtifactKind.SOURCE)

    override fun emit(models: List<ModelDefinition>): GenerationResult {
        models
            .filterNot { model -> model is OpenObjectModel }
            .rejectReservedNames("Java", reservedTypeNames + listOfNotNull(annotation?.simpleName))
        return GenerationResult(
            models.mapNotNull { model ->
                when (model) {
                    is ObjectModel ->
                        when (javaModelType) {
                            JavaModelType.CLASS -> render(model, "javaClass.mustache", javaClass(model))
                            JavaModelType.RECORD -> render(model, "javaRecord.mustache", javaRecord(model))
                        }
                    is EnumModel -> render(model, "javaEnum.mustache", javaEnum(model))
                    is UnionModel -> render(model, "javaInterface.mustache", javaInterface(model))
                    is OpenObjectModel -> null
                }
            },
        )
    }

    private fun javaClass(model: ObjectModel): JavaClassTemplate {
        val properties = model.properties.map(::property)
        val fields =
            properties.mapIndexed { index, property ->
                property.templateFields(last = index == properties.lastIndex) +
                    mapOf("getterName" to property.accessorName("get"), "setterName" to property.accessorName("set"))
            }
        return JavaClassTemplate(
            packageName = model.packageName,
            className = model.name,
            classDocLines = DocComments.toJavaDocLines(model.description),
            fields = fields,
            allFields = fields,
            imports = imports(model, properties, "java.util.Objects"),
            implementsClause = implementsClause(model),
            classAnnotations = classAnnotations(model),
        )
    }

    private fun javaRecord(model: ObjectModel): JavaRecordTemplate {
        val properties = model.properties.map(::property)
        return JavaRecordTemplate(
            packageName = model.packageName,
            className = model.name,
            classDocLines = DocComments.toJavaDocLines(model.description),
            fields =
                properties.mapIndexed { index, property ->
                    val last = index == properties.lastIndex
                    property.templateFields(last) +
                        mapOf(
                            "componentSeparator" to if (last) "" else ",",
                            "componentSpacer" to if (last) "" else "\n",
                        )
                },
            imports = imports(model, properties),
            implementsClause = implementsClause(model),
            classAnnotations = classAnnotations(model),
        )
    }

    private fun property(definition: PropertyDefinition): JavaProperty {
        // Java generates no type for an open object, so a property of one takes nothing from its schema.
        val property =
            if ((definition.type as? TypeRef.Named)?.isOpenObject == true) {
                definition.copy(nullable = false, description = null, access = null, constraints = Constraints.None)
            } else {
                definition
            }
        val type = property.type.withoutOpenObjects()
        val wireName = property.wireName.takeIf { it != property.identifier }?.let(SourceLiteralEscaper::forJava)
        val jsonProperty = JsonPropertyAccessAnnotationMapper.annotationFor(property.access, wireName)
        val annotations =
            buildList {
                if (wireName != null) jsonProperty?.let(::add)
                addAll(ConstraintAnnotationMapper.buildAnnotations(property.constraints, SourceLiteralEscaper::forJava))
                if (wireName == null) jsonProperty?.let(::add)
                if (property.required && !property.nullable) add(NOT_NULL)
                if (type.cascadesValidation) add(VALID)
            }
        return JavaProperty(
            name = property.identifier,
            type = type,
            description = DocComments.toJavaDocLines(property.description),
            annotations = annotations.map { it.render() },
            annotationImports = annotations.flatMap(SourceAnnotation::imports),
        )
    }

    private fun imports(
        model: ObjectModel,
        properties: List<JavaProperty>,
        vararg fixedImports: String,
    ): List<String> {
        val typeImports =
            properties.flatMap { it.type.imports(model.packageName, model.name, "java.util.List", "java.util.Map") }
        val annotationImports = properties.flatMap { it.annotationImports }
        return (
            fixedImports.toList() + "java.io.Serializable" + typeImports + annotationImports +
                listOfNotNull(annotation?.value) +
                // Jackson refuses to serialize a bean without properties unless the class carries an
                // annotation of its own.
                listOf("com.fasterxml.jackson.annotation.JsonIgnoreProperties").filter { model.properties.isEmpty() }
        ).distinct()
            .sorted()
    }

    private fun implementsClause(model: ObjectModel): String =
        " implements " + (model.unions + "Serializable").joinToString(", ")

    private fun classAnnotations(model: ObjectModel): List<String> =
        listOfNotNull(annotation?.let { "@${it.simpleName}" }) +
            if (model.properties.isEmpty()) listOf("@JsonIgnoreProperties(ignoreUnknown = true)") else emptyList()

    private fun javaEnum(model: EnumModel) =
        mapOf(
            "packageName" to model.packageName,
            "name" to model.name,
            "description" to DocComments.toJavaDocLines(model.description),
            "hasDescription" to DocComments.toJavaDocLines(model.description).isNotEmpty(),
            "hasJsonValues" to model.constants.any { it.jsonValue != null },
            "values" to model.constants.map { it.copy(jsonValue = it.jsonValue?.let(SourceLiteralEscaper::forJava)) },
        )

    private fun javaInterface(model: UnionModel) =
        mapOf(
            "packageName" to model.packageName,
            "interfaceName" to model.name,
            "description" to DocComments.toJavaDocLines(model.description),
            "hasDescription" to DocComments.toJavaDocLines(model.description).isNotEmpty(),
            "discriminator" to model.discriminator?.let(SourceLiteralEscaper::forJava),
            "deduction" to model.deduction,
            "hasTypeInfo" to (model.discriminator != null || model.deduction),
            "hasDiscriminator" to (model.discriminator != null),
            "hasSubTypes" to model.subtypes.isNotEmpty(),
            "subTypes" to
                model.subtypes.mapIndexed { index, subtype ->
                    mapOf(
                        "type" to subtype.type,
                        "name" to SourceLiteralEscaper.forJava(subtype.name),
                        "last" to (index == model.subtypes.lastIndex),
                    )
                },
        )

    private fun render(
        model: ModelDefinition,
        templateName: String,
        data: Any,
    ): GeneratedArtifact = templates.render(model.packageName, "${model.name}.java", templateName, data)

    /**
     * A class or record property, ready for the template.
     *
     * @property name the property identifier
     * @property type the property type
     * @property description the Javadoc lines
     * @property annotations the annotations as source text
     * @property annotationImports the imports the annotations need
     */
    private data class JavaProperty(
        val name: String,
        val type: TypeRef,
        val description: List<String>,
        val annotations: List<String>,
        val annotationImports: List<String>,
    ) {
        fun accessorName(prefix: String): String = prefix + name.replaceFirstChar { it.uppercase() }

        fun templateFields(last: Boolean): Map<String, Any?> =
            mapOf(
                "name" to name,
                "type" to typeName(type),
                "docFirstLine" to description.firstOrNull(),
                "docTailLines" to description.drop(1),
                "last" to last,
                "annotations" to annotations,
            )
    }

    companion object {
        private val NOT_NULL = SourceAnnotation("jakarta.validation.constraints.NotNull")
        private val VALID = SourceAnnotation("jakarta.validation.Valid")

        /**
         * Types that generated Java models use without qualification: the `java.lang` and `java.util`
         * types of the class bodies, the scalar, collection, and date types, and the Jackson and
         * Jakarta Validation annotations.
         */
        private val reservedTypeNames =
            setOf(
                "String",
                "Integer",
                "Long",
                "Float",
                "Double",
                "Boolean",
                "Object",
                "Override",
                "StringBuilder",
                "Serializable",
                "Objects",
                "List",
                "Map",
                "UUID",
                "LocalDate",
                "LocalTime",
                "OffsetDateTime",
                "BigDecimal",
                "NotNull",
                "JsonProperty",
                "JsonIgnoreProperties",
                "JsonTypeInfo",
                "JsonSubTypes",
                "Access",
                "Valid",
                "Size",
                "Pattern",
                "Min",
                "Max",
                "DecimalMin",
                "DecimalMax",
                "Email",
            )

        /** The Java source name of [type]. */
        internal fun typeName(type: TypeRef): String =
            when (type) {
                is TypeRef.Scalar ->
                    when (type) {
                        TypeRef.Scalar.STRING -> "String"
                        TypeRef.Scalar.UUID -> "UUID"
                        TypeRef.Scalar.DATE -> "LocalDate"
                        TypeRef.Scalar.TIME -> "LocalTime"
                        TypeRef.Scalar.DATE_TIME -> "OffsetDateTime"
                        TypeRef.Scalar.INT32 -> "Integer"
                        TypeRef.Scalar.INT64 -> "Long"
                        TypeRef.Scalar.FLOAT -> "Float"
                        TypeRef.Scalar.DOUBLE -> "Double"
                        TypeRef.Scalar.DECIMAL -> "BigDecimal"
                        TypeRef.Scalar.BOOLEAN -> "Boolean"
                        TypeRef.Scalar.ANY -> "Object"
                    }
                is TypeRef.ListOf -> "List<${typeName(type.element)}>"
                is TypeRef.MapOf -> "Map<String, ${typeName(type.value)}>"
                is TypeRef.Named -> if (type.isOpenObject) "Object" else type.name
                is TypeRef.External -> type.name
            }

        /** This type with open objects replaced by `Object`, which needs no import. */
        internal fun TypeRef.withoutOpenObjects(): TypeRef =
            when (this) {
                is TypeRef.Named -> if (isOpenObject) TypeRef.Scalar.ANY else this
                is TypeRef.ListOf -> TypeRef.ListOf(element.withoutOpenObjects())
                is TypeRef.MapOf -> TypeRef.MapOf(value.withoutOpenObjects())
                is TypeRef.Scalar, is TypeRef.External -> this
            }
    }
}
