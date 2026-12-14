package com.veryfi.android

/**
 * Factory for creating instances of [Client].
 */
object VeryfiClientFactory {
    /**
     * Creates an instance of [Client].
     * @param clientId the [String] provided by Veryfi.
     * @param clientSecret the [String] provided by Veryfi.
     * @param username the [String] provided by Veryfi. Required for legacy API keys;
     * may be null for client-scoped API keys (those starting with `vrfk_`).
     * @param apiKey the [String] provided by Veryfi: a client-scoped key (`vrfk_...`, recommended) or a legacy API key.
     * @param apiVersion [Int] api version to use by default 8.
     * @return the new instance.
     * @throws IllegalArgumentException if [apiKey] is a legacy key and [username] is null or empty,
     * or if [apiKey] is a client-scoped key and [apiVersion] is not 8.
     */
    fun createClient(
        clientId: String,
        clientSecret: String,
        username: String?,
        apiKey: String,
        apiVersion: Int = 8
    ): Client {
        return ClientImpl(ClientData(clientId, clientSecret, username, apiKey, apiVersion))
    }

    /**
     * Creates an instance of [Client] authenticated with a client-scoped API key (`vrfk_...`),
     * which needs no username.
     * @param clientId the [String] provided by Veryfi.
     * @param clientSecret the [String] provided by Veryfi.
     * @param apiKey the client-scoped API key [String] provided by Veryfi, starting with `vrfk_`.
     * @param apiVersion [Int] api version to use by default 8.
     * @return the new instance.
     * @throws IllegalArgumentException if [apiKey] is not a client-scoped key, or [apiVersion] is not 8.
     */
    fun createClient(
        clientId: String,
        clientSecret: String,
        apiKey: String,
        apiVersion: Int = 8
    ): Client {
        return ClientImpl(ClientData(clientId, clientSecret, null, apiKey, apiVersion))
    }
}
