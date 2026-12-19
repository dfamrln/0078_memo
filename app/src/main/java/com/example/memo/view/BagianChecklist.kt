package com.example.memo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.memo.modeldata.DataItemChecklist
import com.example.memo.viewmodel.UIStateChecklist

/**
 * Kelola item checklist di halaman detail (REQ-CHK-1 s.d. 6): cari, centang, ubah teks,
 * ubah urutan, hapus, dan tambah item baru di bagian bawah.
 */
@Composable
fun BagianChecklist(
    state: UIStateChecklist,
    onKataKunciChange: (String) -> Unit,
    onTeksBaruChange: (String) -> Unit,
    onTambah: () -> Unit,
    onCentang: (DataItemChecklist) -> Unit,
    onUbahTeks: (DataItemChecklist, String) -> String?,
    onHapus: (DataItemChecklist) -> Unit,
    onPindah: (DataItemChecklist, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var itemDiubah by remember { mutableStateOf<DataItemChecklist?>(null) }
    var itemDihapus by remember { mutableStateOf<DataItemChecklist?>(null) }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // REQ-CHK-3: ringkasan jumlah item selesai
            Text(
                "Checklist · ${state.jumlahSelesai} dari ${state.items.size} selesai" +
                    if (state.kataKunci.isNotBlank()) " (hasil pencarian)" else "",
                style = MaterialTheme.typography.titleSmall
            )

            // REQ-CHK-6: cari item berdasarkan teks
            OutlinedTextField(
                value = state.kataKunci,
                onValueChange = onKataKunciChange,
                placeholder = { Text("Cari item...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari item") },
                trailingIcon = {
                    if (state.kataKunci.isNotEmpty()) {
                        IconButton(onClick = { onKataKunciChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian item")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.items.isEmpty()) {
                Text(
                    if (state.kataKunci.isBlank()) "Belum ada item." else "Tidak ada item yang cocok.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            state.items.forEachIndexed { i, item ->
                BarisItem(
                    item = item,
                    bisaNaik = state.bisaDiurutkan && i > 0,
                    bisaTurun = state.bisaDiurutkan && i < state.items.lastIndex,
                    onCentang = { onCentang(item) },
                    onNaik = { onPindah(item, -1) },
                    onTurun = { onPindah(item, 1) },
                    onUbah = { itemDiubah = item },
                    onHapus = { itemDihapus = item }
                )
            }

            // REQ-CHK-1, REQ-CHK-2: tambah item baru
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.teksBaru,
                    onValueChange = onTeksBaruChange,
                    placeholder = { Text("Tambah item") },
                    isError = state.errorTeksBaru != null,
                    supportingText = { state.errorTeksBaru?.let { Text(it) } },
                    singleLine = true,
                    enabled = !state.sedangProses,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onTambah, enabled = !state.sedangProses) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah item")
                }
            }
        }
    }

    itemDiubah?.let { item ->
        DialogUbahItem(
            item = item,
            onSimpan = { teks ->
                val error = onUbahTeks(item, teks)
                if (error == null) itemDiubah = null
                error
            },
            onBatal = { itemDiubah = null }
        )
    }

    itemDihapus?.let { item ->
        AlertDialog(
            onDismissRequest = { itemDihapus = null },
            title = { Text("Hapus item?") },
            text = { Text("\"${item.teks}\" akan dihapus dari checklist.") },
            dismissButton = { TextButton(onClick = { itemDihapus = null }) { Text("Batal") } },
            confirmButton = {
                OutlinedButton(onClick = {
                    onHapus(item)
                    itemDihapus = null
                }) { Text("Hapus") }
            }
        )
    }
}

@Composable
private fun BarisItem(
    item: DataItemChecklist,
    bisaNaik: Boolean,
    bisaTurun: Boolean,
    onCentang: () -> Unit,
    onNaik: () -> Unit,
    onTurun: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = item.isChecked, onCheckedChange = { onCentang() })
        // Item yang dicentang tampil tercoret
        Text(
            text = item.teks,
            textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
            color = if (item.isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onNaik, enabled = bisaNaik, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Pindah ke atas")
        }
        IconButton(onClick = onTurun, enabled = bisaTurun, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Pindah ke bawah")
        }
        IconButton(onClick = onUbah, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Edit, contentDescription = "Ubah item")
        }
        IconButton(onClick = onHapus, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Delete, contentDescription = "Hapus item")
        }
    }
}

@Composable
private fun DialogUbahItem(
    item: DataItemChecklist,
    onSimpan: (String) -> String?,
    onBatal: () -> Unit
) {
    var teks by remember(item.id) { mutableStateOf(item.teks) }
    var error by remember(item.id) { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text("Ubah item") },
        text = {
            OutlinedTextField(
                value = teks,
                onValueChange = {
                    teks = it
                    error = null
                },
                isError = error != null,
                supportingText = { Text(error ?: "${teks.length}/200") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = { TextButton(onClick = onBatal) { Text("Batal") } },
        confirmButton = { TextButton(onClick = { error = onSimpan(teks) }) { Text("Simpan") } }
    )
}
