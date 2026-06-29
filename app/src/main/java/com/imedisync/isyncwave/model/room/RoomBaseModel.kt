package com.imedisync.isyncwave.model.room

import androidx.room.*
import androidx.room.OnConflictStrategy.REPLACE
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
@Entity(tableName = "eegData")
class RoomBaseModel(@PrimaryKey(autoGenerate = true) var num: Long?,
                    @ColumnInfo(name = "date") var date: String? = null,
                    @ColumnInfo(name = "fileNamePPG") var fileNamePPG: String? = null,
                    @ColumnInfo(name = "fileNameEC") var fileNameEC: String? = null,
                    @ColumnInfo(name = "fileNameEO") var fileNameEO: String? = null,
                    @ColumnInfo(name = "ecTimeStampTime") var ecTimeStampTime: String? = null,
                    @ColumnInfo(name = "eoTimeStampTime") var eoTimeStampTime: String? = null,
                    @ColumnInfo(name = "mDoctorID") var mDoctorID: String? = null,
                    @ColumnInfo(name = "mPatientID") var mPatientID: String? = null,
                    @ColumnInfo(name = "mUploadType") var mUploadType: String? = null,

                    @ColumnInfo(name = "mPatientFirstName") var mPatientFirstName: String? = null,
                    @ColumnInfo(name = "mPatientLastName") var mPatientLastName: String? = null,

                    @ColumnInfo(name = "mChartNumber") var mChartNumber: String? = null,
                    @ColumnInfo(name = "packageIds") var packageIds: String? = null,
//                    @ColumnInfo(name = "secretKey") var secretKey: String? = null
)
{
    constructor(): this(null,"", "","","","","","","","","","", "","")

//    constructor(): this(null,"", "","","","","","","","","","","")
}