package com.example.lesson_mediagallery.ui.navigation

import kotlinx.serialization.Serializable

// Главный экран с панелью добавления и плиткой фотографий LazyVerticalGrid
@Serializable
data object GalleryGridRoute

// Полноэкранный просмотрщик с перелистыванием фотографий через HorizontalPager
@Serializable
data class PhotoViewerRoute(val initialPhotoId: Long)
