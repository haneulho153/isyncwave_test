package com.imedisync.isyncwave.model.room

import android.content.Context
import androidx.room.*
import androidx.room.OnConflictStrategy.REPLACE
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import lombok.Data
import lombok.EqualsAndHashCode

//@Database(entities = [RoomBaseModel::class], version = 3) // before 22.10.05
@Database(entities = [RoomBaseModel::class, EdfFileModel::class], version = 6)
abstract class RoomBaseDB: RoomDatabase() {
    abstract fun roomBaseDBDao(): RoomBaseModelDao
    abstract fun edfFileDao(): EdfFileModelDao

    companion object{
        private var instance : RoomBaseDB? = null

        fun getInstance(context:Context): RoomBaseDB? {
            if (instance==null){
                synchronized(RoomBaseDB::class){
                    instance = Room.databaseBuilder(context.applicationContext,
                            RoomBaseDB::class.java, "eegData.db")
                            .fallbackToDestructiveMigration()
                            .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
                            .build()
                }
            }
            return instance
        }


        private val MIGRATION_4_5 = object : Migration(4, 5){
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE edfFile ADD COLUMN noiseFilter TEXT NOT NUlL DEFAULT ''")
                SharedPreferencesUtil.setMeasureType = false
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6){
            override fun migrate(database: SupportSQLiteDatabase) {
                // 0:업로드미완료 1:업로드완료 2:알 수 없음
                database.execSQL("ALTER TABLE edfFile ADD COLUMN isUpLoad INTEGER NOT NUlL DEFAULT 2")
                database.execSQL("ALTER TABLE edfFile ADD COLUMN measurePair TEXT DEFAULT ''")

                SharedPreferencesUtil.setMeasureType = false
            }
        }


        fun destroyInstance() {
            instance = null
        }

    }
}