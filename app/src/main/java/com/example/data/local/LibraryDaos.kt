package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRoomDao {
  @Query("SELECT * FROM study_rooms ORDER BY id ASC")
  fun observeRooms(): Flow<List<StudyRoomEntity>>

  @Query("SELECT * FROM study_rooms ORDER BY id ASC")
  suspend fun getRooms(): List<StudyRoomEntity>

  @Query("SELECT * FROM study_rooms WHERE id = :roomId LIMIT 1")
  suspend fun getRoomById(roomId: Int): StudyRoomEntity?

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(rooms: List<StudyRoomEntity>)
}

@Dao
interface ReservationDao {
  @Query("SELECT * FROM reservations ORDER BY dateIso ASC, startHour ASC, id ASC")
  fun observeAllReservations(): Flow<List<ReservationEntity>>

  @Query("SELECT * FROM reservations ORDER BY dateIso ASC, startHour ASC, id ASC")
  suspend fun getAllReservations(): List<ReservationEntity>

  @Query("SELECT * FROM reservations WHERE id = :reservationId LIMIT 1")
  suspend fun getById(reservationId: Long): ReservationEntity?

  @Query(
    "SELECT * FROM reservations WHERE roomId = :roomId AND dateIso = :dateIso AND startHour = :startHour LIMIT 1"
  )
  suspend fun findBySlot(roomId: Int, dateIso: String, startHour: Int): ReservationEntity?

  @Query("SELECT * FROM reservations WHERE roomId = :roomId AND dateIso = :dateIso")
  suspend fun getForRoomAndDate(roomId: Int, dateIso: String): List<ReservationEntity>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(reservation: ReservationEntity): Long

  @Update
  suspend fun update(reservation: ReservationEntity)

  @Query("DELETE FROM reservations WHERE id = :reservationId")
  suspend fun deleteById(reservationId: Long): Int

  @Query("UPDATE reservations SET reminderSent = :sent WHERE id = :reservationId")
  suspend fun updateReminderSent(reservationId: Long, sent: Boolean)
}

@Dao
interface BlockedSlotDao {
  @Query("SELECT * FROM blocked_slots")
  fun observeAllBlockedSlots(): Flow<List<BlockedSlotEntity>>

  @Query("SELECT * FROM blocked_slots WHERE roomId = :roomId AND dateIso = :dateIso")
  suspend fun getForRoomAndDate(roomId: Int, dateIso: String): List<BlockedSlotEntity>

  @Query(
    "SELECT * FROM blocked_slots WHERE roomId = :roomId AND dateIso = :dateIso AND startHour = :startHour LIMIT 1"
  )
  suspend fun findBlockedSlot(roomId: Int, dateIso: String, startHour: Int): BlockedSlotEntity?

  @Query("SELECT COUNT(*) FROM blocked_slots")
  suspend fun getCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(blockedSlot: BlockedSlotEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAllIgnore(blockedSlots: List<BlockedSlotEntity>)

  @Query(
    "DELETE FROM blocked_slots WHERE roomId = :roomId AND dateIso = :dateIso AND startHour = :startHour"
  )
  suspend fun deleteBlockedSlot(roomId: Int, dateIso: String, startHour: Int)
}

@Dao
interface ReservationHistoryDao {
  @Query("SELECT * FROM reservation_history ORDER BY occurredAtMillis DESC, id DESC")
  fun observeHistory(): Flow<List<ReservationHistoryEntity>>

  @Query("SELECT * FROM reservation_history ORDER BY occurredAtMillis DESC, id DESC")
  suspend fun getAllHistory(): List<ReservationHistoryEntity>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(entry: ReservationHistoryEntity): Long
}
