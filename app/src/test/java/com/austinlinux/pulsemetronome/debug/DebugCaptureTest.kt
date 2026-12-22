package com.austinlinux.pulsemetronome.debug

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DebugCaptureTest {
    @get:Rule val tmp = TemporaryFolder()

    // DebugCapture is a process-wide singleton; leave it pointing at an empty dir that outlives
    // this test's TemporaryFolder so later tests in the same JVM don't see a deleted one.
    @After fun repointCapture() {
        DebugCapture.initForTest(Files.createTempDirectory("debugcapture-after").toFile().apply { deleteOnExit() })
    }

    // setEnabled needs a Context, so a JVM test can only see the never-enabled default.
    @Test fun `event does not build the message while capture was never enabled`() {
        var built = false
        DebugCapture.event("APP") { built = true; "x" }
        assertFalse(built)
    }

    @Test fun `addWatchLog included in zip`() {
        DebugCapture.initForTest(tmp.newFolder("cap"))
        DebugCapture.addWatchLog("abc-123", "line one\nline two\n".toByteArray())
        val zip = File(tmp.root, "out/share.zip")
        assertTrue(DebugCapture.zipTo(zip))
        ZipFile(zip).use { z ->
            val entry = z.getEntry("watch-abc-123.log")
            assertEquals("line one\nline two\n", z.getInputStream(entry).readBytes().decodeToString())
        }
    }
}
