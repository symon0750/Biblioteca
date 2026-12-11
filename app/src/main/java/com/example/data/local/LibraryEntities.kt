package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "study_rooms")
data class StudyRoomEntity(
  @PrimaryKey val id: Int,
  val name: String,
)

@Entity(
  tableName = "reservations",
  indices = [
    Index(value = ["roomId", "dateIso", "startHour"], unique = true),
  ],
)
data class ReservationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val roomId: Int,
  val roomName: String,
  val dateIso: String,
  val startHour: Int,
  val endHour: Int,
  val reminderSent: Boolean = false,
  val notificationId: Int = 0,
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
)

@Entity(
  tableName = "blocked_slots",
  primaryKeys = ["roomId", "dateIso", "startHour"],
)
data class BlockedSlotEntity(
  val roomId: Int,
  val dateIso: String,
  val startHour: Int,
  val reason: String = "Ocupada",
  val status: String = "OCCUPIED",
)

@Entity(tableName = "reservation_history")
data class ReservationHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val roomName: String,
  val reservationDateIso: String,
  val startHour: Int,
  val endHour: Int,
  val previousStartHour: Int? = null,
  val previousEndHour: Int? = null,
  val operationType: String,
  val occurredAtMillis: Long,
)
