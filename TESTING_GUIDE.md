# Testing Guide — Pametni Paketnik

Svaki član miksroskupine je odgovoran za pisanje testova za svoju kodu. Testovi se automatski pokreću preko GitHub Actions pri svakom push-u.

## Struktura testova

```
composeApp/
├── src/
│   ├── commonMain/
│   ├── commonTest/           ← Zajednički testovi (Kotlin Multiplatform)
│   ├── androidMain/
│   ├── androidTest/          ← Android testovi
│   └── ...
```

## Kako pisati testove

### 1. **Unit testovi (Kotlin)**

Kreirajte test file u `commonTest/` ili `androidTest/` direktorijumu sa sufiksom `Test.kt`:

```kotlin
// src/commonTest/kotlin/UserServiceTest.kt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class UserServiceTest {
    @Test
    fun testUserCreation() {
        val user = User("John Doe", "john@example.com")
        assertEquals("John Doe", user.name)
        assertNotNull(user)
    }
    
    @Test
    fun testUserValidation() {
        val invalidUser = User("", "invalid")
        // Assert that invalid user is handled correctly
    }
}
```

### 2. **Gradle test task**

Pokreni sve testove lokalno:
```bash
./gradlew test
```

Pokreni testove samo za određeni modul:
```bash
./gradlew composeApp:test
```

### 3. **Pokrivanje koda (Code Coverage)**

Dodaj JaCoCo u `build.gradle.kts`:
```kotlin
plugins {
    id("jacoco")
}

jacoco {
    toolVersion = "0.8.10"
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    reports {
        xml.required = true
        html.required = true
    }
}
```

Pokreni sa pokrivanjem:
```bash
./gradlew test jacocoTestReport
```

## GitHub Actions — Automatske provjere

Workflow `.github/workflows/ci-cd.yml` automatski:

✅ Pokreće sve testove na svakom PR/push-u  
✅ Gradi Docker sliku nakon uspješnih testova (main/develop)  
✅ Pushira na DockerHub — `d1stress/programski_jeziki:develop` ili `:main`  

Rezultati testova su dostupni u **Actions** tabi.

## Dodjeljivanje testova po članovima

| Član | Dio koda | Testovi |
|------|----------|---------|
| Članom A | Korisnička autentifikacija | `UserAuthTest.kt` |
| Članom B | Paketni sistem | `PackageServiceTest.kt` |
| Članom C | Notifikacije | `NotificationTest.kt` |
| ... | ... | ... |

## Primjer: Dodaj test za svoju kodu

**Korak 1:** Napiši kod (npr. `UserService.kt`)
```kotlin
// src/commonMain/kotlin/UserService.kt
class UserService {
    fun validateEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }
}
```

**Korak 2:** Napiši test (`UserServiceTest.kt`)
```kotlin
// src/commonTest/kotlin/UserServiceTest.kt
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class UserServiceTest {
    private val service = UserService()
    
    @Test
    fun testValidEmail() {
        assertTrue(service.validateEmail("user@example.com"))
    }
    
    @Test
    fun testInvalidEmail() {
        assertFalse(service.validateEmail("invalid-email"))
    }
}
```

**Korak 3:** Commit i push
```bash
git add .
git commit -m "feat: Add email validation with tests"
git push
```

**Korak 4:** GitHub Actions automatski pokreće testove! ✅

## Dependency — Testing biblioteke

U `build.gradle.kts`:
```kotlin
dependencies {
    commonTestImplementation(kotlin("test"))
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test:runner:1.5.2")
}
```

## Korisni linkovi

- [Kotlin Test Documentation](https://kotlinlang.org/api/latest/kotlin.test/)
- [JUnit 4 Best Practices](https://junit.org/junit4/)
- [Android Test Guide](https://developer.android.com/training/testing)

---

**Napomena:** Svi testovi moraju prolaziti prije nego što se kod merge-a u `main` grani!
