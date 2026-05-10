package com.example.vacationrentalcalendar.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.vacationrentalcalendar.data.parser.BookingImporter
import com.example.vacationrentalcalendar.data.repository.BookingRepository
import java.io.InputStream

class ImportViewModel(private val repository: BookingRepository) : ViewModel() {

    private val _importStatus = MutableLiveData<ImportStatus>()
    val importStatus: LiveData<ImportStatus> = _importStatus

    private val _successMessage = MutableLiveData<String>()
    val successMessage: LiveData<String> = _successMessage

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun importFromCSV(inputStream: InputStream) {
        viewModelScope.launch {
            try {
                _importStatus.value = ImportStatus.PROCESSING
                val importer = BookingImporter()
                val bookings = importer.importFromCSV(inputStream)

                if (bookings.isEmpty()) {
                    _errorMessage.value = "No se encontraron reservas en el archivo CSV"
                    _importStatus.value = ImportStatus.ERROR
                    return@launch
                }

                bookings.forEach { booking ->
                    repository.insert(booking)
                }

                _successMessage.value = "Se importaron ${bookings.size} reservas correctamente"
                _importStatus.value = ImportStatus.SUCCESS
            } catch (e: Exception) {
                _errorMessage.value = "Error al importar CSV: ${e.message}"
                _importStatus.value = ImportStatus.ERROR
            }
        }
    }

    fun importFromICS(inputStream: InputStream) {
        viewModelScope.launch {
            try {
                _importStatus.value = ImportStatus.PROCESSING
                val importer = BookingImporter()
                val bookings = importer.importFromICS(inputStream)

                if (bookings.isEmpty()) {
                    _errorMessage.value = "No se encontraron eventos en el archivo ICS"
                    _importStatus.value = ImportStatus.ERROR
                    return@launch
                }

                bookings.forEach { booking ->
                    repository.insert(booking)
                }

                _successMessage.value = "Se importaron ${bookings.size} reservas correctamente"
                _importStatus.value = ImportStatus.SUCCESS
            } catch (e: Exception) {
                _errorMessage.value = "Error al importar ICS: ${e.message}"
                _importStatus.value = ImportStatus.ERROR
            }
        }
    }

    fun resetStatus() {
        _importStatus.value = null
        _successMessage.value = ""
        _errorMessage.value = ""
    }
}

enum class ImportStatus {
    PROCESSING,
    SUCCESS,
    ERROR
}

class ImportViewModelFactory(private val repository: BookingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ImportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ImportViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
