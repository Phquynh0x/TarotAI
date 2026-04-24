package com.example.tarorai

import android.app.Application
import com.example.tarorai.data.TarotRepository
import com.example.tarorai.db.TarotDatabase

class TarotApplication : Application() {
    lateinit var repository: TarotRepository
    lateinit var database: TarotDatabase

    override fun onCreate() {
        super.onCreate()
        repository = TarotRepository()
        database = TarotDatabase.getInstance(this)
    }
}
