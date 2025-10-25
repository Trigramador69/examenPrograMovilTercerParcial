package com.myapplication.app.features.login.domain.usecase

import com.myapplication.app.features.login.domain.repository.IRepositoryDataStore

class SaveTokenUseCase(
    val repository: IRepositoryDataStore
) {
    suspend fun invoke(token: String) {
        repository.saveToken(token)
    }
}