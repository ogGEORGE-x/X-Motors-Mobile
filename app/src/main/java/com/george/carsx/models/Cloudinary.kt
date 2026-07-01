package com.george.carsx.models

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback

fun uploadToCloudinary(uri: Uri, preset: String = "cars_upload", onComplete: (String?) -> Unit) {
    MediaManager.get().upload(uri)
        .unsigned(preset)
        .callback(object : UploadCallback {
            override fun onStart(requestId: String) {}

            override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

            override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                val secureUrl = resultData["https://api.cloudinary.com/v1_1/dwuda6wfw/image/upload"] as? String
                onComplete(secureUrl)
            }

            override fun onError(requestId: String, error: ErrorInfo) {
                onComplete(null)
            }

            override fun onReschedule(requestId: String, error: ErrorInfo) {}
        })
        .dispatch()
}
