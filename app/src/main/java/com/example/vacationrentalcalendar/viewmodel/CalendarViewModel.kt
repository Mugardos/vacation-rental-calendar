package com.example.vacationrentalcalendar.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.vacationrentalcalendar.data.repository.BookingRepository
import com.example.vacationrentalcalendar.model.Booking
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModel(private val repository: BookingRepository) : ViewModel() {

    val allBookings: LiveData<List<Booking>> = repository.allBookings

    fun insert(booking: Booking) = viewModelScope.launch {
        repository.insert(booking)
    }

    fun update(booking: Booking) = viewModelScope.launch {
        repository.update(booking)
    }

    fun delete(booking: Booking) = viewModelScope.launch {
        repository.delete(booking)
    }

    fun getBookingsForDate(date: LocalDate): LiveData<List<Booking>> = liveData {
        val bookings = allBookings.value?.filter { booking ->
            !date.isBefore(booking.startDate) && !date.isAfter(booking.endDate)
        } ?: emptyList()
        emit(bookings)
    }

    fun getBookingsForMonth(yearMonth: YearMonth): LiveData<List<Booking>> = liveData {
        val bookings = allBookings.value?.filter { booking ->
            val startMonth = YearMonth.from(booking.startDate)
            val endMonth = YearMonth.from(booking.endDate)
            !startMonth.isAfter(yearMonth) && !endMonth.isBefore(yearMonth)
        } ?: emptyList()
        emit(bookings)
    }
}

class CalendarViewModelFactory(private val repository: BookingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalendarViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
