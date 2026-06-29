package com.imedisync.isyncwave.model.room

import androidx.room.*
import lombok.Data
import lombok.EqualsAndHashCode
import java.util.UUID

@Data
@EqualsAndHashCode(callSuper = false)
@Entity(tableName = "edfFile", foreignKeys = [
    ForeignKey(entity = RoomBaseModel::class,
        parentColumns = ["num"],
        childColumns = ["measureId"],
        onDelete = ForeignKey.CASCADE)
], indices = [
    Index("measureId")
])
class EdfFileModel(
    @PrimaryKey(autoGenerate = true) var edfId: Long?,
    @ColumnInfo(name = "measureId") var measureId: Long? = 0,
    @ColumnInfo(name = "date") var date: String? = null,
    @ColumnInfo(name = "fileName") var fileName: String? = null,
    @ColumnInfo(name = "chartType") var chartType: String? = null,
    @ColumnInfo(name = "ecTimeStampTime") var ecTimeStampTime: String? = null,
    @ColumnInfo(name = "eoTimeStampTime") var eoTimeStampTime: String? = null,
    @ColumnInfo(name = "mDoctorID") var mDoctorID: String? = null,
    @ColumnInfo(name = "mPatientID") var mPatientID: String? = null,
    @ColumnInfo(name = "mUploadType") var mUploadType: String? = null,

    @ColumnInfo(name = "mPatientFirstName") var mPatientFirstName: String? = null,
    @ColumnInfo(name = "mPatientLastName") var mPatientLastName: String? = null,
    @ColumnInfo(name = "noiseFilter") var noiseFilter: String,

    @ColumnInfo(name = "mChartNumber") var mChartNumber: String? = null,
    @ColumnInfo(name = "packageIds") var packageIds: String? = null,
    @ColumnInfo(name = "secretKey") var secretKey: String? = null,
    @ColumnInfo(name = "isUpLoad") var response: Int = 0,
    @ColumnInfo(name = "measurePair") var measurePair: String? = UUID.randomUUID().toString(),
)
{
    constructor(): this(null,null,"", "","","","","","","","","","", "","","",0,"")
}