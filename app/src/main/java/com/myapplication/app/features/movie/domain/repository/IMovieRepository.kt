package com.myapplication.app.features.movie.domain.repository

import com.myapplication.app.features.movie.domain.model.MovieModel

interface IMovieRepository {
    suspend fun fetchPopularMovies(): Result<List<MovieModel>>
    suspend fun rateMovie(movieId: Int, rating: Int): Result<Unit>
}