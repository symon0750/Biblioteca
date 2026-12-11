package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    StudyRoomEntity::class,
    ReservationEntity::class,
    BlockedSlotEntity::class,
    ReservationHistoryEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class LibraryDatabase : RoomDatabase() {
  abstract fun studyRoomDao(): StudyRoomDao

  abstract fun reservationDao(): ReservationDao

  abstract fun blockedSlotDao(): BlockedSlotDao

  abstract fun reservationHistoryDao(): ReservationHistoryDao

  companion object {
    const val DATABASE_NAME = "biblioteca_reservas.db"

    val defaultRooms: List<StudyRoomEntity> =
      listOf(
        StudyRoomEntity(id = 1, name = "Sala 01"),
        StudyRoomEntity(id = 2, name = "Sala 02"),
        StudyRoomEntity(id = 3, name = "Sala 03"),
        StudyRoomEntity(id = 4, name = "Sala 04"),
        StudyRoomEntity(id = 5, name = "Sala 05"),
      )

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE blocked_slots ADD COLUMN status TEXT NOT NULL DEFAULT 'OCCUPIED'"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reservation_history` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `roomName` TEXT NOT NULL,
              `reservationDateIso` TEXT NOT NULL,
              `startHour` INTEGER NOT NULL,
              `endHour` INTEGER NOT NULL,
              `previousStartHour` INTEGER,
              `previousEndHour` INTEGER,
              `operationType` TEXT NOT NULL,
              `occurredAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    fun create(context: Context): LibraryDatabase =
      Room.databaseBuilder(
          context.applicationContext,
          LibraryDatabase::class.java,
          DATABASE_NAME,
        )
        .addMigrations(MIGRATION_1_2)
        .build()

    fun createInMemory(context: Context): LibraryDatabase =
      Room.inMemoryDatabaseBuilder(
          context.applicationContext,
          LibraryDatabase::class.java,
        )
        .allowMainThreadQueries()
        .build()
  }
}
