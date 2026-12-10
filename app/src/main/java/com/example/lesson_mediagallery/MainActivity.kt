package com.example.lesson_mediagallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lesson_mediagallery.ui.GalleryApp
import com.example.lesson_mediagallery.ui.theme.LessonMediaGalleryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LessonMediaGalleryTheme {
                GalleryApp()
            }
        }
    }
}
