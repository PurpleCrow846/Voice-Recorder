package org.fossify.voicerecorder.recorder

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.os.ParcelFileDescriptor
import com.naman14.androidlame.AndroidLame
import com.naman14.androidlame.LameBuilder
import org.fossify.commons.extensions.showErrorToast
import org.fossify.voicerecorder.extensions.config
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

class Mp3Recorder(val context: Context) : Recorder {
    private var mp3buffer: ByteArray = ByteArray(0)
    private var amplitude = AtomicInteger(0)
    private var outputPath: String? = null
    private var androidLame: AndroidLame? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var outputStream: FileOutputStream? = null
    private val encoderLoop = Mp3EncoderLoop()
    private val minBufferSize = AudioRecord.getMinBufferSize(
        context.config.samplingRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    @SuppressLint("MissingPermission")
    private val audioRecord = AudioRecord(
        context.config.microphoneMode,
        context.config.samplingRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
        minBufferSize * 2
    )

    override fun setOutputFile(path: String) {
        outputPath = path
    }

    override fun prepare() {}

    override fun start() {
        val rawData = ShortArray(minBufferSize)
        mp3buffer = ByteArray((7200 + rawData.size * 2 * 1.25).toInt())

        val stream = if (fileDescriptor != null) {
            FileOutputStream(fileDescriptor!!.fileDescriptor)
        } else {
            FileOutputStream(File(outputPath!!))
        }
        outputStream = stream

        val lame = LameBuilder()
            .setInSampleRate(context.config.samplingRate)
            .setOutBitrate(context.config.bitrate / 1000)
            .setOutSampleRate(context.config.samplingRate)
            .setOutChannels(1)
            .build()
        androidLame = lame

        encoderLoop.start(
            rawData = rawData,
            mp3Buffer = mp3buffer,
            outputStream = stream,
            onStartAudio = {
                try {
                    audioRecord.startRecording()
                    true
                } catch (e: Exception) {
                    context.showErrorToast(e)
                    false
                }
            },
            readAudio = { buffer -> audioRecord.read(buffer, 0, minBufferSize) },
            encodeAudio = { buffer, count, outBuf -> lame.encode(buffer, buffer, count, outBuf) },
            onAmplitude = { buffer -> updateAmplitude(buffer) }
        )
    }

    override fun stop() {
        encoderLoop.signalStop()
        try {
            audioRecord.stop()
        } catch (_: IllegalStateException) {
        }
    }

    override fun pause() {
        encoderLoop.pause()
    }

    override fun resume() {
        encoderLoop.resume()
    }

    override fun release() {
        val lame = androidLame
        val stream = outputStream
        androidLame = null
        outputStream = null

        encoderLoop.release(
            mp3Buffer = mp3buffer,
            outputStream = stream,
            flushEncoder = { buffer -> lame?.flush(buffer) ?: 0 },
            onFinally = {
                try {
                    fileDescriptor?.close()
                } catch (_: IOException) {
                }
                fileDescriptor = null
                audioRecord.release()
            }
        )
    }

    override fun getMaxAmplitude(): Int {
        return amplitude.get()
    }

    override fun setOutputFile(parcelFileDescriptor: ParcelFileDescriptor) {
        this.fileDescriptor = ParcelFileDescriptor.dup(parcelFileDescriptor.fileDescriptor)
    }

    private fun updateAmplitude(data: ShortArray) {
        var sum = 0L
        for (i in 0 until minBufferSize step 2) {
            sum += abs(data[i].toInt())
        }
        amplitude.set((sum / (minBufferSize / 8)).toInt())
    }
}
