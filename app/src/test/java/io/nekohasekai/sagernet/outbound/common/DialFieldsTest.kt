package io.nekohasekai.sagernet.outbound.common

import io.nekohasekai.sagernet.outbound.BuildContext
import io.nekohasekai.sagernet.outbound.json.JsonInput
import org.junit.Assert.assertEquals
import org.junit.Test

class DialFieldsTest {

    @Test
    fun buildKeepsBindFields() {
        val fields = DialFields()
        fields.parseFromJson(
            JsonInput.parseObject(
                """
                {
                  "bind_interface": "tailscale0",
                  "inet4_bind_address": "100.100.101.103",
                  "inet6_bind_address": "fd7a:115c:a1e0::1",
                  "connect_timeout": "5s"
                }
                """.trimIndent()
            )
        )
        val built = fields.build(BuildContext())
        assertEquals("tailscale0", built.string("bind_interface"))
        assertEquals("100.100.101.103", built.string("inet4_bind_address"))
        assertEquals("fd7a:115c:a1e0::1", built.string("inet6_bind_address"))
        assertEquals("5s", built.string("connect_timeout"))
    }
}
