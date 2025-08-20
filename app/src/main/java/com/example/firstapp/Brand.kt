package com.example.firstapp

data class PantryItem(
    val id: Int,
    val name: String?,
    val description: String?,
    val location: String?,
    val imageUrl: String?,
    val imageName: String?,
    val size: String?,
    val extraStrOne: String?,
    val extraStrTwo: String?,
    val isActive: Int?,
    val extraIntOne: Int?,
    val extraIntTwo: Int?,
    val lastPurchase: String?, // Use String for DateTime, can parse as needed
    val lastUpdated: String?, // Use String for DateTime, can parse as needed
    val isHot: Boolean?
)
