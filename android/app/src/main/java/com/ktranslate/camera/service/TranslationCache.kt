package com.ktranslate.camera.service

import com.ktranslate.camera.model.TranslationResult

interface TranslationCache {
    fun get(key: String): TranslationResult?
    fun put(key: String, value: TranslationResult)
}

class InMemoryTranslationCache : TranslationCache {
    private val storage = mutableMapOf<String, TranslationResult>()

    override fun get(key: String): TranslationResult? = storage[key]

    override fun put(key: String, value: TranslationResult) {
        storage[key] = value
    }
}
