package com.myapplication.app.features.movie.domain.usecase

import com.myapplication.app.features.movie.domain.model.MovieModel
import com.myapplication.app.features.movie.domain.repository.IMovieRepository

class FetchPopularMoviesUseCase(
    private val movieRepository: IMovieRepository
) {
    suspend fun invoke(): Result<List<MovieModel>> {
        return movieRepository.fetchPopularMovies()
    }
}