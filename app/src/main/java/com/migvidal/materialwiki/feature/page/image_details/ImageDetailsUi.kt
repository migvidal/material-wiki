package com.migvidal.materialwiki.feature.page.image_details

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ImageDetailsUi(modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<ImageDetailsViewModel>()
    Text("Image")
}