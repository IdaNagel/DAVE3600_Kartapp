package com.example.kartapp385499.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kartapp385499.viewmodels.MapViewModel
import com.example.kartapp385499.R
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapScreen(viewModel: MapViewModel = viewModel()) {
    val oslo = LatLng(59.9139, 10.7522) // Oslo sentrum
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(oslo, 12f) // zoom 12 passer by
    }

    val mapPositions by viewModel.MapPositions.collectAsState()
    var selectedPosition by remember { mutableStateOf<LatLng?>(null) }
    var adresse by remember { mutableStateOf("") }
    var beskrivelse by remember { mutableStateOf("") }


    var showDialog by remember { mutableStateOf(false) }
    var dialogText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(Modifier.height(45.dp))

        Text(
            text = stringResource(R.string.Title_app),
            modifier = Modifier.padding(16.dp)
                .align(Alignment.CenterHorizontally),
            fontSize = 35.sp,
            fontWeight = FontWeight.SemiBold

        )

        Box(
            modifier = Modifier.fillMaxWidth()
                .height(550.dp)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapClick = { latLng ->
                    selectedPosition = latLng
                }
            ) {
                // Markør for eksisterende steder
                mapPositions.forEach { pos ->
                    Marker(
                        state = remember(pos) {
                            MarkerState(
                                LatLng(
                                    pos.breddegrad,
                                    pos.Lengdegrad
                                )
                            )
                        },
                        title = pos.Adresse,
                        snippet = pos.Beskrivelse,
                        onInfoWindowClick = {
                            dialogText = "${pos.Adresse}\n${pos.Beskrivelse}"
                            showDialog = true
                        }
                    )
                }

                // Markør for valgt posisjon
                selectedPosition?.let { pos ->
                    Marker(
                        state = remember(pos) { MarkerState(pos) },
                    )
                }

            }
            // Skjema for å legge til nytt sted
            selectedPosition?.let { pos ->
                Dialog(onDismissRequest = { selectedPosition = null }) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                            .background(Color.White)
                            .padding(8.dp)
                    ) {
                        Text(stringResource(R.string.Valgt_ny_plass))
                        OutlinedTextField(
                            value = adresse,
                            onValueChange = { adresse = it },
                            label = { Text(stringResource(R.string.adresse)) }
                        )
                        OutlinedTextField(
                            value = beskrivelse,
                            onValueChange = { beskrivelse = it },
                            label = { Text(stringResource(R.string.beskrivelse)) }
                        )
                        Row {
                            Button(
                                onClick = {
                                    if (adresse.isNotBlank() && beskrivelse.isNotBlank()) {
                                        viewModel.addPlace(
                                            adresse,
                                            beskrivelse,
                                            pos.latitude,
                                            pos.longitude
                                        )
                                        // Reset skjema og marker
                                        selectedPosition = null
                                        adresse = ""
                                        beskrivelse = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.Legg_til))
                            }
                            Button(
                                onClick = {
                                    selectedPosition = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.Avbryt))
                            }
                        }

                    }
                }

            }



            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    confirmButton = {
                        Button(onClick = { showDialog = false }) {
                            Text(stringResource(R.string.ok))
                        }
                    },
                    title = { Text(stringResource(R.string.Informasjon) + adresse) },
                    text = { Text(dialogText) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(stringResource(R.string.info_app),
            modifier = Modifier.padding(16.dp),
            fontSize = 15.sp,
            fontStyle = FontStyle.Italic
        )
    }
}