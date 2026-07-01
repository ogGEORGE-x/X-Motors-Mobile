package com.george.carsx.models

data class Purchase(
    var id: String = "",
    var carId: String = "",
    var carName: String = "",
    var carPrice: String = "",
    var imageUrl: String = "",
    var userId: String = "",
    var purchaseDate: Long = 0
)
