package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.WordClass
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * The Tutor reply schema (AD-5, AD-24) as a Gemini structured-output response schema
 * (OpenAPI-subset JSON Schema). Every field is required; the model must still write unused
 * parts as empty strings, empty lists, or null where the schema allows it.
 */
internal fun buildTutorReplyResponseSchema(): JsonObject =
    buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putJsonObject("text") { put("type", "STRING") }
            putJsonObject("pinned") { put("type", "STRING") }
            putJsonObject("topic") { put("type", "STRING") }
            putJsonObject("targetWords") { stringArraySchema() }
            putJsonObject("items") { arraySchema(itemSchema()) }
            putJsonObject("grades") { arraySchema(gradeSchema()) }
            putJsonObject("words") { arraySchema(wordSchema()) }
        }
        putStringArray("required", REQUIRED_FIELDS)
    }

private val REQUIRED_FIELDS =
    listOf(
        "text", "pinned", "topic", "targetWords", "items", "grades", "words",
    )

/** The suggestion reply: two string lists. */
internal fun buildSuggestionResponseSchema(): JsonObject =
    buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putJsonObject("topics") { stringArraySchema() }
            putJsonObject("focuses") { stringArraySchema() }
        }
        putStringArray("required", listOf("topics", "focuses"))
    }

private fun itemSchema(): JsonObject =
    buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putJsonObject("id") { put("type", "STRING") }
            putJsonObject("level") {
                put("type", "STRING")
                putJsonArray("enum") { Level.entries.forEach { add(JsonPrimitive(it.code)) } }
            }
        }
        putStringArray("required", listOf("id", "level"))
    }

private fun gradeSchema(): JsonObject =
    buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putJsonObject("itemId") { put("type", "STRING") }
            putJsonObject("correct") { put("type", "BOOLEAN") }
            putJsonObject("score") {
                put("type", "INTEGER")
                put("nullable", true)
            }
            putJsonObject("correctAnswer") { put("type", "STRING") }
            putJsonObject("userAnswer") { put("type", "STRING") }
            putJsonObject("reason") { put("type", "STRING") }
            putJsonObject("mistakeCategory") {
                put("type", "STRING")
                put("nullable", true)
                putJsonArray(
                    "enum",
                ) { MistakeCategory.entries.forEach {
                        add(JsonPrimitive(it.code))
                    } }
            }
        }
        putStringArray(
            "required",
            listOf(
                "itemId",
                "correct",
                "score",
                "correctAnswer",
                "userAnswer",
                "reason",
                "mistakeCategory",
            ),
        )
    }

private fun wordSchema(): JsonObject =
    buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putJsonObject("normalForm") { put("type", "STRING") }
            putJsonObject("wordClass") {
                put("type", "STRING")
                putJsonArray("enum") { WordClass.entries.forEach { add(JsonPrimitive(it.code)) } }
            }
        }
        putStringArray("required", listOf("normalForm", "wordClass"))
    }

private fun JsonObjectBuilder.stringArraySchema() {
    put("type", "ARRAY")
    putJsonObject("items") { put("type", "STRING") }
}

private fun JsonObjectBuilder.arraySchema(itemSchema: JsonObject) {
    put("type", "ARRAY")
    put("items", itemSchema)
}

private fun JsonObjectBuilder.putStringArray(
    name: String,
    values: List<String>,
) {
    putJsonArray(name) { values.forEach { add(JsonPrimitive(it)) } }
}
