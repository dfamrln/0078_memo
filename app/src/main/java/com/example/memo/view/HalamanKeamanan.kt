package com.example.memo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memo.route.DestinasiKeamanan
import com.example.memo.viewmodel.KeamananViewModel
import com.example.memo.viewmodel.ModeKeamanan
import com.example.memo.viewmodel.PenyediaViewModel

/** Pengaturan Keamanan: buat PIN, ubah PIN, dan reset PIN (REQ-LOCK-1, REQ-LOCK-2, REQ-LOCK-10). */
@Composable
fun KeamananScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KeamananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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
                title = stringResource(DestinasiKeamanan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        val modif = Modifier.padding(innerPadding)
        when (uiState.mode) {
            ModeKeamanan.Memuat -> LoadingScreen(modif)
            ModeKeamanan.Gagal -> ErrorScreen(uiState.pesanError.orEmpty(), viewModel::muatStatus, modif)
            else -> Column(
                modifier = modif
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val proses = uiState.sedangProses
                when (uiState.mode) {
                    ModeKeamanan.ResetPin -> {
                        Judul("Reset PIN")
                        Keterangan(
                            "Masukkan password akun Memo. Setelah itu PIN lama dihapus dan kamu dapat " +
                                "membuat PIN baru. Catatan yang terkunci tetap terkunci dan dibuka dengan PIN baru."
                        )
                        FieldRahasia(
                            uiState.password, viewModel::updatePassword, "Password akun",
                            uiState.errorField["password"], KeyboardType.Password, proses
                        )
                        PesanError(uiState.pesanError)
                        TombolProses("Reset PIN", proses, viewModel::resetPin)
                        TextButton(onClick = viewModel::batalReset, enabled = !proses) { Text("Batal") }
                    }
                    else -> {
                        val ubah = uiState.mode == ModeKeamanan.UbahPin
                        Judul(if (ubah) "Ubah PIN" else "Buat PIN")
                        Keterangan(
                            if (ubah) "PIN dipakai untuk membuka catatan terkunci. Masukkan PIN lama untuk menggantinya."
                            else "Buat PIN 4 sampai 6 digit angka untuk mengunci catatan pribadi."
                        )
                        if (ubah) {
                            FieldRahasia(
                                uiState.pinLama, viewModel::updatePinLama, "PIN lama",
                                uiState.errorField["pin_lama"], KeyboardType.NumberPassword, proses
                            )
                        }
                        FieldRahasia(
                            uiState.pinBaru, viewModel::updatePinBaru, if (ubah) "PIN baru" else "PIN",
                            uiState.errorField["pin"], KeyboardType.NumberPassword, proses
                        )
                        FieldRahasia(
                            uiState.konfirmasi, viewModel::updateKonfirmasi, "Ulangi PIN",
                            uiState.errorField["konfirmasi"], KeyboardType.NumberPassword, proses
                        )
                        PesanError(uiState.pesanError)
                        TombolProses(if (ubah) "Simpan PIN baru" else "Buat PIN", proses, viewModel::simpanPin)
                        if (ubah) {
                            TextButton(onClick = viewModel::bukaReset, enabled = !proses) {
                                Text("Lupa PIN? Reset dengan password akun")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Judul(teks: String) {
    Text(teks, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun Keterangan(teks: String) {
    Text(teks, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun PesanError(pesan: String?) {
    pesan?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
}

@Composable
private fun FieldRahasia(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardType: KeyboardType,
    sedangProses: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        enabled = !sedangProses,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun TombolProses(teks: String, sedangProses: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !sedangProses,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        if (sedangProses) CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
        else Text(teks)
    }
}
