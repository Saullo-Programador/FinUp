package com.example.finup.presentation.banks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finup.domain.model.BankApp
import com.example.finup.domain.usecase.GetBanksUseCase
import com.example.finup.domain.usecase.UpdateSelectedBanksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class BanksViewModel @Inject constructor(
    getBanksUseCase: GetBanksUseCase,
    private val updateSelectedBanksUseCase: UpdateSelectedBanksUseCase
) : ViewModel() {

    val banks: StateFlow<List<BankApp>> = getBanksUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun toggleBank(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            updateSelectedBanksUseCase(packageName, enabled)
        }
    }
}
