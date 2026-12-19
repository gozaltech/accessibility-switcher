package org.gozaltech.a11yswitcher.data

import org.gozaltech.a11yswitcher.component
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ComponentNamesTest {
    @Test
    fun `decode skips blanks and malformed entries`() {
        assertEquals(
            listOf(component("a"), component("b")),
            ComponentNames.decode("test.a/test.a.Service::garbage: :test.b/test.b.Service"),
        )
        assertEquals(emptyList<Any>(), ComponentNames.decode(null))
    }

    @Test
    fun `encode removes duplicates`() {
        assertEquals(
            "test.a/test.a.Service:test.b/test.b.Service",
            ComponentNames.encode(listOf(component("a"), component("b"), component("a"))),
        )
    }
}
