package com.imedisync.isyncwave.model

enum class ApiResponseCode(val data:Int) {
    SUCCESS(200),
    CREATED(201),
    BAD_REQUEST(400),
    VALIDATION_EROR(422),
    UNKNOWN_ERROR(9001);

    companion object {
        fun dataOf(data: Int, defaultValue: ApiResponseCode = UNKNOWN_ERROR) = values().firstOrNull { it.data == data } ?: defaultValue
    }
}