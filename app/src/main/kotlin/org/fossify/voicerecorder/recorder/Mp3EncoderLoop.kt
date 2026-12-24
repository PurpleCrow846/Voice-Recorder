package org.fossify.voicerecorder.recorder

import java.io.IOException
import java.io.OutputStream
import java.util.concurrent.atomic.AtomicBoolean

internal class Mp3EncoderLoop(
    private val joinTimeoutMs: Long = DEFAULT_JOIN_TIMEOUT_MS
) {
    companion object {
        const val DEFAULT_JOIN_TIMEOUT_MS = 2000L
    }

    private val pauseLock = Object()
    private val isPaused = AtomicBoolean(false)
    private val isStopped = AtomicBoolean(false)

    @Volatile
    private var encoderThread: Thread? = null

    fun start(
        rawData: ShortArray,
        mp3Buffer: ByteArray,
        outputStream: OutputStream,
        onStartAudio: () -> Boolean,
        readAudio: (ShortArray) -> Int,
        encodeAudio: (ShortArray, Int, ByteArray) -> Int,
        onAmplitude: (ShortArray) -> Unit
    ) {
        synchronized(pauseLock) {
            isPaused.set(false)
            isStopped.set(false)
        }

        val thread = Thread({
            if (!onStartAudio()) {
                isStopped.set(true)
                return@Thread
            }

            while (!isStopped.get()) {
                synchronized(pauseLock) {
                    while (isPaused.get() && !isStopped.get()) {
                        try {
                            pauseLock.wait()
                        } catch (_: InterruptedException) {
                            if (isStopped.get()) break
                        }
                    }
                }

                if (isStopped.get()) break

                val count = readAudio(rawData)
                if (count > 0) {
                    val encoded = encodeAudio(rawData, count, mp3Buffer)
                    if (encoded > 0) {
                        try {
                            onAmplitude(rawData)
                            outputStream.write(mp3Buffer, 0, encoded)
                        } catch (e: IOException) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }, "Mp3RecorderEncoder")

        encoderThread = thread
        thread.start()
    }

    fun pause() {
        synchronized(pauseLock) {
            isPaused.set(true)
        }
    }

    fun resume() {
        synchronized(pauseLock) {
            isPaused.set(false)
            pauseLock.notifyAll()
        }
    }

    fun signalStop() {
        synchronized(pauseLock) {
            isPaused.set(false)
            isStopped.set(true)
            pauseLock.notifyAll()
        }
    }

    fun release(
        mp3Buffer: ByteArray,
        outputStream: OutputStream?,
        flushEncoder: (ByteArray) -> Int,
        onFinally: () -> Unit = {}
    ) {
        signalStop()

        val thread = encoderThread
        encoderThread = null
        if (thread != null && thread !== Thread.currentThread()) {
            try {
                thread.join(joinTimeoutMs)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }

        try {
            if (mp3Buffer.isNotEmpty()) {
                val flushed = flushEncoder(mp3Buffer)
                if (flushed > 0) {
                    outputStream?.write(mp3Buffer, 0, flushed)
                }
            }
            outputStream?.flush()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            try {
                outputStream?.close()
            } catch (_: IOException) {
            }
            onFinally()
        }
    }
}
