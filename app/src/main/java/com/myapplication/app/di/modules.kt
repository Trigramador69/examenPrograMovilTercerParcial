package com.myapplication.app.di

import com.myapplication.app.R
import com.myapplication.app.features.dollar.data.database.AppRoomDatabase
import com.myapplication.app.features.dollar.data.datasource.DollarLocalDataSource
import com.myapplication.app.features.dollar.data.datasource.RealTimeRemoteDataSource
import com.myapplication.app.features.dollar.data.repository.DollarRepository
import com.myapplication.app.features.dollar.domain.repository.IDollarRepository
import com.myapplication.app.features.dollar.domain.usecase.FetchDollarOfficialUseCase
import com.myapplication.app.features.dollar.domain.usecase.FetchDollarParallelUseCase
import com.myapplication.app.features.dollar.presentation.DollarViewModel
import com.myapplication.app.features.github.data.api.IGithubService
import com.myapplication.app.features.github.data.datasource.GithubRemoteDataSource
import com.myapplication.app.features.github.data.repository.GithubRepository
import com.myapplication.app.features.github.domain.repository.IGithubRepository
import com.myapplication.app.features.github.domain.usecase.FindByNickNameUseCase
import com.myapplication.app.features.github.presentation.GithubViewModel
import com.myapplication.app.features.login.data.datasource.LoginDataStore
import com.myapplication.app.features.login.data.repository.RepositoryDataStore
import com.myapplication.app.features.login.domain.repository.IRepositoryDataStore
import com.myapplication.app.features.login.domain.usecase.GetTokenUseCase
import com.myapplication.app.features.login.domain.usecase.SaveTokenUseCase
import com.myapplication.app.features.movie.data.api.IMovieService
import com.myapplication.app.features.movie.data.datasource.MovieLocalDataSource
import com.myapplication.app.features.movie.data.datasource.MovieRemoteDataSource
import com.myapplication.app.features.movie.data.repository.MovieRepository
import com.myapplication.app.features.movie.domain.repository.IMovieRepository
import com.myapplication.app.features.movie.domain.usecase.FetchPopularMoviesUseCase
import com.myapplication.app.features.movie.domain.usecase.RateMovieUseCase
import com.myapplication.app.features.movie.presentation.PopularMoviesViewModel
import com.myapplication.app.features.profile.data.repository.ProfileRepository
import com.myapplication.app.features.profile.domain.repository.IProfileRepository
import com.myapplication.app.features.profile.domain.usecase.GetProfileUseCase
import com.myapplication.app.features.profile.presentation.ProfileViewModel
import com.myapplication.app.navigation.NavigationViewModel
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkConstants {
    const val RETROFIT_GITHUB = "RetrofitGithub"
    const val GITHUB_BASE_URL = "https://api.github.com/"
    const val RETROFIT_MOVIE = "RetrofitMovie"
    const val MOVIE_BASE_URL = "https://api.themoviedb.org/"
}

val appModule = module {

    // OkHttpClient
    single {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // Retrofit Github
    single(named(NetworkConstants.RETROFIT_GITHUB)) {
        Retrofit.Builder()
            .baseUrl(NetworkConstants.GITHUB_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Retrofit Movie
    single(named(NetworkConstants.RETROFIT_MOVIE)) {
        Retrofit.Builder()
            .baseUrl(NetworkConstants.MOVIE_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Feature: Github
    single<IGithubService> {
        get<Retrofit>(named(NetworkConstants.RETROFIT_GITHUB)).create(IGithubService::class.java)
    }
    single { GithubRemoteDataSource(get()) }
    single<IGithubRepository> { GithubRepository(get()) }
    factory { FindByNickNameUseCase(get()) }
    viewModel { GithubViewModel(get(), get(), get()) }

    // Feature: Profile
    single<IProfileRepository> { ProfileRepository() }
    factory { GetProfileUseCase(get()) }
    viewModel { ProfileViewModel(get(), get()) }

    // Feature: Dollar
    single { AppRoomDatabase.getDatabase(get()) }
    single(named("dollarDao")) { get<AppRoomDatabase>().dollarDao() }
    single { RealTimeRemoteDataSource() }
    single { DollarLocalDataSource(get(named("dollarDao"))) }
    single<IDollarRepository> { DollarRepository(get(), get()) }
    factory { FetchDollarOfficialUseCase(get()) }
    factory { FetchDollarParallelUseCase(get()) }
    viewModel { DollarViewModel(get(), get(), get()) }

    // Feature: Movie
    single(named("apiKey")) {
        androidApplication().getString(R.string.api_key)
    }
    single<IMovieService> {
        get<Retrofit>(named(NetworkConstants.RETROFIT_MOVIE)).create(IMovieService::class.java)
    }
    single(named("movieDao")) { get<AppRoomDatabase>().movieDao() }
    single { MovieRemoteDataSource(get(), get(named("apiKey"))) }
    single { MovieLocalDataSource(get(named("movieDao"))) }
    single<IMovieRepository> { MovieRepository(get(), get()) }
    factory { FetchPopularMoviesUseCase(get()) }
    factory { RateMovieUseCase(get()) }
    viewModel { PopularMoviesViewModel(get(), get()) }

    // Feature: Login
    single { LoginDataStore(androidContext()) }
    single<IRepositoryDataStore> { RepositoryDataStore(get()) }
    factory { GetTokenUseCase(get()) }
    factory { SaveTokenUseCase(get()) }

    // Feature: Notification / Navigation
    viewModel { NavigationViewModel() }
}