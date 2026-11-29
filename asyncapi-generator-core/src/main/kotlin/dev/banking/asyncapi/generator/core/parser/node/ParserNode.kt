package dev.banking.asyncapi.generator.core.parser.node

import dev.banking.asyncapi.generator.core.context.AsyncApiContext
import dev.banking.asyncapi.generator.core.parser.version.AsyncApiParserProfile
import dev.banking.asyncapi.generator.core.source.DocumentArray
import dev.banking.asyncapi.generator.core.source.DocumentNode
import dev.banking.asyncapi.generator.core.source.DocumentObject
import dev.banking.asyncapi.generator.core.source.toValue
import kotlin.reflect.typeOf

/**
 * Wraps a [DocumentNode] with its source path, navigation address, and parser context.
 *
 * Provides type-safe navigation via [expectObject], [expectArray], and [expect].
 *
 * @param label how diagnostics name this node: its member name, its index after its parent's label,
 *   or the display path of a document root
 * @param node the underlying document value
 * @param address collision-safe identity within the source document
 * @param context shared parser context for registration and diagnostics
 * @param profile AsyncAPI version profile for member policy enforcement, or null for default
 */
internal class ParserNode(
    val label: String,
    val node: DocumentNode,
    val address: NodeAddress,
    val context: AsyncApiContext,
    val profile: AsyncApiParserProfile? = null,
) {
    val path: String
        get() = address.displayPath

    internal val sourceLocation
        get() = node.location.copy(path = address.documentPath)

    /** Where this node is declared: the key line of a member, the start of any other node. */
    internal val declarationLocation
        get() = context.nodeLocations.location(address)?.copy(path = address.documentPath) ?: sourceLocation

    internal fun member(
        name: String,
        node: DocumentNode,
    ): ParserNode = ParserNode(name, node, address.member(name), context, profile)

    internal fun index(
        index: Int,
        node: DocumentNode,
    ): ParserNode = ParserNode("$label[$index]", node, address.index(index), context, profile)

    fun withProfile(profile: AsyncApiParserProfile): ParserNode = ParserNode(label, node, address, context, profile)

    fun expectObject(): ParserObjectNode =
        ParserObjectNode(
            parserNode = this,
            documentObject =
                node as? DocumentObject
                    ?: ParserValueExpectation.unexpectedType(
                        node = node,
                        expectedType = typeOf<Map<String, Any?>>(),
                        address = address,
                        context = context,
                    ),
        )

    fun expectArray(): ParserArrayNode =
        ParserArrayNode(
            parserNode = this,
            documentArray =
                node as? DocumentArray
                    ?: ParserValueExpectation.unexpectedType(
                        node = node,
                        expectedType = typeOf<List<Any?>>(),
                        address = address,
                        context = context,
                    ),
        )

    // ParserValueExpectation.expect checks the value against typeOf<T>() and fails otherwise, so the cast holds.
    @Suppress("UNCHECKED_CAST")
    inline fun <reified T> expect(): T =
        ParserValueExpectation.expect(
            node = node,
            expectedType = typeOf<T>(),
            address = address,
            context = context,
        ) as T

    fun toPlainValue(): Any? = node.toValue()
}
