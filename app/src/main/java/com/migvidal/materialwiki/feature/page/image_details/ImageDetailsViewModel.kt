package com.migvidal.materialwiki.feature.page.image_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageDetailsViewModel @Inject constructor(private val provider: ImageDetailsProvider): ViewModel() {
    init {
        viewModelScope.launch{ provider.fetch() }
    }
}