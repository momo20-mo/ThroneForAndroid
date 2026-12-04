package io.nekohasekai.sagernet.outbound.config

import io.nekohasekai.sagernet.outbound.json.JsonArray
import io.nekohasekai.sagernet.outbound.json.JsonInput
import io.nekohasekai.sagernet.outbound.json.JsonObject

/**
 * Parses and normalizes custom DNS server JSON input.
 * Accepts a single JSON object `{...}`, a JSON array `[{...}, ...]`, or brace-wrapped objects `{ {...}, {...} }`.
 */
object CustomDnsServerInput {

    /**
     * Converts a top-level `{ { ... }, { ... } }` shorthand into `[ { ... }, { ... } ]` while keeping every
     * character index identical so editor spans remain exact. Normal `{ "key": ... }` objects are returned unchanged.
     */
    @JvmStatic
    fun normalizeBraceList(text: String): String {
        val openIndex = skipTrivia(text, 0)
        if (openIndex >= text.length || text[openIndex] != '{') return text
        val innerFirst = skipTrivia(text, openIndex + 1)
        if (innerFirst >= text.length || text[innerFirst] != '{') return text

        val chars = text.toCharArray()
        chars[openIndex] = '['
        val closeIndex = findMatchingBrace(text, openIndex)
        if (closeIndex >= 0 && skipTrivia(text, closeIndex + 1) >= text.length) {
            chars[closeIndex] = ']'
        }
        return String(chars)
    }

    /** Parses all valid custom DNS server objects (each requiring non-blank string `tag` and `type`). */
    @JvmStatic
    fun parseServers(raw: String): List<JsonObject> {
        if (raw.isBlank()) return emptyList()
        val normalized = normalizeBraceList(raw)
        return when (val value = JsonInput.parseValue(normalized)) {
            is JsonObject -> listOfNotNull(value.takeIf(::hasRequiredFields))
            is JsonArray -> value.mapNotNull { (it as? JsonObject)?.takeIf(::hasRequiredFields) }
            else -> emptyList()
        }
    }

    private fun hasRequiredFields(obj: JsonObject): Boolean =
        obj.string("tag").isNotBlank() && obj.string("type").isNotBlank()

    private fun skipTrivia(text: String, start: Int): Int {
        var pos = start
        while (pos < text.length) {
            val c = text[pos]
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++
                continue
            }
            if (c == '/' && pos + 1 < text.length) {
                val next = text[pos + 1]
                if (next == '/') {
                    pos += 2
                    while (pos < text.length && text[pos] != '\n') pos++
                    continue
                }
                if (next == '*') {
                    pos += 2
                    while (pos + 1 < text.length && !(text[pos] == '*' && text[pos + 1] == '/')) pos++
                    pos = if (pos + 1 < text.length) pos + 2 else text.length
                    continue
                }
            }
            break
        }
        return pos
    }

    private fun findMatchingBrace(text: String, openIndex: Int): Int {
        var depth = 0
        var pos = openIndex
        while (pos < text.length) {
            when (val c = text[pos]) {
                '"' -> {
                    pos++
                    while (pos < text.length) {
                        val sc = text[pos]
                        if (sc == '\\') {
                            pos += 2
                        } else if (sc == '"') {
                            pos++
                            break
                        } else {
                            pos++
                        }
                    }
                }

                '/' -> {
                    if (pos + 1 < text.length && text[pos + 1] == '/') {
                        pos += 2
                        while (pos < text.length && text[pos] != '\n') pos++
                    } else if (pos + 1 < text.length && text[pos + 1] == '*') {
                        pos += 2
                        while (pos + 1 < text.length && !(text[pos] == '*' && text[pos + 1] == '/')) pos++
                        pos = if (pos + 1 < text.length) pos + 2 else text.length
                    } else {
                        pos++
                    }
                }

                '{' -> {
                    depth++
                    pos++
                }

                '}' -> {
                    depth--
                    if (depth == 0) return pos
                    pos++
                }

                else -> pos++
            }
        }
        return -1
    }
}
