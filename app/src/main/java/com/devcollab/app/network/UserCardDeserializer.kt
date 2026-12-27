// The server sends a person either as a full object or as only an id ("owner": "64f...").
// Gson would crash on the second form, so this class handles both.
package com.devcollab.app.network

import com.devcollab.app.models.UserCard
import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

class UserCardDeserializer : JsonDeserializer<UserCard> {

    private val plainGson = Gson()

    override fun deserialize(json: JsonElement, type: Type, context: JsonDeserializationContext): UserCard {
        if (json.isJsonPrimitive) {
            // Only an id: the other fields keep their default values
            return UserCard(id = json.asString)
        }
        return plainGson.fromJson(json, UserCard::class.java)
    }
}
