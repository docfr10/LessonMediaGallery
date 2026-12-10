package com.example.lesson_mediagallery.ui.viewModel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.lesson_mediagallery.model.GalleryPhoto
import com.example.lesson_mediagallery.model.PhotoSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ViewModel хранит список добавленных фотографий при поворотах экрана и переходах между сеткой и пейджером
class GalleryViewModel : ViewModel() {

    private var nextId = 1L

    private val _photos = MutableStateFlow<List<GalleryPhoto>>(emptyList())
    val photos: StateFlow<List<GalleryPhoto>> = _photos.asStateFlow()

    fun addPhoto(uri: Uri, source: PhotoSource) {
        val newItem = GalleryPhoto(
            id = nextId++,
            uriString = uri.toString(),
            source = source
        )
        // Новые снимки добавляем в начало сетки
        _photos.update { current -> listOf(newItem) + current }
    }

    fun addPhotos(uris: List<Uri>, source: PhotoSource) {
        if (uris.isEmpty()) return
        val newItems = uris.map { uri ->
            GalleryPhoto(
                id = nextId++,
                uriString = uri.toString(),
                source = source
            )
        }
        _photos.update { current -> newItems + current }
    }

    fun removePhoto(photoId: Long) {
        _photos.update { current -> current.filterNot { it.id == photoId } }
    }

    fun clearAll() {
        _photos.value = emptyList()
    }
}
