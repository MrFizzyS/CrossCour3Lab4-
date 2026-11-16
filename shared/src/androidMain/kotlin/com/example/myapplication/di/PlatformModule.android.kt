package com.example.myapplication.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { KSafe(get<Context>()) }
}