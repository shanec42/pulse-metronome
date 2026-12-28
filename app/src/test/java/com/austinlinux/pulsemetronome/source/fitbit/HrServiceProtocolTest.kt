package com.austinlinux.pulsemetronome.source.fitbit

import java.io.ByteArrayInputStream
import java.io.InputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HrServiceProtocolTest {
    private fun parse(raw: String) = readHrRequest(ByteArrayInputStream(raw.toByteArray()))

    private fun post(body: String, contentLength: Int? = body.length, path: String = "/"): String {
        val cl = if (contentLength != null) "Content-Length: $contentLength\r\n" else ""
        return "POST $path HTTP/1.1\r\nHost: 127.0.0.1:12345\r\nContent-Type: application/json\r\n$cl\r\n$body"
    }

    /** Serves [head], then fails the test on any further read. */
    private class HeadOnlyStream(head: String) : InputStream() {
        private val inner = ByteArrayInputStream(head.toByteArray())
        override fun read(): Int = if (inner.available() > 0) inner.read() else throw AssertionError("body was read")
        override fun read(b: ByteArray, off: Int, len: Int): Int =
            if (inner.available() > 0) inner.read(b, off, len) else throw AssertionError("body was read")
    }

    @Test fun parse_hrServicePost_returnsBpm() {
        assertEquals(HrRequest.Bpm(64), parse(post("""{"bpm":64}""", 10)))
    }

    @Test fun parse_spacedJson_returnsBpm() {
        assertEquals(HrRequest.Bpm(72), parse(post("""{ "bpm" : 72 }""")))
    }

    @Test fun parse_zero_returnsBpmZero() {
        assertEquals(HrRequest.Bpm(0), parse(post("""{"bpm":0}""")))
    }

    @Test fun parse_get_returnsPing() {
        assertEquals(HrRequest.Ping, parse("GET / HTTP/1.1\r\nHost: x\r\n\r\n"))
    }

    @Test fun parse_negativeOrHuge_rejected() {
        assertEquals(HrRequest.Invalid, parse(post("""{"bpm":-5}""")))
        assertEquals(HrRequest.Invalid, parse(post("""{"bpm":400}""")))
    }

    @Test fun parse_bpmMaxBoundary_250Accepted_251Rejected() {
        assertEquals(HrRequest.Bpm(250), parse(post("""{"bpm":250}""")))
        assertEquals(HrRequest.Invalid, parse(post("""{"bpm":251}""")))
    }

    @Test fun parse_oversizedBody_rejected() {
        val head = "POST / HTTP/1.1\r\nContent-Length: 5000\r\n\r\n"
        assertEquals(HrRequest.Invalid, readHrRequest(HeadOnlyStream(head)))
    }

    @Test fun parse_noContentLength_readsToEof() {
        assertEquals(HrRequest.Bpm(64), parse(post("""{"bpm":64}""", null)))
        // A valid prefix makes the result depend on the size cap, not on the body failing to parse.
        val oversize = """{"bpm":64}""".padEnd(MAX_BODY_BYTES + 1, ' ')
        assertEquals(HrRequest.Invalid, parse(post(oversize, null)))
    }

    @Test fun parse_bodyShorterThanContentLength_rejected() {
        assertEquals(HrRequest.Invalid, parse(post("""{"bpm":6""", 10)))
    }

    @Test fun parse_garbage_rejected() {
        assertEquals(HrRequest.Invalid, parse("hello\r\n\r\n"))
        assertEquals(HrRequest.Invalid, parse(""))
    }

    @Test fun parse_wrongPath_rejected() {
        assertEquals(HrRequest.Invalid, parse(post("""{"bpm":64}""", path = "/x")))
    }

    @Test fun parse_lowercaseMethodAndHeader_accepted() {
        assertEquals(HrRequest.Bpm(64), parse("post / HTTP/1.1\r\ncontent-length: 10\r\n\r\n{\"bpm\":64}"))
    }

    /** Splits a response into its header lines and body bytes and checks Content-Length matches the body. */
    private fun responseParts(req: HrRequest): Pair<List<String>, String> {
        val text = String(httpResponseFor(req), Charsets.UTF_8)
        val head = text.substringBefore("\r\n\r\n").split("\r\n")
        val body = text.substringAfter("\r\n\r\n")
        val length = head.single { it.startsWith("Content-Length:") }.substringAfter(':').trim().toInt()
        assertEquals(body.toByteArray(Charsets.UTF_8).size, length)
        return head to body
    }

    @Test fun response_bpm_is200Json() {
        val (head, body) = responseParts(HrRequest.Bpm(64))
        assertEquals("HTTP/1.1 200 OK", head[0])
        assertTrue(head.contains("Content-Type: application/json"))
        assertTrue(head.contains("Connection: close"))
        assertEquals("""{"bpm":64}""", body)
    }

    @Test fun response_ping_is200Ok() {
        val (head, body) = responseParts(HrRequest.Ping)
        assertEquals("HTTP/1.1 200 OK", head[0])
        assertEquals("""{"status":"ok"}""", body)
    }

    @Test fun response_invalid_is400() {
        val (head, _) = responseParts(HrRequest.Invalid)
        assertEquals("HTTP/1.1 400 Bad Request", head[0])
    }
}
