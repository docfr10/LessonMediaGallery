package com.example.lesson_mediagallery.ui

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.lesson_mediagallery.ui.navigation.GalleryGridRoute
import com.example.lesson_mediagallery.ui.navigation.PhotoViewerRoute
import com.example.lesson_mediagallery.ui.screens.GalleryGridScreen
import com.example.lesson_mediagallery.ui.screens.PhotoViewerScreen
import com.example.lesson_mediagallery.ui.viewModel.GalleryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryApp(
    galleryViewModel: GalleryViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val photos by galleryViewModel.photos.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val isViewerScreen = backStackEntry?.destination?.hasRoute<PhotoViewerRoute>() == true

    // Статус разрешения CAMERA (пока заглушка false — подключим на Лайв-шаге 3)
    var hasCameraPermission by remember { mutableStateOf(false) }

    // TODO (Лайв-шаг 1): Добавить лончеры PickVisualMedia и PickMultipleVisualMedia(5)
    // TODO (Лайв-шаг 3): Добавить состояние pendingCameraUri, лончер TakePicture() и RequestPermission()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (isViewerScreen) "Просмотр снимка" else "Медиа и Галерея")
                },
                navigationIcon = {
                    if (isViewerScreen) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад"
                            )
                        }
                    }
                },
                actions = {
                    if (!isViewerScreen && photos.isNotEmpty()) {
                        IconButton(onClick = galleryViewModel::clearAll) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Очистить галерею"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = GalleryGridRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<GalleryGridRoute> {
                GalleryGridScreen(
                    photos = photos,
                    hasCameraPermission = hasCameraPermission,
                    onPickSingleClick = {
                        // TODO (Лайв-шаг 1): Открыть одиночный системный Photo Picker
                        Toast.makeText(context, "Лайв-шаг 1: Одиночный Photo Picker", Toast.LENGTH_SHORT).show()
                    },
                    onPickMultipleClick = {
                        // TODO (Лайв-шаг 1): Открыть множественный Photo Picker (до 5 фото)
                        Toast.makeText(context, "Лайв-шаг 1: Мультивыбор до 5 фото", Toast.LENGTH_SHORT).show()
                    },
                    onTakeCameraPhotoClick = {
                        // TODO (Лайв-шаг 3): Проверить разрешение CAMERA, создать Uri через FileProvider и запустить камеру
                        Toast.makeText(context, "Лайв-шаг 3: Съёмка на камеру", Toast.LENGTH_SHORT).show()
                    },
                    onOpenAppSettingsClick = {
                        // TODO (Лайв-шаг 3): Открыть системные настройки приложения
                        Toast.makeText(context, "Лайв-шаг 3: Настройки приложения", Toast.LENGTH_SHORT).show()
                    },
                    onPhotoClick = { photoId ->
                        navController.navigate(PhotoViewerRoute(initialPhotoId = photoId))
                    },
                    onDeletePhotoClick = galleryViewModel::removePhoto
                )
            }

            composable<PhotoViewerRoute> { entry ->
                val route = entry.toRoute<PhotoViewerRoute>()
                PhotoViewerScreen(
                    photos = photos,
                    initialPhotoId = route.initialPhotoId,
                    onSharePhotoClick = { uriString ->
                        // TODO (Лайв-шаг 4): Отправить изображение через системный Sharesheet (ACTION_SEND image/*)
                        Toast.makeText(context, "Лайв-шаг 4: Поделиться $uriString", Toast.LENGTH_SHORT).show()
                    },
                    onDeletePhotoClick = galleryViewModel::removePhoto,
                    onEmptyGalleryBack = { navController.popBackStack() }
                )
            }
        }
    }
}
