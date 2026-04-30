package io.davidosemwota.supes

import android.app.Application
import io.davidosemwota.supes.di.repositoryModule
import io.davidosemwota.supes.di.sharedModule
import io.davidosemwota.supes.di.viewModelModule
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SupesApplication  : Application()  {

    override fun onCreate() {
        super.onCreate()

        Napier.base(DebugAntilog())

        startKoin {
            androidContext(this@SupesApplication)
            modules(
                sharedModule,
                repositoryModule,
                viewModelModule
            )
        }
    }
}