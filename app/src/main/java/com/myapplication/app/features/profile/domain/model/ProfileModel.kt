package com.myapplication.app.features.profile.domain.model

import com.myapplication.app.features.github.domain.model.UrlPath
import com.myapplication.app.features.login.domain.model.Email
import com.myapplication.app.features.profile.domain.model.vo.Cellphone
import com.myapplication.app.features.profile.domain.model.vo.Name
import com.myapplication.app.features.profile.domain.model.vo.Summary

data class ProfileModel(
    val pathUrl: UrlPath,
    val name: Name,
    val email: Email,
    val cellphone: Cellphone,
    val summary: Summary
)
