package com.myapplication.app.features.movie.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "movies")
data class MovieEntity(

    @PrimaryKey()
    @ColumnInfo(name = "id")
    var id: Int = 0,

    @ColumnInfo(name = "rate")
    var rate: Int = 0,

    @ColumnInfo(name = "popularity")
    var popularity: String? = null
)

