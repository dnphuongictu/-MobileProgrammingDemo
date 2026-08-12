package vn.ictu.mobile.chapter1

import org.junit.Assert.assertEquals
import org.junit.Test

class Chapter1GreetingTest {
    @Test
    fun nameProvided_returnsPersonalizedGreeting() {
        val actual = greetingText("World")

        assertEquals("Hello World", actual)
    }

    @Test
    fun blankName_returnsAndroidFallback() {
        val actual = greetingText("   ")

        assertEquals("Hello Android", actual)
    }
}
