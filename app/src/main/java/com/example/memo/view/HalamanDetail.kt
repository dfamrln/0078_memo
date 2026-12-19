package com.example.memo.view

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memo.modeldata.AksiCatatan
import com.example.memo.modeldata.DetailCatatan
import com.example.memo.modeldata.TipeCatatan
import com.example.memo.route.DestinasiDetail
import com.example.memo.viewmodel.DetailViewModel
import com.example.memo.viewmodel.PenyediaViewModel
import com.example.memo.viewmodel.StatusUiDetail
import com.example.memo.viewmodel.TujuanPin

/** Halaman detail catatan (REQ-CAT-4) dengan aksi sematkan, arsip, sampah, dan hapus permanen. */
@Composable
fun DetailCatatanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUi by viewModel.statusUi.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val selesai by viewModel.selesai.collectAsStateWithLifecycle()
    val sedangProses by viewModel.sedangProses.collectAsStateWithLifecycle()
    val checklist by viewModel.checklist.collectAsStateWithLifecycle()
    val dialogPin by viewModel.dialogPin.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    var menuTerbuka by remember { mutableStateOf(false) }

    // Muat ulang setiap kali halaman tampil, misalnya setelah kembali dari halaman Edit.
    LaunchedEffect(Unit) { viewModel.loadCatatan() }
    LaunchedEffect(selesai) { if (selesai) navigateBack() }
    LaunchedEffect(pesan) {
        pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    val catatan = (statusUi as? StatusUiDetail.Success)?.catatan
    // Ubah hanya untuk catatan yang tidak di Sampah dan tidak terkunci
    val bisaDiubah = catatan != null && !catatan.diSampah && !catatan.terkunci

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MemoTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    if (catatan != null) {
                        IconButton(onClick = { menuTerbuka = true }, enabled = !sedangProses) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Aksi lain")
                        }
                        MenuAksi(
                            catatan = catatan,
                            terbuka = menuTerbuka,
                            onTutup = { menuTerbuka = false },
                            onAksi = { aksi ->
                                menuTerbuka = false
                                viewModel.ubahStatus(aksi)
                            },
                            onHapusPermanen = {
                                menuTerbuka = false
                                konfirmasiHapus = true
                            },
                            onBukaKunciPermanen = {
                                menuTerbuka = false
                                viewModel.mintaBukaKunciPermanen()
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (bisaDiubah) {
                FloatingActionButton(onClick = { navigateToEditItem(viewModel.idCatatan) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah Catatan")
                }
            }
        }
    ) { innerPadding ->
        val modif = Modifier.padding(innerPadding)
        when (val s = statusUi) {
            is StatusUiDetail.Loading -> LoadingScreen(modif)
            is StatusUiDetail.Error -> ErrorScreen(s.pesan, viewModel::loadCatatan, modif)
            is StatusUiDetail.Success -> BodyDetailCatatan(
                catatan = s.catatan,
                onPulihkan = { viewModel.ubahStatus(AksiCatatan.PULIHKAN) },
                onHapusPermanen = { konfirmasiHapus = true },
                sedangProses = sedangProses,
                modifier = modif,
                onBukaDenganPin = viewModel::mintaBukaDenganPin,
                bagianChecklist = {
                    BagianChecklist(
                        state = checklist,
                        onKataKunciChange = viewModel::updateKataKunciItem,
                        onTeksBaruChange = viewModel::updateTeksBaru,
                        onTambah = viewModel::tambahItem,
                        onCentang = viewModel::centangItem,
                        onUbahTeks = viewModel::ubahTeksItem,
                        onHapus = viewModel::hapusItem,
                        onPindah = viewModel::pindahItem
                    )
                }
            )
        }
    }

    // REQ-LOCK-9: isi catatan terkunci yang sudah dibuka dilindungi FLAG_SECURE
    LayarAman(aktif = catatan != null && catatan.isLocked && !catatan.terkunci)

    dialogPin?.let { d ->
        DialogPin(
            judul = if (d.tujuan == TujuanPin.Buka) "Catatan terkunci" else "Buka kunci permanen",
            keterangan = if (d.tujuan == TujuanPin.Buka) "Masukkan PIN untuk membuka catatan ini."
            else "Masukkan PIN. Setelah itu catatan tidak lagi terkunci.",
            pin = d.pin,
            error = d.error,
            sedangProses = d.sedangProses,
            onPinChange = viewModel::updatePin,
            onKirim = viewModel::kirimPin,
            onBatal = viewModel::tutupDialogPin
        )
    }

    if (konfirmasiHapus) {
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                konfirmasiHapus = false
                viewModel.hapusPermanen()
            },
            onDeleteCancel = { konfirmasiHapus = false }
        )
    }
}

