package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "taxi_orders")
data class TaxiOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val passengerName: String,
    val pickupLocation: String,
    val dropoffLocation: String,
    val price: Double,
    val status: String, // PENDING, ACCEPTED, ARRIVED, IN_PROGRESS, COMPLETED, CANCELLED
    val driverId: Int? = null,
    val routeIndex: Int = 0, // Selection index for drawing custom paths
    val pickupX: Float = 0.5f,
    val pickupY: Float = 0.5f,
    val dropoffX: Float = 0.5f,
    val dropoffY: Float = 0.5f,
    val isGpsShared: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
