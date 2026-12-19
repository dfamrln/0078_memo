package com.example.memo.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.DetailFormCatatan
import com.example.memo.modeldata.TipeCatatan
import com.example.memo.modeldata.WarnaCatatan
import com.example.memo.route.DestinasiEntry
import com.example.memo.viewmodel.EntryViewModel
import com.example.memo.viewmodel.PenyediaViewModel
import com.example.memo.viewmodel.UIStateCatatan

/** Halaman tambah catatan (REQ-CAT-1, REQ-CAT-2). Setelah tersimpan kembali ke daftar. */
@Composable
fun EntryCatatanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val daftarLabel by viewModel.daftarLabel.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.berhasil) {
        if (uiState.berhasil) navigateBack()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MemoTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryCatatanBody(
            uiState = uiState,
            daftarLabel = daftarLabel,
            onFormChange = viewModel::updateForm,
            onSimpan = viewModel::simpanCatatan,
            catatanBaru = true,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

/** Isi halaman form, dipakai juga oleh halaman Edit. */
@Composable
fun EntryCatatanBody(
    uiState: UIStateCatatan,
    daftarLabel: List<DataLabel>,
    onFormChange: (DetailFormCatatan) -> Unit,
    onSimpan: () -> Unit,
    catatanBaru: Boolean,
    modifier: Modifier = Modifier,
    jumlahItemChecklist: Int = 0
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FormInputCatatan(
            detailForm = uiState.detailForm,
            errorField = uiState.errorField,
            daftarLabel = daftarLabel,
            onValueChange = onFormChange,
            catatanBaru = catatanBaru,
            jumlahItemChecklist = jumlahItemChecklist,
            enabled = uiState.formSiap && !uiState.sedangProses
        )

        uiState.pesanError?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = onSimpan,
            enabled = uiState.formSiap && !uiState.sedangProses,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (uiState.sedangProses) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Simpan")
            }
        }
    }
}

/** Form judul, isi atau checklist, tipe, warna, dan label (REQ-CAT-1). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormInputCatatan(
    detailForm: DetailFormCatatan,
    errorField: Map<String, String>,
    daftarLabel: List<DataLabel>,
    onValueChange: (DetailFormCatatan) -> Unit,
    catatanBaru: Boolean,
    modifier: Modifier = Modifier,
    jumlahItemChecklist: Int = 0,
    enabled: Boolean = true
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // REQ-CAT-2: pesan kesalahan tampil di bawah isian
        OutlinedTextField(
            value = detailForm.judul,
            onValueChange = { onValueChange(detailForm.copy(judul = it)) },
            label = { Text("Judul") },
            isError = errorField["judul"] != null,
            supportingText = { Text(errorField["judul"] ?: "${detailForm.judul.length}/100") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Tipe", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = detailForm.tipe == TipeCatatan.TEKS,
                onClick = { onValueChange(detailForm.copy(tipe = TipeCatatan.TEKS)) },
                label = { Text("Teks") },
                enabled = enabled
            )
            FilterChip(
                selected = detailForm.tipe == TipeCatatan.CHECKLIST,
                onClick = { onValueChange(detailForm.copy(tipe = TipeCatatan.CHECKLIST)) },
                label = { Text("Checklist") },
                enabled = enabled
            )
        }

        OutlinedTextField(
            value = detailForm.isi,
            onValueChange = { onValueChange(detailForm.copy(isi = it)) },
            label = { Text(if (detailForm.tipe == TipeCatatan.TEKS) "Isi" else "Keterangan (opsional)") },
            isError = errorField["isi"] != null,
            supportingText = { Text(errorField["isi"] ?: "${detailForm.isi.length}/5000") },
            minLines = if (detailForm.tipe == TipeCatatan.TEKS) 5 else 2,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        if (detailForm.tipe == TipeCatatan.CHECKLIST) {
            if (catatanBaru) {
                InputItemChecklist(
                    items = detailForm.checklist,
                    error = errorField["checklist"],
                    enabled = enabled,
                    onChange = { onValueChange(detailForm.copy(checklist = it)) }
                )
            } else {
                Text(
                    text = "Catatan ini memiliki $jumlahItemChecklist item checklist. " +
                        "Item dikelola dari halaman detail catatan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Warna", style = MaterialTheme.typography.labelLarge)
        PilihanWarna(
            pilihan = WarnaCatatan.PILIHAN,
            terpilih = detailForm.warna,
            enabled = enabled,
            onPilih = { onValueChange(detailForm.copy(warna = it)) }
        )

        // Kunci catatan sejak dibuat (butuh PIN di Pengaturan Keamanan, REQ-LOCK-3)
        if (catatanBaru) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kunci catatan", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Isi hanya tampil setelah PIN dimasukkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = detailForm.isLocked,
                    onCheckedChange = { onValueChange(detailForm.copy(isLocked = it)) },
                    enabled = enabled
                )
            }
        }

        Text("Label (opsional)", style = MaterialTheme.typography.labelLarge)
        if (daftarLabel.isEmpty()) {
            Text(
                "Belum ada label.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                daftarLabel.forEach { label ->
                    val dipilih = label.id in detailForm.labelIds
                    FilterChip(
                        selected = dipilih,
                        onClick = {
                            val baru = if (dipilih) detailForm.labelIds - label.id else detailForm.labelIds + label.id
                            onValueChange(detailForm.copy(labelIds = baru))
                        },
                        label = { Text(label.nama) },
                        enabled = enabled
                    )
                }
            }
        }
    }
}

/** Input item checklist untuk catatan baru (REQ-CHK-1, REQ-CHK-2). */
@Composable
private fun InputItemChecklist(
    items: List<String>,
    error: String?,
    enabled: Boolean,
    onChange: (List<String>) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Item checklist", style = MaterialTheme.typography.labelLarge)
        items.forEachIndexed { i, teks ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = teks,
                    onValueChange = { baru -> onChange(items.toMutableList().also { it[i] = baru }) },
                    placeholder = { Text("Item ${i + 1}") },
                    singleLine = true,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onChange(items.toMutableList().also { it.removeAt(i) }) }, enabled = enabled) {
                    Icon(Icons.Default.Clear, contentDescription = "Hapus item")
                }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        TextButton(onClick = { onChange(items + "") }, enabled = enabled) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.size(4.dp))
            Text("Tambah item")
        }
    }
}

/** Pilihan warna tetap; dipakai form catatan (REQ-CAT-1) dan form label (REQ-LBL-1). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PilihanWarna(
    pilihan: List<String>,
    terpilih: String,
    enabled: Boolean,
    onPilih: (String) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        pilihan.forEach { hex ->
            val dipilih = hex.equals(terpilih, ignoreCase = true)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(parseWarna(hex, Color.White))
                    .border(
                        BorderStroke(
                            if (dipilih) 3.dp else 1.dp,
                            if (dipilih) MaterialTheme.colorScheme.primary else Color.Gray
                        ),
                        CircleShape
                    )
                    .clickable(enabled = enabled) { onPilih(hex) }
            ) {
                if (dipilih) {
                    Icon(Icons.Default.Check, contentDescription = "Dipilih", tint = Color(0xFF1C1B1F))
                }
            }
        }
    }
}

/** Ubah kode HEX menjadi Color; dipakai beberapa halaman. */
fun parseWarna(hex: String?, cadangan: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    cadangan
}

