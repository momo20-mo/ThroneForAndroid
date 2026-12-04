package io.nekohasekai.sagernet.outbound.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomDnsServerTest {

    @Test
    fun parsesSingleServerObject() {
        val parsed = CustomDnsServerInput.parseServers(
            """
            {
              "tag": "custom-dns",
              "type": "udp",
              "server": "1.1.1.1"
            }
            """.trimIndent()
        )
        assertEquals(1, parsed.size)
        assertEquals("custom-dns", parsed[0].string("tag"))
        assertEquals("udp", parsed[0].string("type"))
        assertEquals("1.1.1.1", parsed[0].string("server"))
    }

    @Test
    fun parsesJsonArrayOfServers() {
        val parsed = CustomDnsServerInput.parseServers(
            """
            [
              {
                "tag": "dns-1",
                "type": "udp",
                "server": "1.1.1.1"
              },
              {
                "tag": "dns-2",
                "type": "https",
                "server": "dns.google"
              }
            ]
            """.trimIndent()
        )
        assertEquals(listOf("dns-1", "dns-2"), parsed.map { it.string("tag") })
        assertEquals(listOf("udp", "https"), parsed.map { it.string("type") })
    }

    @Test
    fun parsesBraceWrappedListOfServers() {
        val input = """
            {
              {
                "tag": "dns-1",
                "type": "udp",
                "server": "{not-a-brace}"
              },
              {
                "tag": "dns-2",
                "type": "https",
                "server": "8.8.8.8"
              }
            }
        """.trimIndent()
        val normalized = CustomDnsServerInput.normalizeBraceList(input)
        assertEquals(input.length, normalized.length)
        assertTrue(normalized.trimStart().startsWith("["))
        assertTrue(normalized.trimEnd().endsWith("]"))

        val parsed = CustomDnsServerInput.parseServers(input)
        assertEquals(listOf("dns-1", "dns-2"), parsed.map { it.string("tag") })
        assertEquals(listOf("udp", "https"), parsed.map { it.string("type") })
    }

    @Test
    fun ignoresInvalidOrMissingRequiredFields() {
        assertTrue(CustomDnsServerInput.parseServers("").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("   ").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("{bad json").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("[]").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("""{"type":"udp","server":"1.1.1.1"}""").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("""{"tag":"custom-dns","server":"1.1.1.1"}""").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("""{"tag":"  ","type":"udp"}""").isEmpty())
        assertTrue(CustomDnsServerInput.parseServers("""{"tag":"custom-dns","type":""}""").isEmpty())

        val mixed = CustomDnsServerInput.parseServers(
            """
            {
              {"tag": "valid-1", "type": "udp"},
              {"tag": "", "type": "https"},
              {"tag": "valid-2", "type": "tls"}
            }
            """.trimIndent()
        )
        assertEquals(listOf("valid-1", "valid-2"), mixed.map { it.string("tag") })
    }
}
