package com.example.vacationrentalcalendar.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacationrentalcalendar.model.Booking
import com.example.vacationrentalcalendar.model.BookingStatus
import com.example.vacationrentalcalendar.ui.theme.AvailableColor
import com.example.vacationrentalcalendar.ui.theme.BookedColor
import com.example.vacationrentalcalendar.ui.theme.EmptyColor
import com.example.vacationrentalcalendar.ui.theme.MaintenanceColor
import com.example.vacationrentalcalendar.ui.theme.PendingColor
import com.example.vacationrentalcalendar.viewmodel.CalendarViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onImportClick: () -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    val bookings by viewModel.allBookings.observeAsState(emptyList())

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Barra superior
        TopAppBar(
            title = { Text("Calendario de Reservas") },
            actions = {
                IconButton(onClick = onImportClick) {
                    Icon(
                        Icons.Filled.FileDownload,
                        contentDescription = "Importar",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = Color.White,
                actionIconContentColor = Color.White
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Navegador de mes
            MonthNavigator(currentMonth) { newMonth ->
                currentMonth = newMonth
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cuadrícula de calendario
            CalendarGrid(currentMonth, bookings)

            Spacer(modifier = Modifier.height(24.dp))

            // Leyenda
            BookingLegend()
        }
    }
}

@Composable
fun MonthNavigator(
    currentMonth: YearMonth,
    onMonthChange: (YearMonth) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = { onMonthChange(currentMonth.minusMonths(1)) }
        ) {
            Text("← Anterior")
        }

        Text(
            text = currentMonth.format(
                DateTimeFormatter.ofPattern("MMMM 'de' yyyy")
                    .withLocale(Locale("es", "ES"))
            ),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )

        Button(
            onClick = { onMonthChange(currentMonth.plusMonths(1)) }
        ) {
            Text("Próximo →")
        }
    }
}

@Composable
fun CalendarGrid(
    yearMonth: YearMonth,
    bookings: List<Booking>
) {
    val firstDay = yearMonth.atDay(1)
    val lastDay = yearMonth.atEndOfMonth()
    val daysInMonth = lastDay.dayOfMonth
    val firstDayOfWeek = firstDay.dayOfWeek.value % 7 // Lunes = 0

    Column {
        // Encabezados de días (Lunes a Domingo)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val dayHeaders = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
            dayHeaders.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Celdas de días
        val daysList = mutableListOf<Int?>()
        repeat(firstDayOfWeek) { daysList.add(null) }
        repeat(daysInMonth) { daysList.add(it + 1) }

        daysList.chunked(7).forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { day ->
                    if (day != null) {
                        val date = yearMonth.atDay(day)
                        val status = getBookingStatusForDate(date, bookings)
                        DayCell(day, status)
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    day: Int,
    status: BookingStatus?
) {
    val backgroundColor = when (status) {
        BookingStatus.AVAILABLE -> AvailableColor
        BookingStatus.BOOKED -> BookedColor
        BookingStatus.PENDING -> PendingColor
        BookingStatus.MAINTENANCE -> MaintenanceColor
        null -> EmptyColor
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .height(60.dp)
            .background(backgroundColor, shape = RoundedCornerShape(8.dp))
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BookingLegend() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Estado de las Reservas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LegendItem(AvailableColor, "Disponible")
            LegendItem(BookedColor, "Reservado")
            LegendItem(PendingColor, "Pendiente")
            LegendItem(MaintenanceColor, "Mantenimiento")
            LegendItem(EmptyColor, "Sin Reserva")
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(color, shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(text = label)
    }
}

fun getBookingStatusForDate(date: LocalDate, bookings: List<Booking>): BookingStatus? {
    return bookings
        .filter { !date.isBefore(it.startDate) && !date.isAfter(it.endDate) }
        .firstOrNull()?.status
}
