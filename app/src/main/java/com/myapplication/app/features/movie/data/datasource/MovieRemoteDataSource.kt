package com.myapplication.app.features.movie.data.datasource

import com.myapplication.app.features.github.domain.model.UrlPath
import com.myapplication.app.features.movie.data.api.IMovieService
import com.myapplication.app.features.movie.domain.model.MovieModel

class MovieRemoteDataSource(
    private val movieService: IMovieService,
    private val apiKey: String
) {
    suspend fun fetchPopularMovies(): Result<List<MovieModel>> {
        val response = movieService.fetchPopularMovies(apiKey = apiKey)
        return if (response.isSuccessful) {
            val moviePage = response.body()
            if (moviePage != null) {
                return Result.success(moviePage.results.map { dto ->  MovieModel(dto.id,
                    UrlPath("https://image.tmdb.org/t/p/w185" + dto.pathUrl), dto.title, dto.popularity) } )
            }
            Result.success(emptyList())
        } else {
            Result.failure(Exception("Error"))
        }
    }
}