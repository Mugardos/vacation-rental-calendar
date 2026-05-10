package com.example.vacationrentalcalendar.data.parser

import com.example.vacationrentalcalendar.model.Booking
import com.example.vacationrentalcalendar.model.BookingStatus
import java.io.InputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BookingImporter {

    /**
     * Importa reservas desde un archivo CSV de Booking
     * Formato esperado:
     * Reservation ID,Name,Email,Check-in,Check-out,Status,Notes
     */
    fun importFromCSV(inputStream: InputStream): List<Booking> {
        val bookings = mutableListOf<Booking>()
        val lines = inputStream.bufferedReader().readLines()

        if (lines.isEmpty()) return bookings

        // Saltar encabezado
        for (i in 1 until lines.size) {
            try {
                val booking = parseCSVLine(lines[i])
                if (booking != null) {
                    bookings.add(booking)
                }
            } catch (e: Exception) {
                println("Error al parsear línea ${i + 1}: ${e.message}")
            }
        }

        return bookings
    }

    /**
     * Importa reservas desde un archivo ICS (iCalendar)
     */
    fun importFromICS(inputStream: InputStream): List<Booking> {
        val bookings = mutableListOf<Booking>()
        val content = inputStream.bufferedReader().readText()
        val events = content.split("BEGIN:VEVENT")

        for (eventText in events) {
            if (eventText.contains("END:VEVENT")) {
                try {
                    val booking = parseICSEvent(eventText)
                    if (booking != null) {
                        bookings.add(booking)
                    }
                } catch (e: Exception) {
                    println("Error al parsear evento ICS: ${e.message}")
                }
            }
        }

        return bookings
    }

    /**
     * Parsea una línea CSV
     */
    private fun parseCSVLine(line: String): Booking? {
        val parts = parseCSVRow(line)
        if (parts.size < 6) return null

        return try {
            val guestName = parts[1].trim()
            val checkIn = parseDate(parts[3].trim())
            val checkOut = parseDate(parts[4].trim())
            val status = parseBookingStatus(parts[5].trim())
            val notes = if (parts.size > 6) parts[6].trim() else ""

            if (guestName.isNotEmpty() && checkIn != null && checkOut != null) {
                Booking(
                    guestName = guestName,
                    startDate = checkIn,
                    endDate = checkOut,
                    status = status,
                    notes = notes
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parsea un evento ICS
     */
    private fun parseICSEvent(eventText: String): Booking? {
        return try {
            var guestName = "Reserva"
            var checkIn: LocalDate? = null
            var checkOut: LocalDate? = null
            var status = BookingStatus.BOOKED
            var notes = ""

            // Extraer datos del evento
            eventText.lines().forEach { line ->
                when {
                    line.startsWith("SUMMARY:") -> {
                        guestName = line.substringAfter("SUMMARY:").trim()
                    }
                    line.startsWith("DTSTART") -> {
                        checkIn = extractDateFromICS(line)
                    }
                    line.startsWith("DTEND") -> {
                        checkOut = extractDateFromICS(line)
                    }
                    line.startsWith("DESCRIPTION:") -> {
                        notes = line.substringAfter("DESCRIPTION:").trim()
                    }
                    line.startsWith("STATUS:") -> {
                        status = parseICSStatus(line.substringAfter("STATUS:").trim())
                    }
                }
            }

            if (checkIn != null && checkOut != null) {
                Booking(
                    guestName = guestName,
                    startDate = checkIn!!,
                    endDate = checkOut!!,
                    status = status,
                    notes = notes
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parsea CSV considerando comillas
     */
    private fun parseCSVRow(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString())
        return result
    }

    /**
     * Extrae fecha en formato ICS (YYYYMMDD o YYYYMMDDTHHMMSS)
     */
    private fun extractDateFromICS(line: String): LocalDate? {
        return try {
            val dateStr = line.substringAfterLast(":")
                .substring(0, 8)
            LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyyMMdd"))
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parsea una fecha en múltiples formatos comunes
     */
    private fun parseDate(dateStr: String): LocalDate? {
        val formatters = listOf(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("yyyyMMdd")
        )

        for (formatter in formatters) {
            return try {
                LocalDate.parse(dateStr, formatter)
            } catch (e: Exception) {
                continue
            }
        }
        return null
    }

    /**
     * Mapea estado de Booking a BookingStatus
     */
    private fun parseBookingStatus(status: String): BookingStatus {
        return when (status.lowercase()) {
            "confirmed" -> BookingStatus.BOOKED
            "booked" -> BookingStatus.BOOKED
            "pending" -> BookingStatus.PENDING
            "cancelled" -> BookingStatus.AVAILABLE
            "maintenance" -> BookingStatus.MAINTENANCE
            else -> BookingStatus.BOOKED
        }
    }

    /**
     * Parsea estado de ICS
     */
    private fun parseICSStatus(status: String): BookingStatus {
        return when (status.uppercase()) {
            "CONFIRMED" -> BookingStatus.BOOKED
            "TENTATIVE" -> BookingStatus.PENDING
            "CANCELLED" -> BookingStatus.AVAILABLE
            else -> BookingStatus.BOOKED
        }
    }
}
