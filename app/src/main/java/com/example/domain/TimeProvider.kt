package com.example.domain

import java.util.Calendar
import java.util.TimeZone

interface TimeProvider {
  val timeZone: TimeZone

  fun nowMillis(): Long

  fun today(): LibraryDate {
    val calendar =
      Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis() }
    return LibraryDate(
      year = calendar.get(Calendar.YEAR),
      month = calendar.get(Calendar.MONTH) + 1,
      dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
    )
  }
}

class SystemTimeProvider(
  override val timeZone: TimeZone = TimeZone.getDefault()
) : TimeProvider {
  override fun nowMillis(): Long = System.currentTimeMillis()
}

class FixedTimeProvider(
  private var fixedMillis: Long,
  override val timeZone: TimeZone = TimeZone.getDefault(),
) : TimeProvider {
  override fun nowMillis(): Long = fixedMillis

  fun setNowMillis(millis: Long) {
    fixedMillis = millis
  }

  fun setNow(date: LibraryDate, hour: Int, minute: Int = 0) {
    fixedMillis = date.toEpochMillis(hour, minute, timeZone)
  }
}
