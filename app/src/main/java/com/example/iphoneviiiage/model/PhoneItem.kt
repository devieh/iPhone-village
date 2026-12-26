package com.example.iphoneviiiage.model

data class PhoneItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,         // e.g. "iPhone 14"
    val storage: String,      // e.g. "128GB"
    val buyingPrice: Double,  // e.g. 1800000.0
    val sellingPrice: Double, // e.g. 2100000.0
    val quantity: Int,        // e.g. 8
    val condition: String = "New",
    val imei: String = "",
    val imageUrl: String = "" // Product image URL / upload path
)
