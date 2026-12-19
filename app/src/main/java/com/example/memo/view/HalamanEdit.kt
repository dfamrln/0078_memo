package com.example.memo.view

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memo.route.DestinasiEdit
import com.example.memo.viewmodel.EditViewModel
import com.example.memo.viewmodel.PenyediaViewModel

/** Halaman ubah catatan (REQ-CAT-5), memakai form yang sama dengan halaman tambah. */
@Composable
fun EditCatatanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val daftarLabel by viewModel.daftarLabel.collectAsStateWithLifecycle()
    val jumlahItemChecklist by viewModel.jumlahItemChecklist.collectAsStateWithLifecycle()

    val catatanTerkunci by viewModel.catatanTerkunci.collectAsStateWithLifecycle()
    val harusDitutup by viewModel.harusDitutup.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.berhasil, harusDitutup) {
        // harusDitutup: catatan terkunci kembali saat aplikasi ke background (REQ-LOCK-8)
        if (uiState.berhasil || harusDitutup) navigateBack()
    }

    // REQ-LOCK-9: form berisi isi catatan terkunci dilindungi FLAG_SECURE
    LayarAman(aktif = catatanTerkunci)

    Scaffold(
        modifier = modifier,
        topBar = {
            MemoTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryCatatanBody(
            uiState = uiState,
            daftarLabel = daftarLabel,
            onFormChange = viewModel::updateForm,
            onSimpan = viewModel::updateCatatan,
            catatanBaru = false,
            jumlahItemChecklist = jumlahItemChecklist,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
