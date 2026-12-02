package com.example.mypointofinterest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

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

@OptIn(MapboxExperimental::class, ExperimentalMaterial3Api::class)
@Composable
fun DisplayMap() {

    // My point of interest: NSCC IT Campus!
    val myPoint = Point.fromLngLat(-63.613067,44.670000)

    // A boolean to store the state for the bottom info sheet
    var showBottomSheet by remember { mutableStateOf(false) }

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
                    showBottomSheet = true
                }
            )
        }

        // Material3 Bottom Sheet
        // https://developer.android.com/develop/ui/compose/components/bottom-sheets
        val sheetState = rememberModalBottomSheetState()
        val scope = rememberCoroutineScope()

        if(showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false

                },
                sheetState = sheetState
            ) {
                //
                // Sheet content
                //

                // Close button
                Button(onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showBottomSheet = false
                        }
                    }
                }) {
                    Text("Hide bottom sheet")
                }

                // Scrollable column for main content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.nsccleeds),
                        contentDescription = "NSCC IT Campus"
                    )

                    repeat(30) { index ->
                        Text(
                            text = "Item ${index}: NSCC is awesome!",
                            style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}