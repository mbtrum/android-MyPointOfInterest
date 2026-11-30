package com.example.mypointofinterest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mypointofinterest.ui.theme.MyPointOfInterestTheme
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyPointOfInterestTheme {
                DisplayMap()
            }
        }
    }
}

@OptIn(MapboxExperimental::class)
@Composable
fun DisplayMap() {

    // My point of interest: NSCC IT Campus!
    val myPoint = Point.fromLngLat(-63.613067,44.670000)

    // A boolean to store the state for the info card (show or hide)
    var displayCard by remember { mutableStateOf(false) }

    // Display a Box() so we can layer the info card on top of map.
    Box()
    {
        MapboxMap(
            Modifier.fillMaxSize(),
            // Center the camera on NSCC IT Campus
            mapViewportState = rememberMapViewportState {
                setCameraOptions {
                    zoom(14.0)
                    center(myPoint)
                    pitch(0.0)
                    bearing(0.0)
                }
            },
            scaleBar = {
                ScaleBar(Modifier.padding(top = 60.dp))
            },
            logo = {
                Logo(Modifier.padding(bottom = 40.dp))
            },
            attribution = {
                Attribution(Modifier.padding(bottom = 40.dp))
            }
        ) {
            // Display a basic MapBox Marker() with a click event to show the info card
            Marker(
                point = myPoint,
                onClick = {
                    displayCard = true
                }
            )
        }

        if(displayCard) {
            InfoCard(
                onClose = { displayCard = false },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f) // half the screen height
            )
        }
    }
}

@Composable
fun InfoCard(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        // Display a Box() so we can place the "X" close button on top of content
        Box(Modifier.fillMaxSize()) {

            // Scrollable column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 56.dp) // outside the scroll: stays fixed
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp) // inside: scrolls with content
            ) {
                Image(
                    painter = painterResource(R.drawable.nsccleeds),
                    contentDescription = "NSCC IT Campus"
                )

                // A loop to display some info about NSCC
                repeat(30) {
                    Text(
                        text = "Line ${it + 1}: NSCC is awesome!",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            // Close button pinned to the top-right (doesn't scroll away)
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close"
                )
            }
        }
    }
}