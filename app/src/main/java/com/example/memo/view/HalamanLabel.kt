package com.example.memo.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.WarnaLabel
import com.example.memo.route.DestinasiLabel
import com.example.memo.viewmodel.LabelViewModel
import com.example.memo.viewmodel.PenyediaViewModel
import com.example.memo.viewmodel.StatusUiLabel
import com.example.memo.viewmodel.UIStateFormLabel

/**
 * Halaman kelola label (REQ-LBL-1 s.d. 6). Mengetuk sebuah label kembali ke Home
 * dan menampilkan hanya catatan dengan label tersebut (REQ-LBL-7).
 */
@Composable
fun LabelScreen(
    navigateBack: () -> Unit,
    onLabelDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LabelViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val listLabel by viewModel.listLabel.collectAsStateWithLifecycle()
    val kataKunci by viewModel.kataKunci.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val labelDihapus by viewModel.labelDihapus.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat ulang setiap kali halaman tampil.
    LaunchedEffect(Unit) { viewModel.loadLabel() }
    LaunchedEffect(pesan) {
        pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MemoTopAppBar(
                title = stringResource(DestinasiLabel.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::bukaFormTambah) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Label")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // REQ-LBL-6: pencarian label berdasarkan nama
            OutlinedTextField(
                value = kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = { Text("Cari label...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (kataKunci.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateKataKunci("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            when (val s = listLabel) {
                is StatusUiLabel.Loading -> LoadingScreen()
                is StatusUiLabel.Error -> ErrorScreen(s.pesan, viewModel::loadLabel)
                is StatusUiLabel.Success ->
                    if (s.label.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (kataKunci.isBlank()) "Belum ada label.\nTekan + untuk membuat label pertama."
                                else "Tidak ada label yang cocok dengan \"$kataKunci\".",
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(s.label, key = { it.id }) { label ->
                                ItemLabel(
                                    label = label,
                                    onClick = { onLabelDipilih(label.id) },
                                    onUbah = { viewModel.bukaFormUbah(label) },
                                    onHapus = { viewModel.mintaHapus(label) }
                                )
                            }
                        }
                    }
            }
        }
    }

    form?.let { state ->
        DialogFormLabel(
            state = state,
            onFormChange = viewModel::updateForm,
            onSimpan = viewModel::simpanLabel,
            onBatal = viewModel::tutupForm
        )
    }

    labelDihapus?.let { label ->
        // REQ-LBL-5: konfirmasi sebelum menghapus
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text("Hapus label \"${label.nama}\"?") },
            text = {
                Text(
                    "Label akan dilepas dari ${label.jumlahCatatan ?: 0} catatan. " +
                        "Catatannya sendiri tidak ikut terhapus."
                )
            },
            dismissButton = { TextButton(onClick = viewModel::batalHapus) { Text("Batal") } },
            confirmButton = { OutlinedButton(onClick = viewModel::hapusLabel) { Text("Hapus") } }
        )
    }
}

/** REQ-LBL-3: nama, warna, dan jumlah catatan pada tiap label. */
@Composable
fun ItemLabel(
    label: DataLabel,
    onClick: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(parseWarna(label.warna, Color.Gray))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${label.jumlahCatatan ?: 0} catatan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onUbah) {
                Icon(Icons.Default.Edit, contentDescription = "Ubah label ${label.nama}")
            }
            IconButton(onClick = onHapus) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus label ${label.nama}")
            }
        }
    }
}

/** Dialog tambah/ubah label (REQ-LBL-1, REQ-LBL-2, REQ-LBL-4). */
@Composable
private fun DialogFormLabel(
    state: UIStateFormLabel,
    onFormChange: (com.example.memo.modeldata.DetailFormLabel) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    val form = state.detailForm
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(if (form.id == null) "Label Baru" else "Ubah Label") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.nama,
                    onValueChange = { onFormChange(form.copy(nama = it)) },
                    label = { Text("Nama label") },
                    isError = state.errorField["nama"] != null,
                    supportingText = { Text(state.errorField["nama"] ?: "${form.nama.length}/30") },
                    singleLine = true,
                    enabled = !state.sedangProses,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Warna", style = MaterialTheme.typography.labelLarge)
                PilihanWarna(
                    pilihan = WarnaLabel.PILIHAN,
                    terpilih = form.warna,
                    enabled = !state.sedangProses,
                    onPilih = { onFormChange(form.copy(warna = it)) }
                )
                (state.errorField["warna"] ?: state.pesanError)?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !state.sedangProses) { Text("Batal") }
        },
        confirmButton = {
            TextButton(onClick = onSimpan, enabled = !state.sedangProses) {
                if (state.sedangProses) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
        }
    )
}
