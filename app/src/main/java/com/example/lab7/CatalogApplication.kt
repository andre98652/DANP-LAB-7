package com.example.lab7

import android.app.Application
import com.example.lab7.di.AppContainer
import com.example.lab7.di.AppContainerImpl

class CatalogApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainerImpl()
    }
}
