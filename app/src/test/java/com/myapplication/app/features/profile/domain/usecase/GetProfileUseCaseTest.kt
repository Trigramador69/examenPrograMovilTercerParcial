package com.myapplication.app.features.profile.domain.usecase

import com.myapplication.app.features.github.domain.model.UrlPath
import com.myapplication.app.features.login.domain.model.Email
import com.myapplication.app.features.profile.domain.model.ProfileModel
import com.myapplication.app.features.profile.domain.model.vo.Cellphone
import com.myapplication.app.features.profile.domain.model.vo.Name
import com.myapplication.app.features.profile.domain.model.vo.Summary
import com.myapplication.app.features.profile.domain.repository.IProfileRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetProfileUseCaseTest {

    val repository: IProfileRepository = mockk()
    val getProfileUseCase = GetProfileUseCase(repository)

    @Test
    fun `should return profile successfully when repository returns data`() = runTest {
        // Arrange
        val profile = ProfileModel(
            UrlPath("https://github.com/users/juan"),
            Name.create("Juan"),
            Email.create("john.catron@example-pet-store.com"),
            Cellphone("70710152"),
            Summary.create("  Lorem ipsum dolor sit amet, consectetur adipiscing elit.")
        )
        val expected = Result.success(profile)
        coEvery { repository.fetchData() } returns expected
        // Act
        val actual = getProfileUseCase.invoke()
        // Assert
        assertEquals(expected, actual)
        assertEquals("Lorem ipsum dolor sit amet, consectetur adipiscing elit.", actual.getOrNull()?.summary?.value)
    }

    @Test
    fun `should return profile failure when repository return exception`() = runTest {

        // Arrange
        val exception = Exception("Error fetching profile")
        val expected = Result.failure<Exception>(exception)
        coEvery { repository.fetchData() } returns Result.failure(exception)
        // Act
        val actual = getProfileUseCase.invoke()
        // Assert
        assertEquals(expected, actual)
    }
}