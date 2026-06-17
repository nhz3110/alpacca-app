package no.uio.ifi.in2000.nehaz.oblig2.ui.party

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyScreen(partyId: String, viewModel: PartyViewModel, navController: NavController) {
    val partyUiState by viewModel.partyUiState.collectAsState()

    LaunchedEffect(partyId) {
        viewModel.getPartyInfo(partyId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("Partiinfo")},
                navigationIcon = {
                    IconButton(onClick = {navController.navigateUp()}) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tilbake")
                    }
                }
            )
        }
    ) { innerPadding ->
        when (partyUiState) {
            is PartyUiState.Loading -> Text(
                text = "Loading...",
                modifier = Modifier.fillMaxSize().padding(innerPadding).wrapContentSize(Alignment.Center)
            )
            is PartyUiState.Success -> {
                val party = (partyUiState as PartyUiState.Success).party

                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll((rememberScrollState()))
                        .padding(16.dp)
                ) {

                    Text(
                        text = party.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(party.img).build(),
                        contentDescription = "${party.leader} sitt bilde",
                        modifier = Modifier.fillMaxWidth()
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
                            .height(20.dp)
                            .background(Color(android.graphics.Color.parseColor(party.color)))
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = party.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is PartyUiState.Error -> Text(
                text = "Noe gikk galt.",
                modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
            )
        }
    }
}

