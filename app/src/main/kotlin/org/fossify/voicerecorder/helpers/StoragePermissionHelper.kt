package org.fossify.voicerecorder.helpers

data class PersistedGrant(
    val uri: String,
    val isReadPermission: Boolean,
    val isWritePermission: Boolean
)

enum class FolderPickResult {
    ALLOWED,
    RESTRICTED_FOLDER,
    MISSING_PERSISTED_GRANT
}

object StoragePermissionHelper {
    private val RESTRICTED_TOP_LEVEL_DIRS = setOf("download", "android")

    fun normalizePath(path: String): String {
        val trimmed = path.trimEnd('/')
        return if (trimmed.isEmpty() && path.startsWith("/")) "/" else trimmed
    }

    /**
     * On Android 11+ (API 30+), Android's Storage Access Framework forbids granting persisted
     * tree access to storage roots, the root Download directory, and the Android directory
     * (including Android/data and Android/obb on Android 13+).
     * Subfolders inside Download (e.g., Download/Recordings) ARE grantable via SAF.
     */
    fun isRestrictedSafRootPath(path: String, storageRoots: Collection<String>): Boolean {
        val normalizedPath = normalizePath(path)
        if (normalizedPath.isEmpty()) return true

        val matchedRoot = storageRoots
            .map { normalizePath(it) }
            .filter { it.isNotEmpty() }
            .sortedByDescending { it.length }
            .firstOrNull { root ->
                normalizedPath.equals(root, ignoreCase = true) ||
                    normalizedPath.startsWith("$root/", ignoreCase = true)
            } ?: return false

        if (normalizedPath.equals(matchedRoot, ignoreCase = true)) {
            return true
        }

        val relative = normalizedPath.substring(matchedRoot.length + 1)
        val segments = relative.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty()) return true

        val first = segments[0].lowercase()
        if (segments.size == 1 && first in RESTRICTED_TOP_LEVEL_DIRS) {
            return true
        }
        if (first == "android") {
            return true
        }
        return false
    }

    fun hasPersistedReadWritePermission(
        expectedTreeUri: String,
        persistedGrants: Collection<PersistedGrant>
    ): Boolean {
        if (expectedTreeUri.isEmpty()) return false
        return persistedGrants.any { grant ->
            grant.uri == expectedTreeUri && grant.isReadPermission && grant.isWritePermission
        }
    }

    fun evaluatePickedFolder(
        isRPlus: Boolean,
        path: String,
        storageRoots: Collection<String>,
        isAccessibleWithSaf: Boolean,
        hasPersistedGrant: Boolean
    ): FolderPickResult {
        if (!isRPlus) return FolderPickResult.ALLOWED
        if (isRestrictedSafRootPath(path, storageRoots) || !isAccessibleWithSaf) {
            return FolderPickResult.RESTRICTED_FOLDER
        }
        if (!hasPersistedGrant) {
            return FolderPickResult.MISSING_PERSISTED_GRANT
        }
        return FolderPickResult.ALLOWED
    }

    fun resolveInitialPickerPath(
        currentPath: String,
        defaultPath: String,
        isRPlus: Boolean,
        storageRoots: Collection<String>
    ): String {
        if (isRPlus && isRestrictedSafRootPath(currentPath, storageRoots)) {
            return defaultPath
        }
        return currentPath
    }
}
