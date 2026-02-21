package com.odevs.flowlio.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.odevs.flowlio.data.repository.ImportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.content.Context
import com.odevs.flowlio.data.database.AppDatabase


sealed interface ImportState {
    data object Idle : ImportState
    data object Running : ImportState
    data class Done(val count: Int) : ImportState
    data class Error(val message: String) : ImportState
}

class ImportViewModel(
    private val repo: ImportRepository = ImportRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<ImportState>(ImportState.Idle)
    val state: StateFlow<ImportState> = _state

    fun importStatement(context: Context, db: AppDatabase, uri: Uri) {
        viewModelScope.launch {
            _state.value = ImportState.Running
            try {
                val inserted = repo.importFromUri(context, db, uri)
                _state.value = ImportState.Done(inserted)
            } catch (e: Exception) {
                _state.value = ImportState.Error(e.message ?: "Ismeretlen hiba")
            }
        }
    }
}
