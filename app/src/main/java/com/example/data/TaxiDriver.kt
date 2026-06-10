package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "taxi_drivers")
data class TaxiDriver(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val carModel: String,
    val licensePlate: String,
    val isApprovedByAdmin: Boolean = false,
    val isOnDuty: Boolean = false,
    val isAvailable: Boolean = true
)
