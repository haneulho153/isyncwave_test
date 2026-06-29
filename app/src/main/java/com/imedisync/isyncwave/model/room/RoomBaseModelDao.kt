package com.imedisync.isyncwave.model.room

import android.content.Context
import androidx.room.*
import androidx.room.OnConflictStrategy.REPLACE
import lombok.Data
import lombok.EqualsAndHashCode

@Dao
interface RoomBaseModelDao {
    @Query("SELECT * FROM eegData")
    fun getAll(): List<RoomBaseModel>

    @Insert(onConflict = REPLACE)
    fun insert(cat: RoomBaseModel):Long

    @Query("DELETE from eegData")
    fun deleteAll()

    @Query("DELETE FROM eegData WHERE num = (:numData)")
    fun deletePosition(numData : Long)

    @Query(" delete from eegData WHERE date = :date")
    fun deleteDatePosition(date : String)
}
