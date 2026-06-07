import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

/**
 * Example test file for the Pametni Paketnik project.
 * 
 * Each team member should create their own test files following this pattern:
 * - File naming: [FeatureName]Test.kt
 * - Located in: composeApp/src/commonTest/kotlin/ or composeApp/src/androidTest/kotlin/
 * 
 * Run tests with: ./gradlew test
 */

class ExampleTest {
    
    @Test
    fun testSimpleAddition() {
        val result = 2 + 2
        assertEquals(4, result)
    }
    
    @Test
    fun testStringValidation() {
        val email = "user@example.com"
        assertTrue(email.contains("@"))
        assertTrue(email.contains("."))
    }
    
    @Test
    fun testInvalidEmail() {
        val email = "invalid-email"
        assertFalse(email.contains("@"))
    }
}
