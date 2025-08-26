package com.odevs.flowlio.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.odevs.flowlio.data.converter.CategoryTypeConverter
import com.odevs.flowlio.data.dao.CategoryDao
import com.odevs.flowlio.data.dao.TaskDao
import com.odevs.flowlio.data.dao.TransactionDao
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.TaskEntity
import com.odevs.flowlio.data.entity.TransactionEntity

@Database(
    entities = [
        TaskEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,   // ÚJ
    ],
    version = 3,                    // <-- verzió emelve
    exportSchema = true
)
@TypeConverters(CategoryTypeConverter::class) // enum konverter (CategoryType)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowlio_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3) // <-- mindkét migráció kötve
                    //.fallbackToDestructiveMigration() // csak fejlesztéshez! élesben NE
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

/**
 * v1 -> v2 migráció:
 * - tasks táblát újralétrehozzuk (attachmentUri nullable)
 * - categories tábla létrehozása
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 1) tasks táblát újralétrehozzuk a kívánt sémával
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tasks_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                hour INTEGER NOT NULL,
                text TEXT NOT NULL,
                emoji TEXT NOT NULL,
                attachmentUri TEXT,          -- most már NULL is lehet
                date TEXT NOT NULL,
                status TEXT NOT NULL,
                time TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            INSERT INTO tasks_new (id, hour, text, emoji, attachmentUri, date, status, time)
            SELECT id, hour, text, emoji, attachmentUri, date, status, time FROM tasks
        """.trimIndent())

        db.execSQL("DROP TABLE tasks")
        db.execSQL("ALTER TABLE tasks_new RENAME TO tasks")

        // 2) categories tábla létrehozása
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                type TEXT NOT NULL,   -- CategoryType enum String-ként (TypeConverter kezeli)
                icon TEXT NOT NULL
            )
        """.trimIndent())

        // (opcionális) seed adatok
        // db.execSQL("INSERT INTO categories (name, type, icon) VALUES ('Transportation','EXPENSE','transportation')")
        // db.execSQL("INSERT INTO categories (name, type, icon) VALUES ('Salary','INCOME','salary')")
    }
}

/**
 * v2 -> v3 migráció:
 * - transactions tábla létrehozása (összeg, dátum, kategória, típus, megjegyzés)
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                amount INTEGER NOT NULL,
                date TEXT NOT NULL,
                categoryId INTEGER NOT NULL,
                type TEXT NOT NULL,   -- CategoryType enum String-ként (TypeConverter kezeli)
                note TEXT,
                FOREIGN KEY(categoryId) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE NO ACTION
            )
        """.trimIndent())

        // Hasznos indexek
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transactions_date ON transactions(date)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transactions_categoryId ON transactions(categoryId)")
    }
}