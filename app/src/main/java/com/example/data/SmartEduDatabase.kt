package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        StudentRecordEntity::class,
        TeacherRecordEntity::class,
        SchoolClassEntity::class,
        SchoolSettingsEntity::class,
        AttendanceEntity::class,
        HomeworkEntity::class,
        HomeworkCompletionEntity::class,
        MarkEntity::class,
        TimetableEntity::class,
        AnnouncementEntity::class,
        OnlineClassEntity::class,
        FeeVoucherEntity::class,
        PaymentProofEntity::class,
        NotificationEntity::class,
        TransportBusEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class SmartEduDatabase : RoomDatabase() {
    abstract fun smartEduDao(): SmartEduDao

    companion object {
        @Volatile
        private var instance: SmartEduDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `teacher_records` (
                        `teacherId` TEXT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `assignedClass` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `isDemo` INTEGER NOT NULL,
                        PRIMARY KEY(`teacherId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `school_classes` (
                        `className` TEXT NOT NULL,
                        `section` TEXT NOT NULL,
                        `homeroomTeacher` TEXT NOT NULL,
                        `room` TEXT NOT NULL,
                        `isDemo` INTEGER NOT NULL,
                        PRIMARY KEY(`className`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `school_settings` (
                        `id` INTEGER NOT NULL,
                        `schoolName` TEXT NOT NULL,
                        `logoPath` TEXT NOT NULL,
                        `themePreset` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE `payment_proofs` ADD COLUMN `reviewReason` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `payment_proofs` ADD COLUMN `reviewedAt` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SmartEduDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartEduDatabase::class.java,
                    "smart_edu_phase1.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
