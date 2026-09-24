package com.example.myapplication.data

import com.example.myapplication.core.AppResult
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.network.UserApiService
import com.example.myapplication.data.network.dto.NewUserDto
import com.example.myapplication.data.network.dto.UserDto
import com.example.myapplication.data.network.dto.toDomain
import com.example.myapplication.domain.model.User
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class UserRepository(
    private val api: UserApiService = NetworkModule.userApi
) {

    private suspend fun findUsers(
        email: String
    ): List<UserDto> {
        return try {
            api.findByEmail(email)
        } catch (e: HttpException) {
            if (e.code() == 404) {
                emptyList()
            } else {
                throw e
            }
        }
    }

    private suspend fun <T> safeCall(
        block: suspend () -> AppResult<T>
    ): AppResult<T> {
        return try {
            block()
        } catch (e: UnknownHostException) {
            AppResult.Failure.NoInternet
        } catch (e: SocketTimeoutException) {
            AppResult.Failure.Timeout
        } catch (e: HttpException) {
            AppResult.Failure.Unknown(
                "Server error ${e.code()}"
            )
        } catch (e: SerializationException) {
            AppResult.Failure.Unknown(
                "The server sent data we could not read."
            )
        } catch (e: IOException) {
            AppResult.Failure.NoInternet
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): AppResult<User> {

        return safeCall {

            val cleanEmail = email.trim()

            val matches = findUsers(cleanEmail)

            val found = matches.firstOrNull {
                it.email.equals(
                    cleanEmail,
                    ignoreCase = true
                ) && it.password == password
            }

            if (found == null) {
                AppResult.Failure.WrongLogin
            } else {
                AppResult.Success(
                    found.toDomain()
                )
            }
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        birthdate: String
    ): AppResult<User> {

        return safeCall {

            val cleanEmail = email.trim()

            val matches = findUsers(cleanEmail)

            val taken = matches.any {
                it.email.equals(
                    cleanEmail,
                    ignoreCase = true
                )
            }

            if (taken) {
                AppResult.Failure.EmailTaken
            } else {

                val saved = api.createUser(
                    NewUserDto(
                        fullname = fullName.trim(),
                        email = cleanEmail,
                        password = password,
                        birthdate = birthdate.trim()
                    )
                )

                AppResult.Success(
                    saved.toDomain()
                )
            }
        }
    }
}