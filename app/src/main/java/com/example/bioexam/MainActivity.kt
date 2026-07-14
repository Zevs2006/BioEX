package com.example.bioexam

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bioexam.data.ProgressManager

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализируем ProgressManager
        ProgressManager.init(this)
    }
}