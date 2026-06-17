package no.uio.ifi.in2000.nehaz.oblig2.ui.home

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.nehaz.oblig2.data.alpacas.AlpacaPartiesRepository
import no.uio.ifi.in2000.nehaz.oblig2.data.votes.VotesRepository
import no.uio.ifi.in2000.nehaz.oblig2.model.alpacas.PartyInfo
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.District
sealed interface AlpacaUiState {
    data class Success(val parties: List<PartyInfo>) : AlpacaUiState
    data object Error : AlpacaUiState
    data object Loading : AlpacaUiState
}

class HomeScreenViewModel(
    private val votesRepository: VotesRepository,
    private val alpacaPartiesRepository: AlpacaPartiesRepository
) : ViewModel() {

    var alpacaUiState by mutableStateOf<AlpacaUiState>(AlpacaUiState.Loading)
        private set

    private val _selectedDistrict = MutableStateFlow(District.DISTRICT_1)
    val selectedDistrict: StateFlow<District> = _selectedDistrict.asStateFlow()

    private val _voteUiState = MutableStateFlow<List<Vote>>(emptyList())
    val voteUiState: StateFlow<List<Vote>> = _voteUiState.asStateFlow()

    private var allParties: List<PartyInfo> = emptyList()
    private var isInitialized = false

    init {
        initialize()
        viewModelScope.launch {
            _selectedDistrict.collect { district ->
                fetchVotesForSelectedDistrict(district)
            }
        }
    }

    private fun initialize() {
        if (!isInitialized) {
            getAlpacaParties()
            isInitialized = true
        }
    }

    private fun getAlpacaParties() {
        viewModelScope.launch(Dispatchers.IO) {
            Log.d("VIEWMODEL_PARTYSCREEN", "API-kall for å hente partier")
            alpacaUiState = AlpacaUiState.Loading
            try {
                val parties = alpacaPartiesRepository.getAlpacaParties()
                allParties = parties
                alpacaUiState = AlpacaUiState.Success(parties)
            } catch (e: Exception) {
                alpacaUiState = AlpacaUiState.Error
            }
        }
    }

    private suspend fun fetchVotesForSelectedDistrict(district: District) {
        viewModelScope.launch(Dispatchers.IO) {
            Log.d("VIEWMODEL_PARTYSCREEN", "API-kall for å hente stemmer for distrikt $district")
            try {
                val votes = votesRepository.getVotesByDistrict(district)
                _voteUiState.value = votes.map { districtVote ->
                    val partyName = getPartyNameById(districtVote.alpacaPartyId)
                    Vote(
                        partyName = partyName,
                        votes = districtVote.numberOfVotesForParty
                    )
                }
            } catch (e: Exception) {
                _voteUiState.value = emptyList()
            }
        }
    }

    private fun getPartyNameById(partyId: String): String {
        val party = allParties.find { it.id == partyId }
        return party?.name ?: "Ukjent parti"
    }

    fun updateSelectedDistrict(district: District) {
        if (_selectedDistrict.value != district) {
            _selectedDistrict.value = district
        }
    }
}
/*
sealed interface AlpacaUiState {
    data class Success(val parties: List<PartyInfo>) : AlpacaUiState
    data object Error : AlpacaUiState
    data object Loading : AlpacaUiState
}

class HomeScreenViewModel(
    private val votesRepository: VotesRepository,
    private val alpacaPartiesRepository: AlpacaPartiesRepository
) : ViewModel() {

    var alpacaUiState by mutableStateOf<AlpacaUiState>(AlpacaUiState.Loading)
    private set

    private val _selectedDistrict = MutableStateFlow(District.DISTRICT_1)
    val selectedDistrict: StateFlow<District> = _selectedDistrict.asStateFlow()

    private val _voteUiState = MutableStateFlow<List<Vote>>(emptyList())
    val voteUiState: StateFlow<List<Vote>> = _voteUiState.asStateFlow()

    private var allParties: List<PartyInfo> = emptyList()

    init {
        getAlpacaParties()
        viewModelScope.launch {
            _selectedDistrict.collect { district ->
                fetchVotesForSelectedDistrict(district)
            }
        }
    }

    private fun getAlpacaParties() {
        viewModelScope.launch {
            alpacaUiState = AlpacaUiState.Loading
            try {
                val parties = alpacaPartiesRepository.getAlpacaParties()
                allParties = parties
                alpacaUiState = AlpacaUiState.Success(parties)
            } catch(e: Exception) {
                alpacaUiState = AlpacaUiState.Error
            }
        }
    }

    private suspend fun fetchVotesForSelectedDistrict(district: District) {
        try {
            val votes = votesRepository.getVotesByDistrict(district)

            _voteUiState.value = votes.map { districtVote ->
                val partyName = getPartyNameById(districtVote.alpacaPartyId)
                Vote(
                    partyName = partyName,
                    votes = districtVote.numberOfVotesForParty
                )
            }
        } catch (e: Exception) {
            _voteUiState.value = emptyList()
        }
    }

    private fun getPartyNameById(partyId: String): String {
        val party = allParties.find {it.id == partyId}
        return party?.name ?: "Ukjent parti"
    }

    fun updateSelectedDistrict(district: District) {
        if (_selectedDistrict.value != district) {
            _selectedDistrict.value = district
        }
    }
} */



