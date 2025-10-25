package com.myapplication.app.features.movie.data.repository

import com.myapplication.app.features.movie.data.datasource.MovieLocalDataSource
import com.myapplication.app.features.movie.data.datasource.MovieRemoteDataSource
import com.myapplication.app.features.movie.domain.model.MovieModel
import com.myapplication.app.features.movie.domain.repository.IMovieRepository

class MovieRepository(
    private val movieRemoteDataSource: MovieRemoteDataSource,
    private val movieLocalDataSource: MovieLocalDataSource
): IMovieRepository {
    override suspend fun fetchPopularMovies(): Result<List<MovieModel>> {
        return try {
            val remoteMovies = movieRemoteDataSource.fetchPopularMovies()
            remoteMovies.fold(
                onSuccess = { movies ->
                    val rateMovies = movies.map { movie ->
                        val rating = movieLocalDataSource.getRatingForMovie(movie.id)
                        movie.copy(  rating = rating)
                    }.sortedByDescending { it.rating }
                    Result.success(rateMovies)
                },
                onFailure = {
                    Result.failure(it)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun rateMovie(movieId: Int, rating: Int): Result<Unit> {
        movieLocalDataSource.rate(movieId, rating, popularity = "1888.5")
        return Result.success(Unit)
    }
}