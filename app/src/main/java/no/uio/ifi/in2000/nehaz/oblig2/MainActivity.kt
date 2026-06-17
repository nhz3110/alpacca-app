package no.uio.ifi.in2000.nehaz.oblig2

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import no.uio.ifi.in2000.nehaz.oblig2.data.alpacas.AlpacaPartiesApi
import no.uio.ifi.in2000.nehaz.oblig2.data.alpacas.NetworkAlpacaPartiesRepository
import no.uio.ifi.in2000.nehaz.oblig2.data.votes.AggregatedVotesDataSource
import no.uio.ifi.in2000.nehaz.oblig2.data.votes.AlpacaApiService
import no.uio.ifi.in2000.nehaz.oblig2.data.votes.IndividualVotesDataSource
import no.uio.ifi.in2000.nehaz.oblig2.data.votes.VotesRepository
import no.uio.ifi.in2000.nehaz.oblig2.ui.home.HomeScreen
import no.uio.ifi.in2000.nehaz.oblig2.ui.home.HomeScreenViewModel
import no.uio.ifi.in2000.nehaz.oblig2.ui.party.PartyScreen
import no.uio.ifi.in2000.nehaz.oblig2.ui.party.PartyViewModel
import no.uio.ifi.in2000.nehaz.oblig2.ui.party.PartyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlpacaApp()
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Composable
fun AlpacaApp() {
    val navController = rememberNavController()
    val apiService = AlpacaApiService.create()

    val votesRepository = VotesRepository(
        IndividualVotesDataSource(apiService),
        AggregatedVotesDataSource(apiService)
    )

    val alpacaPartiesRepository = NetworkAlpacaPartiesRepository(AlpacaPartiesApi.retrofitService, votesRepository)
    val homeScreenViewModel = HomeScreenViewModel(votesRepository, alpacaPartiesRepository)
    val partyViewModelFactory = PartyViewModelFactory(
        NetworkAlpacaPartiesRepository(AlpacaPartiesApi.retrofitService, votesRepository)
    )

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(viewModel = homeScreenViewModel, navController = navController)
        }
        composable("party/{partyId}") { backStackEntry ->
            val partyId = backStackEntry.arguments?.getString("partyId") ?: return@composable
            val partyViewModel: PartyViewModel = viewModel(factory = partyViewModelFactory)
            PartyScreen(partyId = partyId, viewModel = partyViewModel, navController = navController)
        }
    }
}