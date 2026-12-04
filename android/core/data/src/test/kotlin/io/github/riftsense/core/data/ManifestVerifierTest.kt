package io.github.riftsense.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManifestVerifierTest {

    @Test
    fun sha256MatchesKnownBytes() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            ManifestVerifier.sha256("abc".encodeToByteArray()),
        )
    }

    @Test
    fun verifyRejectsDifferentPayload() {
        val bytes = "payload".encodeToByteArray()
        assertTrue(ManifestVerifier.verify(bytes, ManifestVerifier.sha256(bytes)))
        assertFalse(
            ManifestVerifier.verify(
                bytes,
                "0000000000000000000000000000000000000000000000000000000000000000",
            ),
        )
    }
}
