package dev.banking.asyncapi.generator.core.generator.kotlin.model

/**
 * Template context for a Kotlin data class.
 *
 * @property packageName the package of the class
 * @property className the class name
 * @property classDocLines the documentation lines of the class
 * @property fields the template fields of each property, in contract order
 * @property hasFields whether the class has properties
 * @property hasClassDoc whether the class has documentation of its own
 * @property hasDocumentedFields whether any property has documentation
 * @property hasDoc whether the class gets a doc comment at all
 * @property imports the sorted imports
 * @property hasImports whether the class has imports
 * @property implementsClause the supertype clause, or empty
 * @property classAnnotations the annotations on the class
 */
internal data class KotlinClassTemplate(
    val packageName: String,
    val className: String,
    val classDocLines: List<String>,
    val fields: List<Map<String, Any?>>,
    val hasFields: Boolean = fields.isNotEmpty(),
    val hasClassDoc: Boolean = classDocLines.isNotEmpty(),
    val hasDocumentedFields: Boolean = fields.any { it["docFirstLine"] != null },
    val hasDoc: Boolean = hasClassDoc || hasDocumentedFields,
    val imports: List<String> = emptyList(),
    val hasImports: Boolean = imports.isNotEmpty(),
    val implementsClause: String = "",
    val classAnnotations: List<String> = emptyList(),
)
