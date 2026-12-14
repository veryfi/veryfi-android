package com.veryfi.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClientDataTest {

    private fun clientData(username: String?, apiKey: String) =
        ClientData("clientId", "clientSecret", username, apiKey, 8)

    @Test
    fun clientScopedKeyUsesBearerHeader() {
        val data = clientData(null, "vrfk_abc123")
        assertEquals("Bearer vrfk_abc123", data.authorizationHeader())
    }

    @Test
    fun clientScopedKeyIgnoresUsername() {
        val data = clientData("username", "vrfk_abc123")
        assertEquals("Bearer vrfk_abc123", data.authorizationHeader())
    }

    @Test
    fun legacyKeyUsesApikeyHeader() {
        val data = clientData("username", "apiKey")
        assertEquals("apikey username:apiKey", data.authorizationHeader())
    }

    @Test
    fun prefixMustBeAtStartOfKey() {
        val data = clientData("username", "xvrfk_abc123")
        assertEquals("apikey username:xvrfk_abc123", data.authorizationHeader())
        assertFalse(ClientData.isClientScopedApiKey("xvrfk_abc123"))
        assertFalse(ClientData.isClientScopedApiKey("VRFK_abc123"))
        assertTrue(ClientData.isClientScopedApiKey("vrfk_abc123"))
    }

    @Test
    fun legacyKeyRequiresUsername() {
        assertThrows(IllegalArgumentException::class.java) { clientData(null, "apiKey") }
        assertThrows(IllegalArgumentException::class.java) { clientData("", "apiKey") }
        assertThrows(IllegalArgumentException::class.java) { clientData(null, "xvrfk_abc123") }
    }
}
