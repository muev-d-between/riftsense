package io.github.riftsense.core.data

import java.io.File
import java.security.MessageDigest

object ManifestVerifier {
    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }

    fun verify(bytes: ByteArray, expectedSha256: String): Boolean =
        sha256(bytes).equals(expectedSha256, ignoreCase = true)

    fun verify(file: File, expectedSha256: String): Boolean =
        file.isFile && verify(file.readBytes(), expectedSha256)
}
