package com.myapplication.app.features.movie.data.datasource

import com.myapplication.app.features.movie.data.database.dao.IMovieDao
import com.myapplication.app.features.movie.data.database.entity.MovieEntity

class MovieLocalDataSource ( val dao: IMovieDao
) {
    suspend fun rate(movieId: Int, rate: Int, popularity: String) {
        dao.insert(MovieEntity(movieId, rate, popularity))
    }

    suspend fun getRatingForMovie(movieId: Int): Int {
        return dao.getRatingForMovie(movieId) ?: 0
    }
}