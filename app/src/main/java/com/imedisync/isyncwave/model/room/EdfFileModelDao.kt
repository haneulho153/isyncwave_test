package com.imedisync.isyncwave.model.room

import androidx.room.*
import androidx.room.OnConflictStrategy.REPLACE

@Dao
interface EdfFileModelDao {
    @Query("SELECT * FROM edfFile ORDER BY date DESC")
    fun getAll(): List<EdfFileModel>

    @Insert(onConflict = REPLACE)
    fun insert(cat: EdfFileModel)

    @Query("select * from edfFile WHERE measureId = :id")
    fun getMeasureList(id: Long): List<EdfFileModel>

    @Query("SELECT * FROM edfFile WHERE mPatientFirstName || mPatientLastName LIKE :search OR mPatientLastName || mPatientFirstName LIKE :search")
    fun getListLikeSearchName( search : String): List<EdfFileModel>

    @Query("SELECT * FROM edfFile WHERE mChartNumber LIKE :search")
    fun getListLikeSearchChartNumber( search : String): List<EdfFileModel>

    @Query("SELECT * FROM edfFile WHERE  edfId=:edfId")
    fun getEdfFileModel(edfId : Int): EdfFileModel

    @Query("SELECT * FROM edfFile WHERE fileName = :search or fileName=:search || '.edf'")
    fun getListSearchFileName(search : String): List<EdfFileModel>

//    @Query("SELECT * FROM edfFile WHERE DATA_FORMAT(date, '%y-%m-%d') = DATE_FORMAT(:search, '%y-%m-%d')")
//    fun getListLikeSearchDate( search : String)

    @Query("SELECT * FROM edfFile WHERE fileName LIKE :search")
    fun getListLikeSearchFileName( search : String): List<EdfFileModel>

//    @Query("SELECT * FROM edfFile WHERE DATA_FORMAT(date, '%y-%m-%d') = DATE_FORMAT(:search, '%y-%m-%d')")
//    fun getListLikeSearchDate( search : String)
    
    @Query("DELETE from edfFile")
    fun deleteAll()

    @Query("SELECT fileName FROM edfFile WHERE edfId = :numData")
    fun getFileName(numData : Long) : String

    @Query("delete FROM edfFile WHERE edfId = :numData")
    fun deletePosition(numData : Long)

    @Query("delete from edfFile WHERE date = :date")
    fun deleteDatePosition(date : String)

    @Query("UPDATE edfFile SET secretKey=:date WHERE fileName=:filename")
    fun upDateSecretKey(date : String, filename:String)

    @Query("UPDATE edfFile SET isUpLoad=:upload WHERE fileName=:filename")
    fun upDateUploadResponse(upload: Int, filename:String)

    @Query("UPDATE edfFile SET isUpLoad=:upload WHERE edfId=:edfId")
    fun upDateUploadResponse(upload: Int, edfId:Int)

}