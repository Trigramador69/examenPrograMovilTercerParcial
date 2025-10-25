package com.myapplication.app.features.movie.domain.model

import com.myapplication.app.features.github.domain.model.UrlPath

data class MovieModel(
    val id: Int,
    val pathUrl: UrlPath,
    val title: String,
    val popularity: String,
    val rating: Int = 0
)