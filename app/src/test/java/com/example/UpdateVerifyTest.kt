package com.example

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateVerifyTest {

  @Test
  fun isNewer_whenRemoteCodeGreater_returnsTrue() {
    assertTrue(UpdateVerify.isNewer(2, 1))
  }

  @Test
  fun isNewer_whenRemoteCodeEqualOrLower_returnsFalse() {
    assertFalse(UpdateVerify.isNewer(1, 1))
    assertFalse(UpdateVerify.isNewer(1, 2))
  }

  @Test
  fun matchesSizeAndSha256_whenExactMatch_returnsTrue() {
    val sha = "a".repeat(64)
    assertTrue(UpdateVerify.matchesSizeAndSha256(1024, 1024, sha, sha))
  }

  @Test
  fun matchesSizeAndSha256_isCaseInsensitiveOnSha() {
    val lower = "ab" + "c".repeat(62)
    val upper = lower.uppercase()
    assertTrue(UpdateVerify.matchesSizeAndSha256(10, 10, lower, upper))
  }

  @Test
  fun matchesSizeAndSha256_whenSizeDiffers_returnsFalse() {
    val sha = "b".repeat(64)
    assertFalse(UpdateVerify.matchesSizeAndSha256(100, 99, sha, sha))
  }

  @Test
  fun matchesSizeAndSha256_whenShaDiffers_returnsFalse() {
    assertFalse(
      UpdateVerify.matchesSizeAndSha256(
        50,
        50,
        "a".repeat(64),
        "b".repeat(64),
      ),
    )
  }
}
