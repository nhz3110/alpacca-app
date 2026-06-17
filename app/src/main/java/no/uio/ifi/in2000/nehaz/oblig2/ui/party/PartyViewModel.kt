package no.uio.ifi.in2000.nehaz.oblig2.ui.party

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.nehaz.oblig2.data.alpacas.AlpacaPartiesRepository
import no.uio.ifi.in2000.nehaz.oblig2.model.alpacas.PartyInfo
import java.io.IOException

sealed interface PartyUiState {
    data class Success(val party: PartyInfo) : PartyUiState
    data object Error : PartyUiState
    data object Loading : PartyUiState
}

class PartyViewModel(private val repository: AlpacaPartiesRepository) : ViewModel() {
    private val uiStateParty = MutableStateFlow<PartyUiState>(PartyUiState.Loading)
    val partyUiState: StateFlow<PartyUiState> = uiStateParty

    fun getPartyInfo(partyId: String) {
        viewModelScope.launch {
            uiStateParty.value = PartyUiState.Loading
            try {
                val partyInfo = repository.getPartyById(partyId)
                if (partyInfo != null) {
                    uiStateParty.value = PartyUiState.Success(partyInfo)
                } else {
                    uiStateParty.value = PartyUiState.Error
                }
            } catch(e: IOException) {
                uiStateParty.value = PartyUiState.Error
            }
        }
    }
}

class PartyViewModelFactory(private val repository: AlpacaPartiesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PartyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PartyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}