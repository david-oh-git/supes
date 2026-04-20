package io.davidosemwota.supes.di

import io.davidosemwota.supes.network.SuperHeroApi
import io.davidosemwota.supes.network.SuperHeroApiImpl
import io.davidosemwota.supes.repositories.SuperHeroRepository
import io.davidosemwota.supes.repositories.SuperHeroRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.serialization.json.Json
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single


val sharedModule = module {
    single<HttpClient>{
        HttpClient {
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