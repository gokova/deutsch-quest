package com.gokova.deutschquest.core.security

/**
 * Keeps the user's AI key encrypted at rest (INV-5). Implementations never log the key (INV-7).
 */
interface ApiKeyStore {
    /**
     * The stored key, or null when none is stored or the stored bytes cannot be decrypted.
     * The Android store also returns null when the file cannot be read; the iOS store throws
     * when the Keychain itself cannot be read (for example while locked).
     */
    suspend fun load(): String?

    /** Stores [key], replacing any earlier key. */
    suspend fun save(key: String)

    /** Removes the stored key. Does nothing when none is stored. */
    suspend fun clear()
}
