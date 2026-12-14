package com.example.memo.screen.catatan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memo.data.remote.CatatanItemDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanListScreen(
    viewModel: CatatanViewModel,
    onTambahCatatan: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memo Saya", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Keluar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambahCatatan) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Catatan")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Cari catatan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            when {
                state.isLoading && state.items.isEmpty() -> CenterBox {
                    CircularProgressIndicator()
                }
                // REQ-CAT-9: pesan kesalahan dan tombol coba lagi tanpa crash
                state.errorMessage != null -> CenterBox {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = viewModel::refresh) { Text("Coba lagi") }
                }
                // REQ-CAT-9: keadaan kosong
                state.items.isEmpty() -> CenterBox {
                    Text(
                        text = if (state.query.isBlank()) "Belum ada catatan.\nTekan + untuk membuat catatan pertama."
                        else "Tidak ada catatan yang cocok dengan \"${state.query}\".",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(state.items, key = { it.id }) { catatan ->
                        CatatanCard(catatan)
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

private fun parseColor(hex: String?, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    fallback
}

/** REQ-CAT-3: judul, cuplikan, warna, label, serta ikon pin, gembok, pengingat, dan lampiran. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatatanCard(catatan: CatatanItemDto) {
    val textColor = Color(0xFF1C1B1F)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = parseColor(catatan.warna, MaterialTheme.colorScheme.surfaceVariant),
            contentColor = textColor
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = catatan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (catatan.isPinned) {
                    Icon(Icons.Default.Star, contentDescription = "Disematkan", modifier = Modifier.size(18.dp))
                }
                if (catatan.adaPengingat) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Default.Notifications, contentDescription = "Ada pengingat", modifier = Modifier.size(18.dp))
                }
                if (catatan.isLocked) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Default.Lock, contentDescription = "Terkunci", modifier = Modifier.size(18.dp))
                }
            }

            // REQ-LOCK-4: catatan terkunci hanya menampilkan judul dan ikon gembok
            val cuplikan = when {
                catatan.isLocked -> "Catatan terkunci. Masukkan PIN untuk membuka."
                catatan.tipe == "checklist" -> "Checklist"
                else -> catatan.cuplikan.orEmpty()
            }
            if (cuplikan.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = cuplikan,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val labels = catatan.label.orEmpty()
            if (labels.isNotEmpty() || catatan.adaLampiran) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    labels.forEach { label ->
                        AssistChip(
                            onClick = {},
                            label = { Text(label.nama, style = MaterialTheme.typography.labelSmall) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = parseColor(label.warna, Color.LightGray).copy(alpha = 0.35f),
                                labelColor = textColor
                            )
                        )
                    }
                    if (catatan.adaLampiran) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Lampiran", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    }
}
