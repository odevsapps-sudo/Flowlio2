package com.odevs.flowlio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.odevs.flowlio.ui.navigation.FlowlioNavGraph
import com.odevs.flowlio.ui.theme.FlowlioTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlowlioApp(
                          )
        }
    }
}

@Composable
fun FlowlioApp() {
    FlowlioTheme {
        Surface(
            modifier = Modifier,
            color = MaterialTheme.colorScheme.background
        ) {
            FlowlioNavGraph()
        }
    }
}
