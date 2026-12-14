package com.veryfi.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClientDataTest {

    private fun clientData(username: String?, apiKey: String, apiVersion: Int = 8) =
        ClientData("clientId", "clientSecret", username, apiKey, apiVersion)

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

    @Test
    fun clientScopedKeyRejectsApiVersionOtherThan8() {
        val error = assertThrows(IllegalArgumentException::class.java) { clientData(null, "vrfk_abc123", 7) }
        assertEquals("Client-scoped (vrfk_) API keys only work with API v8", error.message)
    }

    @Test
    fun clientScopedKeyWorksWithApiVersion8() {
        assertEquals("Bearer vrfk_abc123", clientData(null, "vrfk_abc123", 8).authorizationHeader())
    }

    @Test
    fun legacyKeyStillWorksWithApiVersion7() {
        val data = clientData("username", "apiKey", 7)
        assertEquals(7, data.apiVersion)
        assertEquals("apikey username:apiKey", data.authorizationHeader())
    }
}
