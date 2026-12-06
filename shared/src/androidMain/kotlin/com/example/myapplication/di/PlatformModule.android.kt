package com.example.myapplication.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.getDatabaseBuilder
import com.example.myapplication.data.local.getRoomDatabase

actual fun platformModule(): Module = module {
    single { KSafe(get<Context>()) }
    single<AppDatabase> { getRoomDatabase(getDatabaseBuilder(get<Context>())) }
}