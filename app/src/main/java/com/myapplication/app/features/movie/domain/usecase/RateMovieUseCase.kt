package com.myapplication.app.features.movie.domain.usecase

import com.myapplication.app.features.movie.domain.repository.IMovieRepository

class RateMovieUseCase(private val movieRepository: IMovieRepository) {

    suspend fun invoke(movieId: Int, rating: Int): Result<Unit> {
        return movieRepository.rateMovie(movieId, rating)
    }
}