package com.example.pertemuan14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan14.modeldata.DetailSiswa
import com.example.pertemuan14.modeldata.UIStateSiswa
import com.example.pertemuan14.modeldata.toDataSiswa
import com.example.pertemuan14.modeldata.toUiStateSiswa
import com.example.pertemuan14.repositori.RepositorySiswa
import kotlinx.coroutines.launch

class EditViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    fun loadSiswa(id: Long) {
        viewModelScope.launch {
            val siswa = repositorySiswa.getSatuSiswa(id)
            if (siswa != null) {
                uiStateSiswa = siswa.toUiStateSiswa(true)
            }
        }
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    suspend fun updateSiswa() {
        if (validasiInput()) {
            repositorySiswa.editSatuSiswa(
                uiStateSiswa.detailSiswa.id,
                uiStateSiswa.detailSiswa.toDataSiswa()
            )
        }
    }
}