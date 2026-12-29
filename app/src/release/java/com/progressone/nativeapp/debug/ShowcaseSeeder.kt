package com.progressone.nativeapp.debug

import android.content.Context
import android.content.Intent
import com.progressone.nativeapp.data.LocalStore

/** Release builds perform zero demo seeding. */
object ShowcaseSeeder {
    fun maybeSeed(context: Context, intent: Intent?, store: LocalStore) = Unit
}
