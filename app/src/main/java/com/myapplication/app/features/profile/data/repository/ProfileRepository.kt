package com.myapplication.app.features.profile.data.repository

import com.myapplication.app.features.github.domain.model.UrlPath
import com.myapplication.app.features.login.domain.model.Email
import com.myapplication.app.features.profile.domain.model.ProfileModel
import com.myapplication.app.features.profile.domain.model.vo.Cellphone
import com.myapplication.app.features.profile.domain.model.vo.Name
import com.myapplication.app.features.profile.domain.model.vo.Summary
import com.myapplication.app.features.profile.domain.repository.IProfileRepository

class ProfileRepository: IProfileRepository {
    override fun fetchData(): Result<ProfileModel> {
        return Result.success(
            ProfileModel(
                name = Name.create("Jhonn Paul Ramirez Vasquez"),
                email = Email.create("jhonn.ramirez@ucb.edu.bo"),
                cellphone = Cellphone("79335992"),
                pathUrl = UrlPath("https://www.google.com/url?sa=i&url=https%3A%2F%2Fes.vecteezy.com%2Farte-vectorial%2F27699443-ion-particula-icono&psig=AOvVaw2Q5-66l3dKkNtqMfD3o1f3&ust=1761322208495000&source=images&cd=vfe&opi=89978449&ved=0CBUQjRxqFwoTCIiosdbaupADFQAAAAAdAAAAABAL"),
                summary = Summary.create("Estudiante de la Universidad Catolica Boliviana. Carrera de Ingenieria de Sistemas.")
            )
        )
    }
}