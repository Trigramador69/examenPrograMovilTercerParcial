package com.myapplication.app.features.github.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myapplication.app.features.github.domain.error.Failure
import com.myapplication.app.features.github.domain.model.UserModel
import com.myapplication.app.features.github.domain.usecase.FindByNickNameUseCase
import com.myapplication.app.features.github.presentation.error.ErrorMessageProvider
import com.myapplication.app.features.login.domain.usecase.GetTokenUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GithubViewModel(
    val usecase: FindByNickNameUseCase,
    val context: Context,
    val getToken: GetTokenUseCase
): ViewModel() {
    sealed class GithubStateUI {
        object Init: GithubStateUI()
        object Loading: GithubStateUI()
        class Error(val message: String): GithubStateUI()
        class Success(val github: UserModel): GithubStateUI()
    }
    private val _state = MutableStateFlow<GithubStateUI>(GithubStateUI.Init)

    val state : StateFlow<GithubStateUI> = _state.asStateFlow()

    fun fetchAlias(nickname: String) {
        val errorMessageProvider = ErrorMessageProvider(context)

        viewModelScope.launch(Dispatchers.IO) {
            _state.value = GithubStateUI.Loading
            val result = usecase.invoke(nickname)

            result.fold(
                onSuccess = {
                    user -> _state.value = GithubStateUI.Success( user )
                    println("MITOKEN: ${getToken.invoke()}")
                },
                onFailure = {
                    val message = errorMessageProvider.getMessage(it as Failure)

                    _state.value = GithubStateUI.Error(message = message)
                }
            )
        }
    }

}