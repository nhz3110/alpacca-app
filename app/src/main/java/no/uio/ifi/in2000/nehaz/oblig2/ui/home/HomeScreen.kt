package no.uio.ifi.in2000.nehaz.oblig2.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import no.uio.ifi.in2000.nehaz.oblig2.model.alpacas.PartyInfo
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.District
import androidx.compose.material3.Button
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val alpacaUiState = viewModel.alpacaUiState
    val voteUiState = viewModel.voteUiState.collectAsState()
    val selectedDistrict by viewModel.selectedDistrict.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        DistrictDropdown(selectableDistrict = selectedDistrict) { newDistrict ->
            viewModel.updateSelectedDistrict(newDistrict)
        }

        Spacer(modifier = Modifier.height(16.dp))

        VoteList(votes = voteUiState.value)

        Spacer(modifier = Modifier.height(16.dp))

        when (alpacaUiState) {
            is AlpacaUiState.Loading -> Text(
                text = "Loading...",
                modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
            )
            is AlpacaUiState.Success -> GridScreen(
                parties = alpacaUiState.parties,
                navController = navController,
                modifier = modifier
            )
            is AlpacaUiState.Error -> Text(
                text = "Noe gikk galt.",
                modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
            )
        }
    }
}

@Composable
fun AlpacaPhotoCard(party: PartyInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {

    Card(
        modifier = modifier
            .padding(4.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)

    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = party.name,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Leder: ${party.leader}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(Color(android.graphics.Color.parseColor(party.color)))
            )

            AsyncImage(
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(party.img)
                    .build(),
                contentDescription = "${party.leader} sitt bilde",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GridScreen(
    parties: List<PartyInfo>,
    navController: NavController,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Partier",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            contentPadding = contentPadding
        ) {
            items(items = parties, key = {party -> party.id}) {
                    party -> AlpacaPhotoCard(
                party = party,
                onClick = {navController.navigate("party/${party.id}") },
                modifier = modifier
            )
            }
        }
    }
}

@Composable
fun DistrictDropdown(selectableDistrict: District, onDistrictSelected: (District) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(onClick = { expanded = true }) {
            Text("Valgt distrikt: ${selectableDistrict.name}")
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            District.entries.map { district ->
                DropdownMenuItem(
                    text = { Text(district.name) },
                    onClick = {
                        onDistrictSelected(district)
                        expanded = false
                    }
                )
            }
        }
    }
}

