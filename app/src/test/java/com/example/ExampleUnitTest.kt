package com.example

import com.example.data.AwaazUserProfile
import com.example.data.ProfanityFilter
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun profanityFilter_detectsViolations() {
    assertTrue(ProfanityFilter.containsViolation("kill yourself now"))
    assertFalse(ProfanityFilter.containsViolation("Does anyone have CS201 lecture notes?"))
  }

  @Test
  fun userProfile_extractsFirstName() {
    val profile = AwaazUserProfile(uid = "u1", displayName = "Hira Khan")
    assertEquals("Hira", profile.firstName)
  }
}
