package io.davidosemwota.supes.di

import io.davidosemwota.supes.common.NETWORK_TAG
import io.davidosemwota.supes.data.remote.SuperHeroApi
import io.davidosemwota.supes.data.remote.SuperHeroApiImpl
import io.davidosemwota.supes.domain.repositories.SuperHeroRepository
import io.davidosemwota.supes.data.repositories.SuperHeroRepositoryImpl
import io.github.aakira.napier.Napier
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.serialization.json.Json
import org.koin.dsl.module


val sharedModule = module {
    single<HttpClient>{
        HttpClient {
            expectSuccess = true

            install(Logging) {
                logger =  object: Logger {
                    override fun log(message: String) {
                        Napier.d("HTTP Client : $message", null, NETWORK_TAG)
                    }
                }
                level = LogLevel.ALL
            }

            HttpResponseValidator {
                handleResponseException { cause: Throwable ->
                    Napier.e("HTTP exception: ${cause.message}", cause, NETWORK_TAG)
                    throw cause
                }
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    useAlternativeNames = false
                })
            }
        }
    }

    single { Dispatchers.IO }

    single<SuperHeroApi>{
        SuperHeroApiImpl(get())
    }
}

val repositoryModule = module {
    single<SuperHeroRepository> {
        SuperHeroRepositoryImpl(get(),get())
    }
}