package io.davidosemwota.supes

import android.app.Application
import io.davidosemwota.supes.di.repositoryModule
import io.davidosemwota.supes.di.sharedModule
import io.davidosemwota.supes.di.viewModelModule
import io.davidosemwota.supes.util.initNapier
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SupesApplication  : Application()  {

    override fun onCreate() {
        super.onCreate()
        initNapier()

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