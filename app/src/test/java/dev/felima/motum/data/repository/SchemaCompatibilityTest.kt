package dev.felima.motum.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class SchemaCompatibilityTest {

    @Test
    fun `checkSchemaCompatibility returns NEWER_UNSUPPORTED when remote schema is newer`() {
        assertEquals(
            SchemaCompatibility.NEWER_UNSUPPORTED,
            checkSchemaCompatibility(remoteVersion = 3, supportedVersion = 2)
        )
    }

    @Test
    fun `checkSchemaCompatibility returns OLDER_UNSUPPORTED when remote schema is older`() {
        assertEquals(
            SchemaCompatibility.OLDER_UNSUPPORTED,
            checkSchemaCompatibility(remoteVersion = 1, supportedVersion = 2)
        )
    }

    @Test
    fun `checkSchemaCompatibility returns COMPATIBLE when remote schema matches supported`() {
        assertEquals(
            SchemaCompatibility.COMPATIBLE,
            checkSchemaCompatibility(remoteVersion = 2, supportedVersion = 2)
        )
    }

    @Test
    fun `checkSchemaCompatibility returns OLDER_UNSUPPORTED for invalid negative schema`() {
        assertEquals(
            SchemaCompatibility.OLDER_UNSUPPORTED,
            checkSchemaCompatibility(remoteVersion = -1, supportedVersion = 2)
        )
    }
}