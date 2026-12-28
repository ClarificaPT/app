package com.example.clarifica.features.medications.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

internal data class MedicationLabelCaptureResult(
    val fields: MedicationLabelFields,
    val message: String
)

@Composable
internal fun rememberMedicationLabelCapture(
    onResult: (MedicationLabelCaptureResult) -> Unit,
    onError: (String) -> Unit,
    onLoadingChanged: (Boolean) -> Unit = {}
): () -> Unit {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnError by rememberUpdatedState(onError)
    val currentOnLoadingChanged by rememberUpdatedState(onLoadingChanged)
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }

    fun preparePhoto(): Uri? = try {
        val directory = File(context.cacheDir, "medication-photos").apply { mkdirs() }
        val file = File.createTempFile("medication-label-", ".jpg", directory)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).also { uri ->
            photoFile = file
            photoUri = uri
        }
    } catch (_: Exception) {
        currentOnError("Não foi possível preparar a fotografia. Podes preencher os campos manualmente.")
        null
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        val imageUri = photoUri
        if (!captured || imageUri == null) {
            photoFile?.delete()
            photoFile = null
            photoUri = null
        } else {
            currentOnLoadingChanged(true)
            try {
                val image = InputImage.fromFilePath(context, imageUri)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        val lines = result.textBlocks.flatMap { block ->
                            block.lines.map { line ->
                                MedicationLabelOcrLine(line.text, line.boundingBox?.height() ?: 0)
                            }
                        }
                        val fields = MedicationLabelOcrParser.parse(result.text, lines)
                        val message = when {
                            fields.name != null -> "Encontrámos alguns dados. Revê o nome, o tipo e a dosagem nos passos seguintes."
                            fields.form != null || fields.strength != null -> "Reconhecemos o tipo ou a dosagem, mas não o nome. Escreve o nome manualmente."
                            else -> "Não encontrámos dados suficientes. Podes preencher os campos manualmente."
                        }
                        currentOnResult(MedicationLabelCaptureResult(fields, message))
                    }
                    .addOnFailureListener {
                        currentOnResult(
                            MedicationLabelCaptureResult(
                                MedicationLabelFields(null, null, null, null),
                                "Não foi possível ler esta fotografia. Podes preencher os campos manualmente."
                            )
                        )
                    }
                    .addOnCompleteListener {
                        recognizer.close()
                        photoFile?.delete()
                        photoFile = null
                        photoUri = null
                        currentOnLoadingChanged(false)
                    }
            } catch (_: Exception) {
                photoFile?.delete()
                photoFile = null
                photoUri = null
                currentOnLoadingChanged(false)
                currentOnResult(
                    MedicationLabelCaptureResult(
                        MedicationLabelFields(null, null, null, null),
                        "Não foi possível abrir esta fotografia. Podes preencher os campos manualmente."
                    )
                )
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) preparePhoto()?.let { uri -> cameraLauncher.launch(uri) }
        else currentOnError("A permissão da câmara é necessária para fotografar. Podes preencher os campos manualmente.")
    }

    return remember(context, cameraLauncher, permissionLauncher) {
        {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                preparePhoto()?.let { uri -> cameraLauncher.launch(uri) }
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
}
