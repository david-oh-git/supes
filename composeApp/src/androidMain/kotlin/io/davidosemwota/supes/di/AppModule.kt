package io.davidosemwota.supes.di

import io.davidosemwota.supes.features.search.SearchViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {
    viewModel { SearchViewModel(get()) }
}