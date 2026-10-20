package io.davidosemwota.supes

import io.davidosemwota.supes.di.repositoryModule
import io.davidosemwota.supes.di.sharedModule
import io.davidosemwota.supes.domain.repositories.SuperHeroRepository
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools

class KoinHelper : KoinComponent {

    fun superHeroRepository(): SuperHeroRepository = get()
}

val iosModule = module {

}

fun initKoin() {
    Napier.base(DebugAntilog())
    startKoin {
        modules(
            iosModule,
            sharedModule,
            repositoryModule,
        )
    }
}

fun initKoinIfNeeded() {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        initKoin()
    }
}