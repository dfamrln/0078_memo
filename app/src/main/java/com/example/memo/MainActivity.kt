package com.example.memo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.memo.repositori.AplikasiMemo
import com.example.memo.ui.theme.MemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MemoTheme {
                MemoApp()
            }
        }
    }

    /**
     * REQ-LOCK-8: saat aplikasi masuk ke background atau layar dimatikan, semua catatan terkunci
     * yang sedang terbuka dikunci kembali. Rotasi layar tidak dihitung.
     */
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            (application as AplikasiMemo).container.repositoryPin.kunciSemua()
        }
    }
}
