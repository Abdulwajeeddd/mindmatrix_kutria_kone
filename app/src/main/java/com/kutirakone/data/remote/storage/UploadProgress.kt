package com.kutirakone.data.remote.storage
sealed class UploadProgress {
    data class Uploading(val percent: Int) : UploadProgress()
    data class Complete(val urls: List<String>) : UploadProgress()
    data class Failed(val error: Throwable) : UploadProgress()
}
