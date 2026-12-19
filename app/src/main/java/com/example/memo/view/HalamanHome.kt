package com.example.memo.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.StatusCatatan
import com.example.memo.route.DestinasiHome
import com.example.memo.viewmodel.HomeViewModel
import com.example.memo.viewmodel.PenyediaViewModel
import com.example.memo.viewmodel.StatusUiCatatan

/** Halaman utama: daftar catatan aktif dan pencarian (REQ-CAT-3, REQ-CAT-8, REQ-CAT-9). */
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateToLabel: () -> Unit,
    navigateToKeamanan: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    /** Id label yang diketuk di halaman Label; dipakai sekali sebagai filter (REQ-LBL-7). */
    labelDariHalamanLabel: Int? = null,
    onLabelDariHalamanLabelDipakai: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val listCatatan by viewModel.listCatatan.collectAsStateWithLifecycle()
    val kataKunci by viewModel.kataKunci.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val filterLabel by viewModel.filterLabel.collectAsStateWithLifecycle()
    val daftarLabel by viewModel.daftarLabel.collectAsStateWithLifecycle()
    var menuTerbuka by remember { mutableStateOf(false) }

    // Muat ulang setiap kali halaman tampil, agar sinkron setelah tambah/edit/hapus.
    // Jika kembali dari halaman Label dengan label terpilih, langsung pakai sebagai filter.
    LaunchedEffect(labelDariHalamanLabel) {
        if (labelDariHalamanLabel != null) {
            viewModel.tampilkanLabel(labelDariHalamanLabel)
            onLabelDariHalamanLabelDipakai()
        } else {
            viewModel.loadCatatan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MemoTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { menuTerbuka = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(expanded = menuTerbuka, onDismissRequest = { menuTerbuka = false }) {
                        DropdownMenuItem(text = { Text("Label") }, onClick = {
                            menuTerbuka = false
                            navigateToLabel()
                        })
                        DropdownMenuItem(text = { Text("Pengaturan Keamanan") }, onClick = {
                            menuTerbuka = false
                            navigateToKeamanan()
                        })
                        DropdownMenuItem(text = { Text("Keluar") }, onClick = {
                            menuTerbuka = false
                            onLogout()
                        })
                    }
                }
            )
        },
        floatingActionButton = {
            if (status == StatusCatatan.AKTIF) {
                FloatingActionButton(onClick = navigateToItemEntry) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Catatan")
                }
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
                value = kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = { Text("Cari catatan...") },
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
                    .padding(bottom = 8.dp)
            )

            FilterCatatan(
                status = status,
                filterLabel = filterLabel,
                daftarLabel = daftarLabel,
                onStatusChange = viewModel::updateStatus,
                onLabelChange = viewModel::updateFilterLabel
            )

            HomeBody(
                statusUi = listCatatan,
                kataKunci = kataKunci,
                status = status,
                retryAction = viewModel::loadCatatan,
                onItemClick = navigateToItemDetail
            )
        }
    }
}

/** Pilihan Aktif / Arsip / Sampah (REQ-CAT-6, REQ-CAT-7) dan filter label (REQ-CAT-8). */
@Composable
fun FilterCatatan(
    status: String,
    filterLabel: Int?,
    daftarLabel: List<DataLabel>,
    onStatusChange: (String) -> Unit,
    onLabelChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(bottom = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                StatusCatatan.AKTIF to "Catatan",
                StatusCatatan.ARSIP to "Arsip",
                StatusCatatan.SAMPAH to "Sampah"
            ).forEach { (nilai, teks) ->
                FilterChip(
                    selected = status == nilai,
                    onClick = { onStatusChange(nilai) },
                    label = { Text(teks) }
                )
            }
        }
        if (daftarLabel.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = filterLabel == null,
                    onClick = { onLabelChange(null) },
                    label = { Text("Semua label") }
                )
                daftarLabel.forEach { label ->
                    FilterChip(
                        selected = filterLabel == label.id,
                        onClick = { onLabelChange(if (filterLabel == label.id) null else label.id) },
                        label = { Text(label.nama) }
                    )
                }
            }
        }
    }
}

@Composable
fun HomeBody(
    statusUi: StatusUiCatatan,
    kataKunci: String,
    status: String,
    retryAction: () -> Unit,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUi) {
        is StatusUiCatatan.Loading -> LoadingScreen(modifier)
        is StatusUiCatatan.Error -> ErrorScreen(statusUi.pesan, retryAction, modifier)
        is StatusUiCatatan.Success ->
            if (statusUi.catatan.isEmpty()) {
                // REQ-CAT-9: keadaan kosong
                PesanTengah(
                    teks = when {
                        kataKunci.isNotBlank() -> "Tidak ada catatan yang cocok dengan \"$kataKunci\"."
                        status == StatusCatatan.ARSIP -> "Arsip kosong."
                        status == StatusCatatan.SAMPAH -> "Sampah kosong."
                        else -> "Belum ada catatan.\nTekan + untuk membuat catatan pertama."
                    },
                    modifier = modifier
                )
            } else {
                DaftarCatatan(statusUi.catatan, onItemClick, modifier)
            }
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
    }
}

/** REQ-CAT-9: pesan kesalahan dan tombol coba lagi tanpa crash. */
@Composable
fun ErrorScreen(pesan: String, retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = pesan, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = retryAction) { Text("Coba lagi") }
    }
}

@Composable
private fun PesanTengah(teks: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = teks, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DaftarCatatan(
    daftar: List<DataCatatan>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Urutan dari server: tersemat di atas, lalu yang terbaru diubah (REQ-CAT-3)
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        items(daftar, key = { it.id }) { catatan ->
            ItemCatatan(catatan, modifier = Modifier.clickable { onItemClick(catatan.id) })
        }
    }
}

/** REQ-CAT-3: judul, cuplikan, warna, label, serta ikon pin, pengingat, gembok, dan lampiran. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemCatatan(catatan: DataCatatan, modifier: Modifier = Modifier) {
    val warnaTeks = Color(0xFF1C1B1F)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = parseWarna(catatan.warna, MaterialTheme.colorScheme.surfaceVariant),
            contentColor = warnaTeks
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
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
                // REQ-CHK-3: ringkasan jumlah item selesai
                catatan.tipe == "checklist" ->
                    "Checklist · ${catatan.itemSelesai ?: 0} dari ${catatan.jumlahItem ?: 0} selesai"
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

            val daftarLabel = catatan.label.orEmpty()
            if (daftarLabel.isNotEmpty() || catatan.adaLampiran) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    daftarLabel.forEach { label ->
                        AssistChip(
                            onClick = {},
                            label = { Text(label.nama, style = MaterialTheme.typography.labelSmall) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = parseWarna(label.warna, Color.LightGray).copy(alpha = 0.35f),
                                labelColor = warnaTeks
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
