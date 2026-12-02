package com.example.antiburnout

import com.example.antiburnout.ui.home.greetingFor
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {

    @Test
    fun greetingFor_hoursOfTheDay_rightGreeting() {
        assertEquals(R.string.good_morning, greetingFor(8))
        assertEquals(R.string.good_afternoon, greetingFor(14))
        assertEquals(R.string.good_evening, greetingFor(21))
        assertEquals(R.string.good_evening, greetingFor(2))
    }
}
