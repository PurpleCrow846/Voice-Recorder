package org.fossify.voicerecorder.activities

import android.content.Intent
import org.fossify.commons.extensions.hasPermission
import org.fossify.commons.helpers.PERMISSION_POST_NOTIFICATIONS
import org.fossify.commons.helpers.PERMISSION_RECORD_AUDIO
import org.fossify.commons.helpers.isTiramisuPlus
import org.fossify.voicerecorder.extensions.hasPersistedRecordingFolderGrant
import org.fossify.voicerecorder.services.RecorderService

class BackgroundRecordActivity : SimpleActivity() {
    companion object {
        const val RECORD_INTENT_ACTION = "RECORD_ACTION"
    }

    override fun onResume() {
        super.onResume()
        if (intent.action == RECORD_INTENT_ACTION) {
            if (RecorderService.isRunning) {
                Intent(this@BackgroundRecordActivity, RecorderService::class.java).apply {
                    try {
                        stopService(this)
                    } catch (_: Exception) {
                    }
                }
                moveTaskToBack(true)
                finish()
                return
            }

            val hasAudio = hasPermission(PERMISSION_RECORD_AUDIO)
            val hasStorage = hasPersistedRecordingFolderGrant()
            val hasNotifications = !isTiramisuPlus() || hasPermission(PERMISSION_POST_NOTIFICATIONS)

            if (hasAudio && hasStorage && hasNotifications) {
                Intent(this@BackgroundRecordActivity, RecorderService::class.java).apply {
                    try {
                        startService(this)
                    } catch (_: Exception) {
                    }
                }
                moveTaskToBack(true)
                finish()
                return
            }

            // Missing required permissions or folder access: open MainActivity so the user gets proper prompts
            Intent(this@BackgroundRecordActivity, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(this)
            }
            finish()
            return
        }
        moveTaskToBack(true)
        finish()
    }
}
