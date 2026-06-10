package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TaxiDatabase
import com.example.data.TaxiDriver
import com.example.data.TaxiOrder
import com.example.data.TaxiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class TaxiRole {
    PASSENGER,
    DRIVER,
    ADMIN
}

data class RoutePreset(
    val id: Int,
    val pickup: String,
    val dropoff: String,
    val basePrice: Double,
    val pathPoints: List<Pair<Float, Float>>
)

class TaxiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaxiRepository = TaxiRepository(
        TaxiDatabase.getDatabase(application).taxiDao()
    )

    // Simulated available Kyiv and Lviv routes
    val routePresets = listOf(
        RoutePreset(
            id = 0,
            pickup = "Золоті Ворота",
            dropoff = "Майдан Незалежності",
            basePrice = 0.0,
            pathPoints = listOf(0.1f to 0.8f, 0.25f to 0.7f, 0.45f to 0.5f, 0.7f to 0.45f, 0.9f to 0.2f)
        ),
        RoutePreset(
            id = 1,
            pickup = "Залізничний Вокзал",
            dropoff = "Хрещатик",
            basePrice = 0.0,
            pathPoints = listOf(0.1f to 0.9f, 0.3f to 0.75f, 0.5f to 0.7f, 0.65f to 0.4f, 0.9f to 0.3f)
        ),
        RoutePreset(
            id = 2,
            pickup = "Аеропорт 'Бориспіль'",
            dropoff = "Центр (Золоті Ворота)",
            basePrice = 0.0,
            pathPoints = listOf(0.1f to 0.85f, 0.4f to 0.8f, 0.55f to 0.5f, 0.7f to 0.4f, 0.9f to 0.15f)
        ),
        RoutePreset(
            id = 3,
            pickup = "Залізничний Вокзал (Львів)",
            dropoff = "Площа Ринок",
            basePrice = 0.0,
            pathPoints = listOf(0.1f to 0.9f, 0.25f to 0.5f, 0.5f to 0.6f, 0.75f to 0.35f, 0.9f to 0.2f)
        ),
        RoutePreset(
            id = 4,
            pickup = "Пл. Франка",
            dropoff = "Високий Замок",
            basePrice = 0.0,
            pathPoints = listOf(0.1f to 0.75f, 0.35f to 0.8f, 0.6f to 0.45f, 0.75f to 0.5f, 0.9f to 0.25f)
        )
    )

    // UI state flows
    private val _allDrivers = MutableStateFlow<List<TaxiDriver>>(emptyList())
    val allDrivers: StateFlow<List<TaxiDriver>> = _allDrivers.asStateFlow()

    private val _approvedDrivers = MutableStateFlow<List<TaxiDriver>>(emptyList())
    val approvedDrivers: StateFlow<List<TaxiDriver>> = _approvedDrivers.asStateFlow()

    private val _allOrders = MutableStateFlow<List<TaxiOrder>>(emptyList())
    val allOrders: StateFlow<List<TaxiOrder>> = _allOrders.asStateFlow()

    private val _pendingOrders = MutableStateFlow<List<TaxiOrder>>(emptyList())
    val pendingOrders: StateFlow<List<TaxiOrder>> = _pendingOrders.asStateFlow()

    private val _currentRole = MutableStateFlow(TaxiRole.PASSENGER)
    val currentRole: StateFlow<TaxiRole> = _currentRole.asStateFlow()

    private val _selectedDriverId = MutableStateFlow<Int?>(null)
    val selectedDriverId: StateFlow<Int?> = _selectedDriverId.asStateFlow()

    private val _driverCabinetSelectedId = MutableStateFlow<Int?>(null)
    val driverCabinetSelectedId: StateFlow<Int?> = _driverCabinetSelectedId.asStateFlow()

    private val _passengerTargetDriverId = MutableStateFlow<Int?>(null)
    val passengerTargetDriverId: StateFlow<Int?> = _passengerTargetDriverId.asStateFlow()

    private val _lastCancelledOrderMessage = MutableStateFlow<String?>(null)
    val lastCancelledOrderMessage: StateFlow<String?> = _lastCancelledOrderMessage.asStateFlow()

    fun clearLastCancelledOrderMessage() {
        _lastCancelledOrderMessage.value = null
    }

    fun selectDriverCabinet(driverId: Int?) {
        _driverCabinetSelectedId.value = driverId
    }

    fun selectPassengerTargetDriver(driverId: Int?) {
        _passengerTargetDriverId.value = driverId
    }

    // Passenger booking parameters
    val selectedRouteIndex = MutableStateFlow(0)
    val customPassengerName = MutableStateFlow("Олександр")

    // Satellite view and user GPS location states
    val isSatelliteMode = MutableStateFlow(false)
    val myLocationX = MutableStateFlow(0.35f)
    val myLocationY = MutableStateFlow(0.42f)

    // Custom map-based coordinate parameters
    val customPickupX = MutableStateFlow<Float?>(null)
    val customPickupY = MutableStateFlow<Float?>(null)
    val customDropoffX = MutableStateFlow<Float?>(null)
    val customDropoffY = MutableStateFlow<Float?>(null)
    val customPickupName = MutableStateFlow<String?>(null)
    val customDropoffName = MutableStateFlow<String?>(null)

    // Live state calculations safely referencing StateFlows
    val currentSelectedDriver: StateFlow<TaxiDriver?> = combine(allDrivers, _driverCabinetSelectedId) { drivers, id ->
        drivers.find { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current active order for the passenger (not completed/cancelled)
    val passengerActiveOrder: StateFlow<TaxiOrder?> = allOrders.map { orders ->
        orders.firstOrNull { it.status != "COMPLETED" && it.status != "CANCELLED" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Active order assigned to the current driver (if the active driver is set)
    val driverActiveOrder: StateFlow<TaxiOrder?> = combine(allOrders, _driverCabinetSelectedId) { orders, driverId ->
        if (driverId == null) null
        else {
            // First show if they have a currently accepted/ongoing ride
            val activeRide = orders.firstOrNull {
                it.driverId == driverId && it.status != "COMPLETED" && it.status != "CANCELLED"
            }
            if (activeRide != null) activeRide
            else {
                // If on duty and available, show the newest PENDING order targeted to them or unassigned
                val currentDriver = repository.getDriverById(driverId)
                if (currentDriver != null && currentDriver.isApprovedByAdmin && currentDriver.isOnDuty) {
                    orders.firstOrNull { (it.driverId == driverId || it.driverId == null) && it.status == "PENDING" }
                } else {
                    null
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Assigned driver details (if the passenger order is assigned)
    val currentOrderDriver: StateFlow<TaxiDriver?> = combine(passengerActiveOrder, allDrivers) { order, drivers ->
        if (order?.driverId != null) {
            drivers.find { it.id == order.driverId }
        } else {
            null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Collect database flows and pipe them into our state flows
        repository.allDrivers
            .onEach { _allDrivers.value = it }
            .launchIn(viewModelScope)

        repository.approvedDrivers
            .onEach { _approvedDrivers.value = it }
            .launchIn(viewModelScope)

        repository.allOrders
            .onEach { _allOrders.value = it }
            .launchIn(viewModelScope)

        repository.pendingOrders
            .onEach { _pendingOrders.value = it }
            .launchIn(viewModelScope)

        // Start with empty driver database as requested by user
        viewModelScope.launch {
            allDrivers.first().let { currentList ->
                // No prefilled drivers - admin must add and approve them live
            }
        }
    }

    fun switchRole(role: TaxiRole) {
        _currentRole.value = role
    }

    fun selectDriver(driverId: Int?) {
        _selectedDriverId.value = driverId
    }

    // Passanger actions
    fun requestTaxi(targetDriverId: Int? = null) {
        viewModelScope.launch {
            val passenger = customPassengerName.value.ifBlank { "Пасажир" }
            
            // Clear any old rejection banner
            _lastCancelledOrderMessage.value = null

            // Cancel other non-completed orders first (to have clean simulation)
            allOrders.value.forEach {
                if (it.status != "COMPLETED" && it.status != "CANCELLED") {
                    repository.updateOrder(it.copy(status = "CANCELLED"))
                }
            }

            val isCustomRoute = customPickupX.value != null && customDropoffX.value != null
            val newOrder = if (isCustomRoute) {
                TaxiOrder(
                    passengerName = passenger,
                    pickupLocation = customPickupName.value ?: "Обрана Точка A",
                    dropoffLocation = customDropoffName.value ?: "Обрана Точка B",
                    price = 0.0,
                    status = "PENDING",
                    driverId = targetDriverId,
                    routeIndex = -1, // -1 means custom coordinate-based route
                    pickupX = customPickupX.value ?: 0.5f,
                    pickupY = customPickupY.value ?: 0.5f,
                    dropoffX = customDropoffX.value ?: 0.5f,
                    dropoffY = customDropoffY.value ?: 0.5f,
                    isGpsShared = false
                )
            } else {
                val route = routePresets[selectedRouteIndex.value]
                val startPt = route.pathPoints.first()
                val endPt = route.pathPoints.last()
                TaxiOrder(
                    passengerName = passenger,
                    pickupLocation = route.pickup,
                    dropoffLocation = route.dropoff,
                    price = route.basePrice,
                    status = "PENDING",
                    driverId = targetDriverId,
                    routeIndex = route.id,
                    pickupX = startPt.first,
                    pickupY = startPt.second,
                    dropoffX = endPt.first,
                    dropoffY = endPt.second,
                    isGpsShared = false
                )
            }
            repository.insertOrder(newOrder)
        }
    }

    fun selectCustomPickup(x: Float, y: Float, name: String) {
        customPickupX.value = x
        customPickupY.value = y
        customPickupName.value = name
    }

    fun selectCustomDropoff(x: Float, y: Float, name: String) {
        customDropoffX.value = x
        customDropoffY.value = y
        customDropoffName.value = name
    }

    fun resetCustomPoints() {
        customPickupX.value = null
        customPickupY.value = null
        customDropoffX.value = null
        customDropoffY.value = null
        customPickupName.value = null
        customDropoffName.value = null
    }

    fun shareGpsForOrder(orderId: Int) {
        viewModelScope.launch {
            val order = allOrders.value.find { it.id == orderId }
            if (order != null) {
                repository.updateOrder(order.copy(isGpsShared = true))
            }
        }
    }

    fun cancelPassengerOrder(orderId: Int) {
        viewModelScope.launch {
            val order = allOrders.value.find { it.id == orderId }
            if (order != null) {
                repository.updateOrder(order.copy(status = "CANCELLED"))
                // Also liberate motorist
                order.driverId?.let { dId ->
                    val driver = repository.getDriverById(dId)
                    if (driver != null) {
                        repository.updateDriver(driver.copy(isAvailable = true))
                    }
                }
            }
        }
    }

    // Driver actions
    fun acceptOrder(orderId: Int, driverId: Int) {
        viewModelScope.launch {
            val order = allOrders.value.find { it.id == orderId }
            val driver = repository.getDriverById(driverId)

            if (order != null && driver != null && driver.isApprovedByAdmin) {
                // Update driver status
                repository.updateDriver(driver.copy(isAvailable = false))
                // Update order status
                repository.updateOrder(order.copy(status = "ACCEPTED", driverId = driverId))
            }
        }
    }

    fun rejectPendingOrder(orderId: Int) {
        viewModelScope.launch {
            val order = allOrders.value.find { it.id == orderId }
            if (order != null) {
                // Determine driver name for feedback notification
                val driverName = order.driverId?.let { repository.getDriverById(it)?.name } 
                    ?: _driverCabinetSelectedId.value?.let { repository.getDriverById(it)?.name } 
                    ?: "Водій"
                _lastCancelledOrderMessage.value = "Водій $driverName відхилив ваше замовлення."
                
                repository.updateOrder(order.copy(status = "CANCELLED"))
            }
        }
    }

    fun updateOrderStatus(orderId: Int, newStatus: String) {
        viewModelScope.launch {
            val order = allOrders.value.find { it.id == orderId }
            if (order != null) {
                repository.updateOrder(order.copy(status = newStatus))

                // If completed or cancelled, make motorist available again
                if (newStatus == "COMPLETED" || newStatus == "CANCELLED") {
                    order.driverId?.let { dId ->
                        val driver = repository.getDriverById(dId)
                        if (driver != null) {
                            repository.updateDriver(driver.copy(isAvailable = true))
                        }
                    }
                }
            }
        }
    }

    fun toggleDriverDuty(driverId: Int) {
        viewModelScope.launch {
            val driver = repository.getDriverById(driverId)
            if (driver != null) {
                repository.updateDriver(driver.copy(isOnDuty = !driver.isOnDuty))
            }
        }
    }

    // Admin actions
    fun registerNewDriver(name: String, carModel: String, licensePlate: String) {
        viewModelScope.launch {
            if (name.isNotBlank() && carModel.isNotBlank() && licensePlate.isNotBlank()) {
                val newDriver = TaxiDriver(
                    name = name,
                    carModel = carModel,
                    licensePlate = licensePlate,
                    isApprovedByAdmin = false // Needs admin approval to on-duty
                )
                repository.insertDriver(newDriver)
            }
        }
    }

    fun approveDriver(driverId: Int) {
        viewModelScope.launch {
            val driver = repository.getDriverById(driverId)
            if (driver != null) {
                repository.updateDriver(driver.copy(isApprovedByAdmin = true))
            }
        }
    }

    fun revokeDriverApproval(driverId: Int) {
        viewModelScope.launch {
            val driver = repository.getDriverById(driverId)
            if (driver != null) {
                repository.updateDriver(driver.copy(
                    isApprovedByAdmin = false,
                    isOnDuty = false,
                    isAvailable = true
                ))
            }
        }
    }

    fun deleteDriver(driverId: Int) {
        viewModelScope.launch {
            repository.deleteDriver(driverId)
            if (_selectedDriverId.value == driverId) {
                _selectedDriverId.value = null
            }
            if (_driverCabinetSelectedId.value == driverId) {
                _driverCabinetSelectedId.value = null
            }
        }
    }

    fun clearOrdersHistory() {
        viewModelScope.launch {
            repository.clearAllOrders()
            // Make all drivers available on clear
            allDrivers.value.forEach {
                repository.updateDriver(it.copy(isAvailable = true))
            }
        }
    }
}

class TaxiViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaxiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaxiViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
