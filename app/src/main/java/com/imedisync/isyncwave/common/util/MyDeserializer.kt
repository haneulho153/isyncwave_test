package com.imedisync.isyncwave.common.util

import com.google.gson.*
import java.lang.reflect.Type

class MyDeserializer<T> : JsonDeserializer<T> {
    @Throws(JsonParseException::class)
    override fun deserialize(je: JsonElement, type: Type, jdc: JsonDeserializationContext): T {
        val content: JsonElement = je.asJsonObject

        // Deserialize it. You use a new instance of Gson to avoid infinite recursion
        // to this deserializer
        return Gson().fromJson(content, type)
    }
}