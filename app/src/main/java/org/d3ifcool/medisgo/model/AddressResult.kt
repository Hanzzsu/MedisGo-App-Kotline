package org.d3ifcool.medisgo.model

data class AddressResult(
    val name: String? = "Loading...",
    val displayName: String? = "Loading...",
    val latitude: Double? = null,
    val longitude: Double? = null,
)