package com.example.lesson_mediagallery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lesson_mediagallery.model.GalleryPhoto
import com.example.lesson_mediagallery.util.UriPhotoImage

// 1. Главный экран: управление медиа + сетка плиток LazyVerticalGrid
@Composable
fun GalleryGridScreen(
    photos: List<GalleryPhoto>,
    hasCameraPermission: Boolean,
    onPickSingleClick: () -> Unit,
    onPickMultipleClick: () -> Unit,
    onTakeCameraPhotoClick: () -> Unit,
    onOpenAppSettingsClick: () -> Unit,
    onPhotoClick: (Long) -> Unit,
    onDeletePhotoClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        MediaControlHeader(
            hasCameraPermission = hasCameraPermission,
            photoCount = photos.size,
            onPickSingleClick = onPickSingleClick,
            onPickMultipleClick = onPickMultipleClick,
            onTakeCameraPhotoClick = onTakeCameraPhotoClick,
            onOpenAppSettingsClick = onOpenAppSettingsClick
        )

        if (photos.isEmpty()) {
            EmptyGalleryPlaceholder(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            // Адаптивная плитка: система сама рассчитает число колонок под ширину экрана (телефон/планшет/поворот)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 115.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = photos, key = { it.id }) { photo ->
                    PhotoGridCell(
                        photo = photo,
                        onClick = { onPhotoClick(photo.id) },
                        onDeleteClick = { onDeletePhotoClick(photo.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaControlHeader(
    hasCameraPermission: Boolean,
    photoCount: Int,
    onPickSingleClick: () -> Unit,
    onPickMultipleClick: () -> Unit,
    onTakeCameraPhotoClick: () -> Unit,
    onOpenAppSettingsClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (hasCameraPermission) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.Warning
                        },
                        contentDescription = null,
                        tint = if (hasCameraPermission) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                    Text(
                        text = if (hasCameraPermission) {
                            "Камера разрешена • Снимков: $photoCount"
                        } else {
                            "Камера ещё не разрешена • Снимков: $photoCount"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                IconButton(onClick = onOpenAppSettingsClick) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Настройки приложения"
                    )
                }
            }

            // Кнопки системного Photo Picker (не требуют разрешений!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPickSingleClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("1 фото")
                }

                OutlinedButton(
                    onClick = onPickMultipleClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("До 5 фото")
                }
            }

            // Кнопка съёмки в полном качестве через камеру + FileProvider
            Button(
                onClick = onTakeCameraPhotoClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" Снять на камеру (FileProvider)")
            }
        }
    }
}

@Composable
private fun PhotoGridCell(
    photo: GalleryPhoto,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        UriPhotoImage(
            uriString = photo.uriString,
            contentDescription = photo.source.badgeText,
            contentScale = ContentScale.Crop,
            maxDimensionPx = 512,
            modifier = Modifier.fillMaxSize()
        )

        // Плашка источника (Галерея / Камера) в левом нижнем углу
        Surface(
            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
        ) {
            Text(
                text = photo.source.badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Кнопка удаления миниатюры в правом верхнем углу
        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(28.dp)
                .background(
                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Удалить",
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun EmptyGalleryPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Галерея пока пуста.\nВыберите снимки через Photo Picker или сделайте кадр камерой!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// 2. Полноэкранный экран просмотра с перелистыванием свайпом (HorizontalPager)
@Composable
fun PhotoViewerScreen(
    photos: List<GalleryPhoto>,
    initialPhotoId: Long,
    onSharePhotoClick: (String) -> Unit,
    onDeletePhotoClick: (Long) -> Unit,
    onEmptyGalleryBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Если пользователь удалил последнюю фотографию прямо в просмотрщике — возвращаемся к сетке
    LaunchedEffect(photos.isEmpty()) {
        if (photos.isEmpty()) {
            onEmptyGalleryBack()
        }
    }

    if (photos.isEmpty()) return

    val initialPage = photos.indexOfFirst { it.id == initialPhotoId }.coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { photos.size }
    )

    val currentPageIndex = pagerState.currentPage.coerceIn(0, photos.lastIndex)
    val currentPhoto = photos[currentPageIndex]

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Карусель полноэкранных фотографий (листается свайпом влево/вправо)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val item = photos[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                UriPhotoImage(
                    uriString = item.uriString,
                    contentDescription = item.source.badgeText,
                    contentScale = ContentScale.Fit,
                    maxDimensionPx = 1600,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }

        // Нижняя панель информации и действий с текущим слайдом
        Surface(
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Фото ${currentPageIndex + 1} из ${photos.size} • Источник: ${currentPhoto.source.badgeText}",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onSharePhotoClick(currentPhoto.uriString) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Text(" Поделиться")
                    }

                    OutlinedButton(
                        onClick = { onDeletePhotoClick(currentPhoto.id) }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить снимок")
                    }
                }
            }
        }
    }
}
