package com.example.data

import kotlinx.coroutines.flow.Flow

class TaxiRepository(private val taxiDao: TaxiDao) {
    val allDrivers: Flow<List<TaxiDriver>> = taxiDao.getAllDrivers()
    val approvedDrivers: Flow<List<TaxiDriver>> = taxiDao.getApprovedDrivers()
    val allOrders: Flow<List<TaxiOrder>> = taxiDao.getAllOrders()
    val pendingOrders: Flow<List<TaxiOrder>> = taxiDao.getPendingOrders()

    suspend fun getDriverById(id: Int): TaxiDriver? = taxiDao.getDriverById(id)

    suspend fun insertDriver(driver: TaxiDriver): Long = taxiDao.insertDriver(driver)

    suspend fun updateDriver(driver: TaxiDriver) = taxiDao.updateDriver(driver)

    suspend fun deleteDriver(id: Int) = taxiDao.deleteDriverById(id)

    suspend fun insertOrder(order: TaxiOrder): Long = taxiDao.insertOrder(order)

    suspend fun updateOrder(order: TaxiOrder) = taxiDao.updateOrder(order)

    fun getOrdersForDriver(driverId: Int): Flow<List<TaxiOrder>> = taxiDao.getOrdersForDriver(driverId)

    suspend fun clearAllOrders() = taxiDao.clearAllOrders()
}
