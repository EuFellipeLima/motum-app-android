package dev.felima.motum.data.repository

enum class SchemaCompatibility {
    COMPATIBLE, NEWER_UNSUPPORTED, OLDER_UNSUPPORTED
}

fun checkSchemaCompatibility(
    remoteVersion: Int,
    supportedVersion: Int = MotumRepository.SUPPORTED_SCHEMA_VERSION
): SchemaCompatibility = when {
    remoteVersion > supportedVersion -> SchemaCompatibility.NEWER_UNSUPPORTED
    remoteVersion < supportedVersion -> SchemaCompatibility.OLDER_UNSUPPORTED
    else -> SchemaCompatibility.COMPATIBLE
}