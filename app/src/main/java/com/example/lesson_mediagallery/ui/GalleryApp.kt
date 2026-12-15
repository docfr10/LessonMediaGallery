package com.example.lesson_mediagallery.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.lesson_mediagallery.model.PhotoSource
import com.example.lesson_mediagallery.ui.navigation.GalleryGridRoute
import com.example.lesson_mediagallery.ui.navigation.PhotoViewerRoute
import com.example.lesson_mediagallery.ui.screens.GalleryGridScreen
import com.example.lesson_mediagallery.ui.screens.PhotoViewerScreen
import com.example.lesson_mediagallery.ui.viewModel.GalleryViewModel
import com.example.lesson_mediagallery.util.CameraMediaHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryApp(
    galleryViewModel: GalleryViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    // Переменная для хранения фото
    val photos by galleryViewModel.photos.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val isViewerScreen = backStackEntry?.destination?.hasRoute<PhotoViewerRoute>() == true

    // Проверка статуса разрешения CAMERA
    var hasCameraPermission by remember {
        mutableStateOf(
            CameraMediaHelper.hasCameraPermission(context)
        )
    }

    // Проверка статуса разрешения CAMERA при смене жизненного цикла активности
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasCameraPermission = CameraMediaHelper.hasCameraPermission(context)
    }

    // Хранение ссылки на сделанное изображение
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    // Создание контракта съемки через камеру на весь экран
    val takePictureLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.TakePicture()) {
            val savedUri = pendingCameraUri
            if (it && savedUri != null) {
                galleryViewModel.addPhoto(savedUri.toUri(), PhotoSource.CAMERA)
            }

            pendingCameraUri = null
        }

    // Сохранение фото
    val launchCameraNewUri = {
        val uri = CameraMediaHelper.createCameraImageUri(context)
        pendingCameraUri = uri.toString()
        takePictureLauncher.launch(uri)
    }

    // Запрос разрешения на использование камеры
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {
            hasCameraPermission = it

            if (it)
                launchCameraNewUri()
            else
                CameraMediaHelper.openAppSystemSettings(context)
        }

    // Одиночный выбор фото из системной галереи
    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) {
        // Просмотр существования выбранной фотографии
        if (it != null)
            galleryViewModel.addPhoto(it, PhotoSource.GALLERY)
    }

    // Множественный выбор фото из системной галереи
    val multiplePhotoPicker = rememberLauncherForActivityResult(
        // Выбираем в контракте несколько фото и ограничеваем выбор 5 фотографиями
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) {
        // Просмотр существования выбранных фотографий
        if (it != null)
            galleryViewModel.addPhotos(it, PhotoSource.GALLERY)
    }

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
                        // Запуск выбора одной фотографии из галереи
                        singlePhotoPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    onPickMultipleClick = {
                        // Запуск выбора нескольких фотографии из галереи
                        multiplePhotoPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    onTakeCameraPhotoClick = {
                        if (CameraMediaHelper.hasCameraPermission(context))
                            launchCameraNewUri()
                        else
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onOpenAppSettingsClick = {
                        CameraMediaHelper.openAppSystemSettings(context)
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
                        Toast.makeText(
                            context,
                            "Лайв-шаг 4: Поделиться $uriString",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onDeletePhotoClick = galleryViewModel::removePhoto,
                    onEmptyGalleryBack = { navController.popBackStack() }
                )
            }
        }
    }
}
