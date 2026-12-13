package com.migvidal.materialwiki.feature.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.ui.model.IddPageDto
import com.migvidal.materialwiki.core.ui.model.PageNavDto
import com.migvidal.materialwiki.core.ui.model.TitledPageDto
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ArticleViewModel.Factory::class)
class ArticleViewModel @AssistedInject constructor(
    private val articleProvider: ArticleStateProvider,
    @Assisted private val pageNavDto: PageNavDto,
) : ViewModel() {

    private val _title = MutableStateFlow<String?>(null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val state = _title.flatMapLatest {
        articleProvider.getState(
            title = it ?: return@flatMapLatest emptyFlow(),
            mainImage = pageNavDto.mainImage,
            mostReadInfo = pageNavDto.mostReadInfo
        )
    }

    fun download() {
        viewModelScope.launch {
            val result = when (pageNavDto) {
                is IddPageDto -> articleProvider.downloadById(pageNavDto.pageId)
                is TitledPageDto -> articleProvider.downloadByTitle(pageNavDto.titles.canonical)
            }
            _title.update {
                result?.title
            }
        }
    }

    init {
        download()
    }

    @AssistedFactory
    interface Factory {
        fun create(pageNavDto: PageNavDto): ArticleViewModel
    }
}

