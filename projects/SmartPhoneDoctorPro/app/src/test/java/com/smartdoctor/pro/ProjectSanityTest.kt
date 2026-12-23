package com.smartdoctor.pro

import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectSanityTest {
    @Test fun applicationIdIsDefined() {
        assertTrue(BuildConfig.APPLICATION_ID.startsWith("com.smartdoctor.pro"))
    }
}
