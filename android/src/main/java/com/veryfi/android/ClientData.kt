package com.veryfi.android

data class ClientData(
    /**
     * clientId the [String] provided by Veryfi.
     */
    val clientId: String,
    /**
     * clientSecret the [String] provided by Veryfi.
     */
    val clientSecret: String,
    /**
     * username the [String] provided by Veryfi. Required for legacy API keys;
     * may be null for client-scoped API keys (those starting with `vrfk_`).
     */
    val username: String?,
    /**
     * apiKey the [String] provided by Veryfi. Either a client-scoped key
     * (starting with `vrfk_`, recommended) or a legacy user API key.
     */
    val apiKey: String,
    /**
     * apiVersion [Int] value of current api version by default 8.
     */
    val apiVersion: Int
) {
    init {
        require(isClientScopedApiKey(apiKey) || !username.isNullOrEmpty()) {
            "username is required for legacy API keys (keys that don't start with $CLIENT_SCOPED_API_KEY_PREFIX)"
        }
        require(!isClientScopedApiKey(apiKey) || apiVersion == CLIENT_SCOPED_API_KEY_API_VERSION) {
            "Client-scoped ($CLIENT_SCOPED_API_KEY_PREFIX) API keys only work with API v$CLIENT_SCOPED_API_KEY_API_VERSION"
        }
    }

    /**
     * The value of the Authorization header for this client's credentials.
     * Client-scoped keys (`vrfk_...`) use `Bearer <apiKey>`; legacy keys use `apikey <username>:<apiKey>`.
     */
    fun authorizationHeader(): String =
        if (isClientScopedApiKey(apiKey)) "Bearer $apiKey" else "apikey $username:$apiKey"

    companion object {
        /**
         * Prefix of client-scoped API keys.
         */
        const val CLIENT_SCOPED_API_KEY_PREFIX = "vrfk_"

        /**
         * The only API version that accepts client-scoped API keys.
         */
        const val CLIENT_SCOPED_API_KEY_API_VERSION = 8

        /**
         * @return true when [apiKey] is a client-scoped key, which authenticates with a Bearer token and no username.
         */
        fun isClientScopedApiKey(apiKey: String): Boolean =
            apiKey.startsWith(CLIENT_SCOPED_API_KEY_PREFIX)
    }
}
