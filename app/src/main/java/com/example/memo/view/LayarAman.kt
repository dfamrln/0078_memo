package com.example.memo.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

private fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}

/**
 * REQ-LOCK-9: selama [aktif], jendela memakai FLAG_SECURE sehingga isi catatan terkunci
 * tidak dapat ditangkap layar dan tidak tampil di pratinjau aplikasi terbaru.
 */
@Composable
fun LayarAman(aktif: Boolean) {
    val activity = LocalContext.current.cariActivity()
    DisposableEffect(aktif, activity) {
        val window = activity?.window
        if (aktif) window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            if (aktif) window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
