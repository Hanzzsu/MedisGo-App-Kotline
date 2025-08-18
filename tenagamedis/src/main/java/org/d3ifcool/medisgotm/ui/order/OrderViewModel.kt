package org.d3ifcool.medisgotm.ui.order

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.MedicalReport
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.FilterOption
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class OrderViewModel(
    private val userRepository: UserRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _fetchedOrders = MutableStateFlow<List<OrderDTO>?>(null)
    val fetchedOrders: StateFlow<List<OrderDTO>?> = _fetchedOrders

    private val _allOrders = MutableStateFlow<List<OrderDTO>?>(null)

    private val _filterOption = MutableStateFlow(FilterOption.ALL)
    val filterOption: StateFlow<FilterOption> = _filterOption

    private val _customDateRange = MutableStateFlow<Pair<Timestamp, Timestamp>?>(null)
    val customDateRange: StateFlow<Pair<Timestamp, Timestamp>?> = _customDateRange

    private val _onTheWayOrderIds = MutableStateFlow<List<String>>(emptyList())
    val onTheWayOrderIds = _onTheWayOrderIds.asStateFlow()

    var fetchStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var submissionStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var profileData = mutableStateOf<User?>(null)
        private set

    private var listenerJob: Job? = null

    init {
        observeOrders()
        observeProfileData()
    }

    fun observeProfileData() {
        fetchStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getProfileData(
                onDataUpdated = {
                    fetchStatus.value = ResponseStatus.SUCCESS
                    profileData.value = it
                    Log.d("ProfileVM", "fetchedInitData $it")
                },
                onError = {
                    fetchStatus.value = ResponseStatus.FAILED.apply {
                        updateMessage("Failed: ${it.message}")
                    }
                }
            )
        }
    }

    fun observeOrders() {
        fetchStatus.value = ResponseStatus.LOADING
        listenerJob?.cancel()
        listenerJob = viewModelScope.launch {
            orderRepository.getOrdersFlow(
                isEmployee = true,
                status = listOf(OrderStatus.ONGOING, OrderStatus.ON_THE_WAY, OrderStatus.ARRIVED)
            )
                .catch { e ->
                    Log.e("OrderViewModel", "Error syncing orders", e)
                    fetchStatus.value = ResponseStatus.FAILED
                }
                .collect { orders ->
                    Log.d("OrderViewModel", "FetchedOrders: $orders")
                    _allOrders.value = orders
                    applyFilter()
                    fetchStatus.value = ResponseStatus.SUCCESS

                    // Filter for ongoing orders (statuses: ONGOING, ON_THE_WAY)
                    val ongoingOrders = orders.filter {
                        it.orderStatus == OrderStatus.ON_THE_WAY
                    }

                    _onTheWayOrderIds.value = ongoingOrders.map { it.id ?: "-" }

                    Log.d("OrderViewModel", "onGoingOrderIds updated: ${onTheWayOrderIds.value}")
                }
        }
    }

    fun setFilterOption(option: FilterOption) {
        _filterOption.value = option
        if (option != FilterOption.CUSTOM) {
            _customDateRange.value = null
        }
        applyFilter()
    }

    fun setCustomDateRange(startDate: Timestamp, endDate: Timestamp) {
        _filterOption.value = FilterOption.CUSTOM
        _customDateRange.value = Pair(startDate, endDate)
        applyFilter()
    }

    private fun applyFilter() {
        val TAG = "OrderFilter"

        val allOrders = _allOrders.value ?: return
        val currentFilterOption = _filterOption.value
        val currentDateRange = _customDateRange.value
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        Log.i(TAG, "Applying filter: $currentFilterOption")

        val filteredOrders = when (currentFilterOption) {
            FilterOption.ALL -> {
                Log.i(TAG, "Total orders: ${allOrders.size}")
                allOrders.forEach { order ->
                    Log.i(
                        TAG,
                        "Order ID: ${order.id}, Updated At: ${
                            order.statusUpdatedAt?.toDate()?.let { dateFormat.format(it) } ?: "null"
                        }")
                }
                allOrders
            }

            FilterOption.THIS_WEEK -> {
                val calendar = Calendar.getInstance()
                val today = calendar.time

                // Calculate days since Monday (Monday = 0, Sunday = 6)
                val daysSinceMonday = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> 0
                    Calendar.TUESDAY -> 1
                    Calendar.WEDNESDAY -> 2
                    Calendar.THURSDAY -> 3
                    Calendar.FRIDAY -> 4
                    Calendar.SATURDAY -> 5
                    Calendar.SUNDAY -> 6
                    else -> 0
                }

                // Get start of this week (Monday)
                val startOfWeek = Calendar.getInstance().apply {
                    time = today
                    add(Calendar.DAY_OF_MONTH, -daysSinceMonday)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time

                // Get end of this week (Sunday 23:59:59)
                val endOfWeek = Calendar.getInstance().apply {
                    time = startOfWeek
                    add(Calendar.DAY_OF_MONTH, 6)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }.time

                Log.i(
                    TAG,
                    "Filtering orders for this week (${dateFormat.format(startOfWeek)} to ${
                        dateFormat.format(endOfWeek)
                    })"
                )

                allOrders.filter { order ->
                    val orderDate = order.statusUpdatedAt?.toDate()
                    Log.i(
                        TAG,
                        "Checking Order ID: ${order.id}, Updated At: ${
                            orderDate?.let {
                                dateFormat.format(it)
                            } ?: "null"
                        }")

                    orderDate?.let {
                        // Order must be within this week (inclusive)
                        !it.before(startOfWeek) && !it.after(endOfWeek)
                    } ?: false
                }
            }

            FilterOption.THIS_MONTH -> {
                val calendar = Calendar.getInstance()

                // Get start of this month
                val startOfMonth = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time

                // Get end of this month
                val endOfMonth = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }.time

                Log.i(
                    TAG,
                    "Filtering orders for this month (${dateFormat.format(startOfMonth)} to ${
                        dateFormat.format(endOfMonth)
                    })"
                )

                allOrders.filter { order ->
                    val orderDate = order.statusUpdatedAt?.toDate()
                    Log.i(
                        TAG,
                        "Checking Order ID: ${order.id}, Updated At: ${
                            orderDate?.let {
                                dateFormat.format(it)
                            } ?: "null"
                        }")

                    orderDate?.let {
                        // Order must be within this month
                        !it.before(startOfMonth) && !it.after(endOfMonth)
                    } ?: false
                }
            }

            FilterOption.CUSTOM -> {
                if (currentDateRange != null) {
                    val startDate = currentDateRange.first.toDate()
                    val endDate = Calendar.getInstance().apply {
                        time = currentDateRange.second.toDate()
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }.time

                    Log.i(
                        TAG,
                        "Filtering orders from custom range: ${dateFormat.format(startDate)} to ${
                            dateFormat.format(endDate)
                        }"
                    )

                    allOrders.filter { order ->
                        val orderDate = order.statusUpdatedAt?.toDate()
                        Log.i(
                            TAG,
                            "Checking Order ID: ${order.id}, Updated At: ${
                                orderDate?.let {
                                    dateFormat.format(it)
                                } ?: "null"
                            }")

                        orderDate?.let {
                            !it.before(startDate) && !it.after(endDate)
                        } ?: false
                    }
                } else {
                    Log.w(TAG, "Custom date range is null, returning all orders")
                    allOrders
                }
            }
        }

        // Sort by creation date (newest first)
        val sortedOrders = filteredOrders.sortedByDescending { it.statusUpdatedAt?.toDate() }

        Log.d(TAG, "Total filtered orders: ${sortedOrders.size}")
        sortedOrders.forEach { order ->
            Log.d(
                TAG,
                "Filtered Order ID: ${order.id}, Updated At: ${
                    order.statusUpdatedAt?.toDate()?.let { dateFormat.format(it) } ?: "null"
                }")
        }

        _fetchedOrders.value = sortedOrders
    }

    fun markAsDone(orderId: String, medicalReport: MedicalReport? = null) {
        submissionStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submissionStatus.value = orderRepository.markAsDoneDoctor(orderId, medicalReport)
        }
    }

    fun setLoading(isLoading: Boolean) {
        submissionStatus.value = if (isLoading) ResponseStatus.LOADING else ResponseStatus.IDLE
    }

    fun reset() {
        submissionStatus.value = ResponseStatus.IDLE
    }

    override fun onCleared() {
        listenerJob?.cancel()
        super.onCleared()
    }
}

data class OngoingOrder(
    val id: String = "",
)