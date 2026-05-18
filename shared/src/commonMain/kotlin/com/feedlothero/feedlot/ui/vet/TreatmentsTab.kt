package com.feedlothero.feedlot.ui.vet

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import cafe.adriel.voyager.transitions.SlideTransition

object TreatmentsTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val title = "Health"
            val icon = rememberVectorPainter(Icons.Default.MedicalInformation)
            
            return remember {
                TabOptions(
                    index = 6u,
                    title = title,
                    icon = icon
                )
            }
        }

    @Composable
    override fun Content() {
        Navigator(TreatmentScreen()) { navigator ->
            SlideTransition(navigator)
        }
    }
}
