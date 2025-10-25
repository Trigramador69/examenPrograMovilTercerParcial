package com.myapplication.app.features.login.domain.usecase

import com.myapplication.app.features.login.domain.repository.IRepositoryDataStore

class GetTokenUseCase
    (val repository: IRepositoryDataStore){

    suspend fun invoke(): String {
        return repository.getToken()
    }

}