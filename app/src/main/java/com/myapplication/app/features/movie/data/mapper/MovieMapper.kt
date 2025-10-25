package com.myapplication.app.features.movie.data.mapper

import com.myapplication.app.features.movie.data.database.entity.MovieEntity
import com.myapplication.app.features.movie.domain.model.MovieModel

fun MovieModel.toEntity(rate: Int) : MovieEntity {
    return MovieEntity(
        id = id,
        rate = rate,
        popularity = popularity
    )
}