package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.CoachingDao
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.BatchEntity
import com.example.data.local.entity.FeePaymentEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.TestEntity
import com.example.data.local.entity.TestFeePaymentEntity
import com.example.data.local.entity.TestMarkEntity

@Database(
    entities = [
        BatchEntity::class,
        StudentEntity::class,
        FeePaymentEntity::class,
        AttendanceEntity::class,
        TestEntity::class,
        TestMarkEntity::class,
        TestFeePaymentEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun coachingDao(): CoachingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tests ADD COLUMN testFee REAL NOT NULL DEFAULT 0.0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS test_fee_payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        testId INTEGER NOT NULL,
                        studentId INTEGER NOT NULL,
                        isPaid INTEGER NOT NULL,
                        paidDate TEXT NOT NULL,
                        FOREIGN KEY(testId) REFERENCES tests(id) ON DELETE CASCADE,
                        FOREIGN KEY(studentId) REFERENCES students(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_test_fee_payments_testId_studentId ON test_fee_payments(testId, studentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_test_fee_payments_studentId ON test_fee_payments(studentId)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gurudesk_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
