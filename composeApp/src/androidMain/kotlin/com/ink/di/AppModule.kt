package com.ink.di

import com.ink.shared.data.local.DatabaseDriverFactory
import com.ink.shared.data.repository.JournalRepositoryImpl
import com.ink.shared.database.InkDatabase
import com.ink.shared.domain.repository.JournalRepository
import com.ink.ui.screens.entry.EntryViewModel
import com.ink.ui.screens.home.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Database
    single { DatabaseDriverFactory(androidContext()) }
    single { InkDatabase(get<DatabaseDriverFactory>().createDriver()) }

    // Repository
    single<JournalRepository> { JournalRepositoryImpl(get()) }

    // ViewModels
    viewModel { HomeViewModel(get()) }
    viewModel { EntryViewModel(get()) }
}
