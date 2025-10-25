package com.myapplication.app.features.profile.domain.repository

import com.myapplication.app.features.profile.domain.model.ProfileModel

interface IProfileRepository {
    fun fetchData(): Result<ProfileModel>
}