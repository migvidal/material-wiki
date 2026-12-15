package com.migvidal.materialwiki.core.ui.model

import android.util.Log
import com.migvidal.materialwiki.core.ui.model.RequestStatus.Failure.FailureKind.WhileCaching
import com.migvidal.materialwiki.core.ui.model.RequestStatus.Failure.FailureKind.WhileFetching
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant

interface DataResponse<T> {
    val data: T
    val lastUpdatedAt: Instant
    val status: RequestStatus
}

sealed interface RequestStatus {
    data object Success : RequestStatus
    data object Loading : RequestStatus
    data class Failure(
        val kind: FailureKind,
        val throwable: Throwable? = null,
    ) : RequestStatus {
        enum class FailureKind {
            WhileFetching, WhileCaching
        }
    }
}

suspend fun <F, C> downloadData(
    status: MutableStateFlow<RequestStatus>,
    fetchBlock: suspend () -> F,
    cacheBlock: suspend (F) -> C,
): C? {
    status.update { RequestStatus.Loading }
    runCatching {
        fetchBlock()
    }
        .onSuccess {data ->
            runCatching {
                cacheBlock(data)
            }
                .onSuccess {
                    status.update { RequestStatus.Success }
                    return it
                }
                .onFailure { throwable ->
                    Log.e("downloadData", "Error caching data", throwable)
                    status.update {
                        RequestStatus.Failure(
                            kind = WhileCaching,
                            throwable = throwable,
                        )
                    }
                    return null
                }
        }
        .onFailure { throwable ->
            Log.e("downloadData", "Error downloading data", throwable)
            status.update { RequestStatus.Failure(kind = WhileFetching, throwable = throwable) }
        }
    return null
}