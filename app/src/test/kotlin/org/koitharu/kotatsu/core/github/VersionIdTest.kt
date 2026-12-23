package org.koitharu.kotatsu.core.github

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koitharu.kotatsu.BuildConfig

class VersionIdTest {

	@Test
	fun testVersionIdParse() {
		val version = VersionId("2.0")
		assertEquals(version.major, 2)
		assertEquals(version.minor, 0)
		assertEquals(version.build, 0)
		assertEquals(version.variantType, "")
		assertEquals(version.variantNumber, 0)
	}

	@Test
	fun testVersionIdVariantParse() {
		val version = VersionId("2.0.1-b1")
		assertEquals(version.major, 2)
		assertEquals(version.minor, 0)
		assertEquals(version.build, 1)
		assertEquals(version.variantType, "b")
		assertEquals(version.variantNumber, 1)
		val version2 = VersionId("2.0.1-beta1")
		assertEquals(compareValues(version, version2), 0)
	}

	@Test
	fun testVersionIdCompare() {
		val version1 = VersionId("1.99.99")
		val version2 = VersionId("2.0.0")
		assertTrue(version1 < version2)
	}
	
	@Test
	fun testVersionIdVariantCompare() {
		val version1 = VersionId("2.0.1-a2")
		val version2 = VersionId("2.0.1-b1")
		assertTrue(version1 < version2)
	}

	@Test
	fun testCurrentVersion() {
		val version1 = VersionId("0.1.0")
		val version2 = VersionId(BuildConfig.VERSION_NAME)
		assertTrue(version1 < version2)
	}

	@Test
	fun testVersionIdEmpty() {
		val version = VersionId("")
		assertEquals(0, version.major)
		assertEquals(0, version.minor)
		assertEquals(0, version.build)
		assertEquals("", version.variantType)
		assertEquals(0, version.variantNumber)
		assertTrue(version.isStable)
	}

	@Test
	fun testVersionIdMalformed() {
		val version = VersionId("abc")
		assertEquals(0, version.major)
		assertEquals(0, version.minor)
		assertEquals(0, version.build)
		assertEquals("", version.variantType)

		val partiallyNumeric = VersionId("2.x.1")
		assertEquals(2, partiallyNumeric.major)
		assertEquals(0, partiallyNumeric.minor)
		assertEquals(1, partiallyNumeric.build)
	}

	@Test
	fun testVersionIdIgnoresExtraParts() {
		val version = VersionId("1.2.3.4.5")
		assertEquals(1, version.major)
		assertEquals(2, version.minor)
		assertEquals(3, version.build)
	}

	@Test
	fun testVersionIdLargeNumbers() {
		val version = VersionId("12.345.6789")
		assertEquals(12, version.major)
		assertEquals(345, version.minor)
		assertEquals(6789, version.build)

		assertTrue(VersionId("2.0.0") < VersionId("10.0.0"))
		assertTrue(VersionId("1.2.0") < VersionId("1.10.0"))
		assertTrue(VersionId("1.2.3") < VersionId("1.2.10"))
	}

	@Test
	fun testVersionIdVariantWeights() {
		val alpha = VersionId("2.0.1-a1")
		val beta = VersionId("2.0.1-b1")
		val releaseCandidate = VersionId("2.0.1-rc1")
		val stable = VersionId("2.0.1")
		assertTrue(alpha < beta)
		assertTrue(beta < releaseCandidate)
		assertTrue(releaseCandidate < stable)

		assertEquals(0, VersionId("2.0.1-a1").compareTo(VersionId("2.0.1-alpha1")))
		assertEquals(0, VersionId("2.0.1-b1").compareTo(VersionId("2.0.1-beta1")))
		assertEquals(0, VersionId("2.0.1-B1").compareTo(VersionId("2.0.1-b1")))
	}

	@Test
	fun testVersionIdVariantNumberCompare() {
		assertTrue(VersionId("2.0.1-a2") < VersionId("2.0.1-a10"))
		assertEquals(12, VersionId("2.0.1-b12").variantNumber)
	}

	@Test
	fun testVersionIdEquality() {
		assertEquals(VersionId("2.0"), VersionId("2.0.0"))
		assertEquals(VersionId("2.0").hashCode(), VersionId("2.0.0").hashCode())
		assertNotEquals(VersionId("2.0.1"), VersionId("2.0.2"))

		val short = VersionId("2.0.1-b1")
		val long = VersionId("2.0.1-beta1")
		assertEquals(0, short.compareTo(long))
		// equality is structural, while comparison is semantic
		assertNotEquals(short, long)
	}

	@Test
	fun testVersionIdStability() {
		assertTrue(VersionId("2.0.0").isStable)
		assertFalse(VersionId("2.0.0-rc1").isStable)
		assertFalse(VersionId("2.0.0-a1").isStable)
	}

	@Test
	fun testNightlyVersion() {
		val version = VersionId("n20240101")
		assertEquals(0, version.major)
		assertEquals(0, version.minor)
		assertEquals(20240101, version.build)
		assertEquals("n", version.variantType)
		assertEquals(0, version.variantNumber)
	}
}