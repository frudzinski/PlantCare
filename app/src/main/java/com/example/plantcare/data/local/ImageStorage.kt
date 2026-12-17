package com.example.plantcare.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ImageStorage(private val context: Context) {

    private val photosDir: File
        get() = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }

    fun createImageFile(): File =
        File(photosDir, "plant_${UUID.randomUUID()}.jpg")

    /** Adres pliku w formacie, który rozumie Coil i który zapisujemy w bazie. */
    fun uriOf(file: File): String = Uri.fromFile(file).toString()

    /**
     * Kopiuje zdjęcie wybrane z galerii do katalogu aplikacji.
     * Kopia jest konieczna – dostęp do zdjęcia z Photo Pickera jest tymczasowy.
     */
    suspend fun importFromUri(source: Uri): String = withContext(Dispatchers.IO) {
        val target = createImageFile()
        val input = context.contentResolver.openInputStream(source)
            ?: throw IOException("Nie można odczytać wybranego zdjęcia")
        input.use { stream ->
            target.outputStream().use { output -> stream.copyTo(output) }
        }
        uriOf(target)
    }

    /** Usuwa zdjęcie – tylko jeśli to nasz plik (nie ruszamy cudzych adresów). */
    suspend fun delete(uriString: String?) = withContext(Dispatchers.IO) {
        val path = uriString?.let { Uri.parse(it).path } ?: return@withContext
        val file = File(path)
        if (file.parentFile?.canonicalPath == photosDir.canonicalPath) {
            file.delete()
        }
    }

    /** Własny zakres korutyn – sprzątanie dokończy się nawet po zamknięciu ekranu. */
    private val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Usunięcie pliku w tle (np. gdy ViewModel jest właśnie niszczony). */
    fun deleteInBackground(uriString: String?) {
        if (uriString == null) return
        cleanupScope.launch { delete(uriString) }
    }

    private companion object {
        const val PHOTOS_DIR = "plant_photos"
    }
}