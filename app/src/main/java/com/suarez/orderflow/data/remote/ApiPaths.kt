package com.suarez.orderflow.data.remote

/**
 * Central place to adjust API paths when the backend is mounted under a prefix
 * (e.g., "/api").
 */
object ApiPaths {
    /**
     * Set this to your backend prefix if applicable (common values: "api", "api/v1").
     * Keep empty string to hit root paths ("/orders").
     */
    const val PREFIX = "api"

    fun path(relative: String): String =
        if (PREFIX.isBlank()) relative.trimStart('/')
        else "${PREFIX.trimEnd('/')}/${relative.trimStart('/')}"
}

