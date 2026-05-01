package io.davidosemwota.supes.di

import io.davidosemwota.supes.common.NETWORK_TAG
import io.davidosemwota.supes.network.SuperHeroApi
import io.davidosemwota.supes.network.SuperHeroApiImpl
import io.davidosemwota.supes.repositories.SuperHeroRepository
import io.davidosemwota.supes.repositories.SuperHeroRepositoryImpl
import io.github.aakira.napier.Napier
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.statement.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.serialization.json.Json
import org.koin.dsl.module


val sharedModule = module {
    single<HttpClient>{
        HttpClient {
            install(Logging) {
                logger =  object: Logger {
                    override fun log(message: String) {
                        Napier.d("HTTP Client : $message", null, NETWORK_TAG)
                    }
                }
                level = LogLevel.ALL
            }

            HttpResponseValidator {
                validateResponse { response: HttpResponse ->
                    val statusCode = response.status.value
                    Napier.v("Status code: $statusCode", null, NETWORK_TAG)
                    if (statusCode >= 400) {
                        // Log the error
                        Napier.v("HTTP Error: $statusCode")
                        // Optionally throw to handle in try-catch

                    }
                }
                handleResponseException { cause: Throwable ->
                    // Log exceptions (e.g., network errors)
                    Napier.v("Exception: ${cause.message}")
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
        SuperHeroApiImpl(get(),get())
    }
}

val repositoryModule = module {
    single<SuperHeroRepository> {
        SuperHeroRepositoryImpl(get(),get())
    }
}