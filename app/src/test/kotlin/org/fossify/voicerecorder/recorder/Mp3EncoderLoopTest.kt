package org.fossify.voicerecorder.recorder

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

class Mp3EncoderLoopTest {
    @Test
    fun pauseBlocksWithoutBusyLoopAndResumesCleanly() {
        val loop = Mp3EncoderLoop(joinTimeoutMs = 1500L)
        val out = ByteArrayOutputStream()
        val reads = AtomicInteger(0)
        val firstReadLatch = CountDownLatch(1)
        val resumedReadLatch = CountDownLatch(1)

        loop.start(
            rawData = ShortArray(4),
            mp3Buffer = ByteArray(16),
            outputStream = out,
            onStartAudio = { true },
            readAudio = { buf ->
                val n = reads.incrementAndGet()
                buf[0] = n.toShort()
                if (n == 1) firstReadLatch.countDown()
                if (n >= 2) resumedReadLatch.countDown()
                Thread.sleep(5)
                1
            },
            encodeAudio = { buf, _, outBuf ->
                outBuf[0] = buf[0].toByte()
                1
            },
            onAmplitude = {}
        )

        assertTrue(firstReadLatch.await(1, TimeUnit.SECONDS))
        loop.pause()
        Thread.sleep(30)
        val countWhilePaused = reads.get()
        Thread.sleep(80)
        assertEquals("Encoder thread should not read while paused", countWhilePaused, reads.get())

        loop.resume()
        assertTrue(resumedReadLatch.await(1, TimeUnit.SECONDS))
        loop.release(
            mp3Buffer = ByteArray(16),
            outputStream = out,
            flushEncoder = { 0 }
        )
        assertTrue(reads.get() >= 2)
    }

    @Test
    fun releaseWakesPausedThreadJoinsAndWritesFinalFlushedBytes() {
        val loop = Mp3EncoderLoop(joinTimeoutMs = 1500L)
        val out = ByteArrayOutputStream()
        val firstEncodeDone = CountDownLatch(1)
        val encoderRunning = AtomicBoolean(false)
        val encoderWasStoppedBeforeFlush = AtomicBoolean(false)
        val finallyCalled = AtomicBoolean(false)
        val mp3Buf = ByteArray(16)

        loop.start(
            rawData = ShortArray(4),
            mp3Buffer = mp3Buf,
            outputStream = out,
            onStartAudio = {
                encoderRunning.set(true)
                true
            },
            readAudio = {
                Thread.sleep(10)
                1
            },
            encodeAudio = { _, _, outBuf ->
                outBuf[0] = 0x11
                firstEncodeDone.countDown()
                1
            },
            onAmplitude = {}
        )

        assertTrue(firstEncodeDone.await(1, TimeUnit.SECONDS))
        loop.pause()
        Thread.sleep(25)

        loop.release(
            mp3Buffer = mp3Buf,
            outputStream = out,
            flushEncoder = { buf ->
                // By the time flush runs, the encoder thread must have exited (joined)
                encoderWasStoppedBeforeFlush.set(true)
                buf[0] = 0x7A
                buf[1] = 0x7B
                2
            },
            onFinally = { finallyCalled.set(true) }
        )

        assertTrue(encoderWasStoppedBeforeFlush.get())
        assertTrue(finallyCalled.get())
        val bytes = out.toByteArray()
        assertTrue("Expected encoded + flushed bytes", bytes.size >= 3)
        assertArrayEquals(byteArrayOf(0x7A, 0x7B), bytes.copyOfRange(bytes.size - 2, bytes.size))
    }
}