/** Aksi sesuai status catatan (REQ-CAT-6, REQ-CAT-7). */
@Composable
private fun MenuAksi(
    catatan: DetailCatatan,
    terbuka: Boolean,
    onTutup: () -> Unit,
    onAksi: (String) -> Unit,
    onHapusPermanen: () -> Unit,
    onBukaKunciPermanen: () -> Unit
) {
    DropdownMenu(expanded = terbuka, onDismissRequest = onTutup) {
        if (catatan.diSampah) {
            DropdownMenuItem(text = { Text("Pulihkan") }, onClick = { onAksi(AksiCatatan.PULIHKAN) })
            DropdownMenuItem(text = { Text("Hapus permanen") }, onClick = onHapusPermanen)
        } else {
            if (!catatan.isArchived) {
                DropdownMenuItem(
                    text = { Text(if (catatan.isPinned) "Lepas sematan" else "Sematkan") },
                    onClick = { onAksi(if (catatan.isPinned) AksiCatatan.LEPAS_SEMATAN else AksiCatatan.SEMATKAN) }
                )
            }
            DropdownMenuItem(
                text = { Text(if (catatan.isArchived) "Keluarkan dari arsip" else "Arsipkan") },
                onClick = { onAksi(if (catatan.isArchived) AksiCatatan.KELUARKAN_ARSIP else AksiCatatan.ARSIPKAN) }
            )
            // REQ-LOCK-3: mengunci butuh PIN; membuka kunci permanen butuh verifikasi PIN
            if (catatan.isLocked) {
                DropdownMenuItem(text = { Text("Buka kunci permanen") }, onClick = onBukaKunciPermanen)
            } else {
                DropdownMenuItem(text = { Text("Kunci catatan") }, onClick = { onAksi(AksiCatatan.KUNCI) })
            }
            DropdownMenuItem(text = { Text("Pindahkan ke Sampah") }, onClick = { onAksi(AksiCatatan.SAMPAH) })
        }
    }
}

/** REQ-CAT-4: isi lengkap, item checklist, label, pengingat, dan lampiran. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyDetailCatatan(
    catatan: DetailCatatan,
    onPulihkan: () -> Unit,
    onHapusPermanen: () -> Unit,
    sedangProses: Boolean,
    modifier: Modifier = Modifier,
    /** Bagian kelola item checklist untuk catatan checklist yang aktif (REQ-CHK). */
    bagianChecklist: @Composable () -> Unit = {},
    /** Tombol "Buka dengan PIN" pada catatan terkunci (REQ-LOCK-5). */
    onBukaDenganPin: () -> Unit = {}
) {
    val warnaTeks = Color(0xFF1C1B1F)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (catatan.diSampah) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Catatan ini ada di Sampah.", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onPulihkan, enabled = !sedangProses) { Text("Pulihkan") }
                        TextButton(onClick = onHapusPermanen, enabled = !sedangProses) { Text("Hapus permanen") }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = parseWarna(catatan.warna, MaterialTheme.colorScheme.surfaceVariant),
                contentColor = warnaTeks
            ),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = catatan.judul,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (catatan.isPinned) Icon(Icons.Default.Star, contentDescription = "Disematkan")
                    if (catatan.isLocked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.Lock, contentDescription = "Terkunci")
                    }
                }
                if (catatan.isArchived) {
                    Text("Diarsipkan", style = MaterialTheme.typography.labelMedium)
                }

                if (catatan.terkunci) {
                    // REQ-LOCK-4: isi tidak dikirim server sebelum PIN diverifikasi
                    Text(
                        "Catatan terkunci. Masukkan PIN untuk membuka.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!catatan.diSampah) {
                        Button(onClick = onBukaDenganPin) { Text("Buka dengan PIN") }
                    }
                } else {
                    if (!catatan.isi.isNullOrBlank()) {
                        Text(catatan.isi, style = MaterialTheme.typography.bodyLarge)
                    }
                    // Di Sampah, item hanya ditampilkan (tidak bisa diubah)
                    if (catatan.tipe == TipeCatatan.CHECKLIST && catatan.diSampah) {
                        val items = catatan.checklist.orEmpty()
                        val selesai = items.count { it.isChecked }
                        Text(
                            "$selesai dari ${items.size} selesai",
                            style = MaterialTheme.typography.labelMedium
                        )
                        items.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = if (item.isChecked) "Selesai" else "Belum selesai",
                                    tint = if (item.isChecked) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    item.teks,
                                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else null
                                )
                            }
                        }
                    }
                }
            }
        }

        if (catatan.tipe == TipeCatatan.CHECKLIST && !catatan.diSampah && !catatan.terkunci) {
            bagianChecklist()
        }

        val daftarLabel = catatan.label.orEmpty()
        if (daftarLabel.isNotEmpty()) {
            Text("Label", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                daftarLabel.forEach { label ->
                    AssistChip(
                        onClick = {},
                        label = { Text(label.nama) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = parseWarna(label.warna, Color.LightGray).copy(alpha = 0.35f)
                        )
                    )
                }
            }
        }

        if (!catatan.terkunci) {
            val pengingat = catatan.pengingat.orEmpty()
            if (pengingat.isNotEmpty()) {
                Text("Pengingat", style = MaterialTheme.typography.labelLarge)
                pengingat.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            formatWaktu(p.waktuPengingat) + (p.keterangan?.let { " · $it" } ?: "") +
                                if (p.isActive) "" else " (nonaktif)"
                        )
                    }
                }
            }
            catatan.lampiran?.let {
                Text("Lampiran", style = MaterialTheme.typography.labelLarge)
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }

        HorizontalDivider()
        Text(
            "Dibuat ${formatWaktu(catatan.createdAt)} · Diubah ${formatWaktu(catatan.updatedAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(72.dp))
    }
}

/** REQ-CAT-7: konfirmasi sebelum hapus permanen. */
@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDeleteCancel,
        title = { Text("Hapus permanen?") },
        text = { Text("Catatan beserta item checklist dan pengingatnya akan dihapus dan tidak bisa dikembalikan.") },
        dismissButton = { TextButton(onClick = onDeleteCancel) { Text("Batal") } },
        confirmButton = { OutlinedButton(onClick = onDeleteConfirm) { Text("Hapus") } }
    )
}
