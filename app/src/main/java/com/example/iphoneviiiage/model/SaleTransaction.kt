package com.example.iphoneviiiage.model

data class SaleTransaction(
    val id: String = java.util.UUID.randomUUID().toString(),
    val phoneId: String,
    val phoneName: String,
    val quantitySold: Int,
    val sellingPrice: Double,
    val buyingPrice: Double,
    val totalSale: Double,
    val costPrice: Double,
    val profit: Double,
    val customerName: String = "Walk-in Customer",
    val date: String = "Today, 10:24 AM"
)
