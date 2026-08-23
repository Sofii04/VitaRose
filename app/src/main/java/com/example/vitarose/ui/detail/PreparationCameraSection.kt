package com.example.vitarose.ui.detail

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.vitarose.ui.theme.ButtonShape
import com.example.vitarose.ui.theme.CardShape

private enum class CameraUiState { Idle, Denied, PermanentlyDenied, Error }

/**
 * Solicita CAMERA solo como consecuencia del botón y recibe el preview mediante Activity Result APIs.
 * La fotografía permanece en memoria y nunca se envía a servicios externos.
 */
@Composable
fun PreparationCameraSection(recipeName: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context.findActivity()
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var cameraState by rememberSaveable { mutableStateOf(CameraUiState.Idle) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            photo = bitmap
            cameraState = CameraUiState.Idle
        } else {
            cameraState = CameraUiState.Error
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            cameraState = CameraUiState.Idle
            runCatching { cameraLauncher.launch(null) }
                .onFailure { cameraState = CameraUiState.Error }
        } else {
            cameraState = if (activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == false) {
                CameraUiState.PermanentlyDenied
            } else {
                CameraUiState.Denied
            }
        }
    }

    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        cameraState = if (context.hasCameraPermission()) CameraUiState.Idle else CameraUiState.PermanentlyDenied
    }

    fun openCamera() {
        if (context.hasCameraPermission()) {
            runCatching { cameraLauncher.launch(null) }
                .onFailure { cameraState = CameraUiState.Error }
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Button(onClick = ::openCamera, modifier = Modifier.fillMaxWidth(), shape = ButtonShape) {
            Text("Fotografiar mi preparación")
        }

        when (cameraState) {
            CameraUiState.Denied -> CameraMessage(
                message = "Necesitamos acceso a la cámara para fotografiar tu preparación.",
                actionLabel = "Volver a solicitar",
                onAction = { permissionLauncher.launch(Manifest.permission.CAMERA) }
            )
            CameraUiState.PermanentlyDenied -> CameraMessage(
                message = "El permiso de cámara está desactivado. Puedes habilitarlo desde los ajustes de la aplicación.",
                actionLabel = "Abrir ajustes",
                onAction = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri()
                    )
                    settingsLauncher.launch(intent)
                }
            )
            CameraUiState.Error -> CameraMessage(
                message = "No pudimos abrir la cámara o no se tomó una fotografía.",
                actionLabel = "Intentar de nuevo",
                onAction = ::openCamera
            )
            CameraUiState.Idle -> Unit
        }

        photo?.let { bitmap ->
            Text("Mi preparación", style = MaterialTheme.typography.titleLarge)
            Card(
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Fotografía de mi preparación de $recipeName",
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun CameraMessage(message: String, actionLabel: String, onAction: () -> Unit) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onAction, shape = ButtonShape) { Text(actionLabel) }
            }
        }
    }
}

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
