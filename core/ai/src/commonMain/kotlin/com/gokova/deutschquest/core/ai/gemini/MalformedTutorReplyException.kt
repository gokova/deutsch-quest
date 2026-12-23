package com.gokova.deutschquest.core.ai.gemini

/** Thrown for a reply that does not match the schema; the provider maps this to `Malformed`. */
internal class MalformedTutorReplyException(message: String) : Exception(message)
