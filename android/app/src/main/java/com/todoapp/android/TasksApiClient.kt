package com.todoapp.android

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * 10.0.2.2 is the Android emulator's alias for the host machine's localhost,
 * where the Node.js/Express backend runs on port 3000.
 */
object TasksApiClient {
    val service: TasksApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TasksApi::class.java)
    }
}
