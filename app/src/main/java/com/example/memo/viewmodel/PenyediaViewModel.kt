package com.example.memo.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.memo.repositori.AplikasiMemo

fun CreationExtras.aplikasiMemo(): AplikasiMemo = (
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiMemo
)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            SesiViewModel(aplikasiMemo().container.repositoryAuth, aplikasiMemo().container.repositoryPin)
        }
        initializer { KeamananViewModel(aplikasiMemo().container.repositoryPin) }
        initializer { LoginViewModel(aplikasiMemo().container.repositoryAuth) }
        initializer { RegisterViewModel(aplikasiMemo().container.repositoryAuth) }
        initializer {
            HomeViewModel(
                aplikasiMemo().container.repositoryCatatan,
                aplikasiMemo().container.repositoryLabel
            )
        }
        initializer { LabelViewModel(aplikasiMemo().container.repositoryLabel) }
        initializer {
            EntryViewModel(
                aplikasiMemo().container.repositoryCatatan,
                aplikasiMemo().container.repositoryLabel
            )
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiMemo().container.repositoryCatatan,
                aplikasiMemo().container.repositoryPin
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiMemo().container.repositoryCatatan,
                aplikasiMemo().container.repositoryLabel,
                aplikasiMemo().container.repositoryPin
            )
        }
    }
}
