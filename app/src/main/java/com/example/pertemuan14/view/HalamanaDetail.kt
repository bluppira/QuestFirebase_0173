package com.example.pertemuan14.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pertemuan14.R
import com.example.pertemuan14.modeldata.Siswa
import com.example.pertemuan14.view.route.DestinasiDetail
import com.example.pertemuan14.viewmodel.DetailViewModel
import com.example.pertemuan14.viewmodel.PenyediaViewModel
import com.example.pertemuan14.viewmodel.StatusUiDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    idSiswa: Long,
    navigateBack: () -> Unit,
    navigateToEdit: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(idSiswa) { viewModel.loadSiswa(idSiswa) }
    var tampilDialogHapus by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navigateToEdit(idSiswa) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.btn_edit)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(id = R.dimen.padding_medium))
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            when (val status = viewModel.statusUiDetail) {
                is StatusUiDetail.Loading -> CircularProgressIndicator()
                is StatusUiDetail.Error -> Text(text = stringResource(R.string.tidak_ditemukan))
                is StatusUiDetail.Success -> {
                    DetailBody(siswa = status.siswa)
                    Button(
                        onClick = { tampilDialogHapus = true },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.btn_delete))
                    }
                }
            }
        }

        if (tampilDialogHapus) {
            AlertDialog(
                onDismissRequest = { tampilDialogHapus = false },
                title = { Text(stringResource(R.string.attention)) },
                text = { Text(stringResource(R.string.konfirmasi_hapus)) },
                confirmButton = {
                    TextButton(onClick = {
                        tampilDialogHapus = false
                        viewModel.hapusSiswa(idSiswa) { navigateBack() }
                    }) { Text(stringResource(R.string.yes)) }
                },
                dismissButton = {
                    TextButton(onClick = { tampilDialogHapus = false }) {
                        Text(stringResource(R.string.no))
                    }
                }
            )
        }
    }
}

@Composable
fun DetailBody(siswa: Siswa, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            BarisDetail(label = stringResource(R.string.nama), isi = siswa.nama)
            BarisDetail(label = stringResource(R.string.alamat), isi = siswa.alamat)
            BarisDetail(label = stringResource(R.string.telpon), isi = siswa.telpon)
        }
    }
}

@Composable
private fun BarisDetail(label: String, isi: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))
        Text(text = isi, style = MaterialTheme.typography.bodyLarge)
    }
}