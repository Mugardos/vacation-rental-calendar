package com.example.vacationrentalcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.vacationrentalcalendar.data.database.AppDatabase
import com.example.vacationrentalcalendar.data.repository.BookingRepository
import com.example.vacationrentalcalendar.ui.calendar.CalendarScreen
import com.example.vacationrentalcalendar.ui.import.ImportScreen
import com.example.vacationrentalcalendar.ui.theme.VacationRentalCalendarTheme
import com.example.vacationrentalcalendar.viewmodel.CalendarViewModel
import com.example.vacationrentalcalendar.viewmodel.CalendarViewModelFactory
import com.example.vacationrentalcalendar.viewmodel.ImportViewModel
import com.example.vacationrentalcalendar.viewmodel.ImportViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: BookingRepository
    private lateinit var calendarViewModel: CalendarViewModel
    private lateinit var importViewModel: ImportViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar base de datos
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()

        // Inicializar repository
        repository = BookingRepository(database.bookingDao())

        // Inicializar ViewModels
        calendarViewModel = ViewModelProvider(
            this,
            CalendarViewModelFactory(repository)
        ).get(CalendarViewModel::class.java)

        importViewModel = ViewModelProvider(
            this,
            ImportViewModelFactory(repository)
        ).get(ImportViewModel::class.java)

        setContent {
            VacationRentalCalendarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainApp(calendarViewModel, importViewModel)
                }
            }
        }
    }
}

@Composable
fun MainApp(
    calendarViewModel: CalendarViewModel,
    importViewModel: ImportViewModel
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Calendar) }

    when (currentScreen) {
        Screen.Calendar -> {
            CalendarScreen(
                viewModel = calendarViewModel,
                onImportClick = { currentScreen = Screen.Import }
            )
        }
        Screen.Import -> {
            ImportScreen(
                viewModel = importViewModel,
                onBackClick = { currentScreen = Screen.Calendar }
            )
        }
    }
}

sealed class Screen {
    object Calendar : Screen()
    object Import : Screen()
}
