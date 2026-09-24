package com.example.myapplication.data.network.dto

import com.example.myapplication.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id ?: "",
        fullName = fullname?.trim() ?: "(no name)",
        email = email?.trim() ?: "",
        birthdate = birthdate ?: "(not set)"
    )
}