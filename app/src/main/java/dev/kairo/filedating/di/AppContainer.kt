package dev.kairo.filedating.di

import android.content.Context

/**
 * Manual dependency injection container scoped to the application lifecycle.
 */
class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext
}
