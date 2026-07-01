package com.george.carsx.models

data class Message(
    var id: String = "",
    var senderId: String = "",
    var receiverId: String = "",
    var text: String = "",
    var timestamp: Long = 0L,
    var carId: String = ""
)
