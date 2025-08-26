package com.odevs.flowlio.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.odevs.flowlio.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flowlio", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF5D768B) // Ocean Deep Blue
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo (ha be van téve a res/drawable alá flowlio_logo néven)
            Image(
                painter = painterResource(id = R.drawable.flowlio_logo),
                contentDescription = "Flowlio Logo",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { navController.navigate("calendar") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC8B39B) // Warm Sandy Beige
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Open Calendar",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp)) // kis távolság a két gomb között

            Button(
                onClick = { navController.navigate("ledger") }, // <<< Ledger screen route
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5D768B) // Ocean Deep Blue
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Open Ledger",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

        }
    }
}
