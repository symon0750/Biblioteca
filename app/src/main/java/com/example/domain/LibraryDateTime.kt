package com.example.domain

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class LibraryDate(val year: Int, val month: Int, val dayOfMonth: Int) :
  Comparable<LibraryDate> {

  fun toIsoString(): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)

  fun toDisplayString(): String =
    String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month, year)

  fun toEpochMillis(
    hour: Int,
    minute: Int = 0,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Long {
    val calendar =
      Calendar.getInstance(timeZone).apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, dayOfMonth)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return calendar.timeInMillis
  }

  fun plusDays(days: Int, timeZone: TimeZone = TimeZone.getDefault()): LibraryDate {
    val calendar =
      Calendar.getInstance(timeZone).apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, dayOfMonth)
        add(Calendar.DAY_OF_MONTH, days)
      }
    return LibraryDate(
      year = calendar.get(Calendar.YEAR),
      month = calendar.get(Calendar.MONTH) + 1,
      dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
    )
  }

  override fun compareTo(other: LibraryDate): Int =
    toIsoString().compareTo(other.toIsoString())

  companion object {
    fun fromIsoString(iso: String): LibraryDate {
      val parts = iso.split("-")
      require(parts.size == 3) { "Formato de data ISO inválido: $iso" }
      return LibraryDate(
        year = parts[0].toInt(),
        month = parts[1].toInt(),
        dayOfMonth = parts[2].toInt(),
      )
    }

    fun fromUtcDatePickerMillis(utcMillis: Long): LibraryDate {
      val utcCalendar =
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
          timeInMillis = utcMillis
        }
      return LibraryDate(
        year = utcCalendar.get(Calendar.YEAR),
        month = utcCalendar.get(Calendar.MONTH) + 1,
        dayOfMonth = utcCalendar.get(Calendar.DAY_OF_MONTH),
      )
    }
  }
}

fun LibraryDate.toUtcDatePickerMillis(): Long {
  val utcCalendar =
    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, dayOfMonth)
    }
  return utcCalendar.timeInMillis
}
