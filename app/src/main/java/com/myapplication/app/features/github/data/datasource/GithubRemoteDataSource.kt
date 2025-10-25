package com.myapplication.app.features.github.data.datasource

import com.myapplication.app.features.github.data.api.IGithubService
import com.myapplication.app.features.github.data.error.DataException
import com.myapplication.app.features.github.domain.model.NickName
import com.myapplication.app.features.github.domain.model.UrlPath
import com.myapplication.app.features.github.domain.model.UserModel

class GithubRemoteDataSource(
    val githubService: IGithubService
) {
    suspend fun getUser(nick: String): Result<UserModel> {
        val response = githubService.getInfoAvatar(nick)
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                try {
                    return Result.success(UserModel(
                        NickName(body.login),
                        UrlPath(body.url)
                    ))
                } catch (e: Exception) {
                    return Result.failure(
                        DataException.Unknown(
                            e.message.toString()
                        )
                    )
                }
            } else {
                return Result.failure(DataException.NoContent)
            }
        } else if (response.code() == 404) {
            return Result.failure(DataException.HttpNotFound)
        } else {
            return Result.failure(DataException.Unknown(response.message()))
        }
    }
}