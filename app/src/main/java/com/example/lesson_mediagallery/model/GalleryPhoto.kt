package com.example.lesson_mediagallery.model

// Источник, откуда фотография попала в нашу галерею
enum class PhotoSource(val badgeText: String) {
    GALLERY("Галерея"),
    CAMERA("Камера")
}

// Модель одной фотографии в сетке и полноэкранном просмотрщике
data class GalleryPhoto(
    val id: Long,
    val uriString: String,
    val source: PhotoSource
)
