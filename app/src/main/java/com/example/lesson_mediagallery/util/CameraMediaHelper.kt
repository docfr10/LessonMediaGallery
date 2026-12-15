package com.example.lesson_mediagallery.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File

// Объект для добавления новых фото в системную папку приложения
object CameraMediaHelper {
    fun createCameraImageUri(context: Context): Uri {
        val cameraDir = File(context.cacheDir, "camera_photos").apply {
            mkdirs()
        }

        val photoFile = File.createTempFile(
            "IMG_${System.currentTimeMillis()}_.jpg", ".jpg", cameraDir
        )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileProvider",
            photoFile
        )
    }

    // Проверка выдачи разрешения на использование камеры
    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Перекидываение пользователя в настройки если он запретил камеру
    fun openAppSystemSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
        context.startActivity(intent)
    }

    // Поделиться фотографией через Intent
    fun sharePhoto(context: Context, uriString: String) {
        val imageUri = uriString.toUri()

        val shareIntent = Intent(Intent.ACTION_SEND)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).apply {
                type = "images/*"
                putExtra(Intent.EXTRA_STREAM, imageUri)
            }

        context.startActivity(
            Intent.createChooser(
                shareIntent, "Поделиться через"
            )
        )
    }
}




