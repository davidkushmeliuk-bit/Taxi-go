package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxiDao {
    // Drivers actions
    @Query("SELECT * FROM taxi_drivers ORDER BY id DESC")
    fun getAllDrivers(): Flow<List<TaxiDriver>>

    @Query("SELECT * FROM taxi_drivers WHERE isApprovedByAdmin = 1 ORDER BY name ASC")
    fun getApprovedDrivers(): Flow<List<TaxiDriver>>

    @Query("SELECT * FROM taxi_drivers WHERE id = :id LIMIT 1")
    suspend fun getDriverById(id: Int): TaxiDriver?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: TaxiDriver): Long

    @Update
    suspend fun updateDriver(driver: TaxiDriver)

    @Query("DELETE FROM taxi_drivers WHERE id = :id")
    suspend fun deleteDriverById(id: Int)

    // Orders actions
    @Query("SELECT * FROM taxi_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<TaxiOrder>>

    @Query("SELECT * FROM taxi_orders WHERE status = 'PENDING' ORDER BY timestamp DESC")
    fun getPendingOrders(): Flow<List<TaxiOrder>>

    @Query("SELECT * FROM taxi_orders WHERE driverId = :driverId ORDER BY timestamp DESC")
    fun getOrdersForDriver(driverId: Int): Flow<List<TaxiOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: TaxiOrder): Long

    @Update
    suspend fun updateOrder(order: TaxiOrder)

    @Query("DELETE FROM taxi_orders WHERE id = :id")
    suspend fun deleteOrderById(id: Int)

    @Query("DELETE FROM taxi_orders")
    suspend fun clearAllOrders()
}
