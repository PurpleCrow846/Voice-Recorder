package org.fossify.voicerecorder.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoragePermissionHelperTest {
    private val roots = listOf("/storage/emulated/0", "/storage/1234-5678")

    @Test
    fun rejectsDownloadRootAndroidRootAndStorageRoot() {
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0", roots))
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/", roots))
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Download", roots))
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Download/", roots))
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Android", roots))
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Android/data", roots))
        assertTrue(StoragePermissionHelper.isRestrictedSafRootPath("/storage/1234-5678/Download", roots))
    }

    @Test
    fun allowsNormalFoldersAndDownloadSubfolders() {
        assertFalse(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Recordings", roots))
        assertFalse(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Music/Recordings", roots))
        assertFalse(StoragePermissionHelper.isRestrictedSafRootPath("/storage/emulated/0/Download/Recordings", roots))
        assertFalse(StoragePermissionHelper.isRestrictedSafRootPath("/storage/1234-5678/Recordings", roots))
    }

    @Test
    fun requiresBothReadAndWritePersistedGrant() {
        val expected = "content://com.android.externalstorage.documents/tree/primary%3AMusic"
        assertFalse(
            StoragePermissionHelper.hasPersistedReadWritePermission(
                expected,
                listOf(PersistedGrant(expected, isReadPermission = true, isWritePermission = false))
            )
        )
        assertFalse(
            StoragePermissionHelper.hasPersistedReadWritePermission(
                expected,
                listOf(PersistedGrant("content://other", isReadPermission = true, isWritePermission = true))
            )
        )
        assertTrue(
            StoragePermissionHelper.hasPersistedReadWritePermission(
                expected,
                listOf(PersistedGrant(expected, isReadPermission = true, isWritePermission = true))
            )
        )
    }

    @Test
    fun evaluatePickedFolderRejectsRestrictedOrUngrantedOnAndroid11Plus() {
        assertEquals(
            FolderPickResult.RESTRICTED_FOLDER,
            StoragePermissionHelper.evaluatePickedFolder(
                isRPlus = true,
                path = "/storage/emulated/0/Download",
                storageRoots = roots,
                isAccessibleWithSaf = false,
                hasPersistedGrant = false
            )
        )
        assertEquals(
            FolderPickResult.MISSING_PERSISTED_GRANT,
            StoragePermissionHelper.evaluatePickedFolder(
                isRPlus = true,
                path = "/storage/emulated/0/Music/Recordings",
                storageRoots = roots,
                isAccessibleWithSaf = true,
                hasPersistedGrant = false
            )
        )
        assertEquals(
            FolderPickResult.ALLOWED,
            StoragePermissionHelper.evaluatePickedFolder(
                isRPlus = true,
                path = "/storage/emulated/0/Music/Recordings",
                storageRoots = roots,
                isAccessibleWithSaf = true,
                hasPersistedGrant = true
            )
        )
        assertEquals(
            FolderPickResult.ALLOWED,
            StoragePermissionHelper.evaluatePickedFolder(
                isRPlus = false,
                path = "/storage/emulated/0/Download",
                storageRoots = roots,
                isAccessibleWithSaf = false,
                hasPersistedGrant = false
            )
        )
    }

    @Test
    fun resolveInitialPickerPathFallsBackFromRestrictedFolder() {
        val defaultPath = "/storage/emulated/0/Music/Recordings"
        assertEquals(
            defaultPath,
            StoragePermissionHelper.resolveInitialPickerPath(
                currentPath = "/storage/emulated/0/Download",
                defaultPath = defaultPath,
                isRPlus = true,
                storageRoots = roots
            )
        )
        assertEquals(
            "/storage/emulated/0/Recordings",
            StoragePermissionHelper.resolveInitialPickerPath(
                currentPath = "/storage/emulated/0/Recordings",
                defaultPath = defaultPath,
                isRPlus = true,
                storageRoots = roots
            )
        )
    }
}
