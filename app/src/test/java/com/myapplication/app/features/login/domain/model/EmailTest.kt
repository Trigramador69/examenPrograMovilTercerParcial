package com.myapplication.app.features.login.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class EmailTest {

    @Test()
    fun `test input Data Email`() {
        // Arrange
        val inputData = "RobertoCarlos.callisaya@test.COM"
        val expected = "robertocarlos.callisaya@test.com"
        // Act
        val emailValueObject = Email.create(inputData)

        // Assert
        assertEquals(expected, emailValueObject.value)
    }
}