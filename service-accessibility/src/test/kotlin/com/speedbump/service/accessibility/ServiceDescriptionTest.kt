package com.speedbump.service.accessibility

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/**
 * The text Android shows before the user grants accessibility access has to match what
 * SpeedbumpService does: while a delay screen is up it listens to every app.
 */
class ServiceDescriptionTest {

    private val description = File("src/main/res/values/strings.xml")
        .readText()
        .substringAfter("name=\"accessibility_service_description\">")
        .substringBefore("</string>")

    @Test
    fun `says it listens to all apps while the delay screen is up`() {
        assertThat(description).contains("listens to all apps for a few seconds")
    }

    @Test
    fun `does not claim every other app is ignored`() {
        assertThat(description).doesNotContain("ignore every other app")
    }
}
