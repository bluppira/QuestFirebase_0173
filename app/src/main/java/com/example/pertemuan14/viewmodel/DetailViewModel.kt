package com.example.pertemuan14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan14.modeldata.Siswa
import com.example.pertemuan14.repositori.RepositorySiswa
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data class Success(val siswa: Siswa) : StatusUiDetail
    object Error : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {
    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    fun loadSiswa(id: Long) {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            statusUiDetail = try {
                val siswa = repositorySiswa.getSatuSiswa(id)
                if (siswa != null) StatusUiDetail.Success(siswa) else StatusUiDetail.Error
            } catch (e: Exception) {
                StatusUiDetail.Error
            }
        }
    }

    fun hapusSiswa(id: Long, onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repositorySiswa.hapusSatuSiswa(id)
            } catch (e: Exception) {
                // abaikan
            }
            onSelesai()
        }
    }
}