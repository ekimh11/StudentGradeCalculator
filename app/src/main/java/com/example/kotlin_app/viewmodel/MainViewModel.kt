package com.example.kotlin_app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlin_app.model.Student
import com.example.kotlin_app.util.ExcelHelper
import com.example.kotlin_app.util.PdfHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadExcelFile(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val result = ExcelHelper.readExcelFile(context, uri)
                if (result.isEmpty()) {
                    _errorMessage.value = "No data found in the file."
                } else {
                    _students.value = result
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error reading file: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exportToPdf(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                PdfHelper.generatePdf(context, uri, _students.value)
            } catch (e: Exception) {
                _errorMessage.value = "Error exporting PDF: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
