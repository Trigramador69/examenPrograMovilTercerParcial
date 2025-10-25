package com.myapplication.app.features.github.domain.repository

import com.myapplication.app.features.github.domain.model.UserModel

interface IGithubRepository {
    suspend fun findByNick(value: String): Result<UserModel>
}