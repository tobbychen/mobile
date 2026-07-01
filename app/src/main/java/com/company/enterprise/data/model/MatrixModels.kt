package com.company.enterprise.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserIdentifier(
    @Json(name = "type") val type: String = "m.id.user",
    @Json(name = "user") val user: String
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val type: String = "m.login.password",
    val identifier: UserIdentifier,
    val password: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "user_id") val userId: String,
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class EventId(@Json(name = "event_id") val id: String)

@JsonClass(generateAdapter = true)
data class MessageContent(
    val msgtype: MsgType,
    val body: String
)

enum class MsgType { TEXT, IMAGE, FILE, AUDIO, VIDEO }

// --- Sync Response (matches real Matrix /sync API) ---

@JsonClass(generateAdapter = true)
data class SyncResponse(
    @Json(name = "next_batch") val nextBatch: String,
    @Json(name = "rooms") val rooms: SyncRooms? = null
)

@JsonClass(generateAdapter = true)
data class SyncRooms(
    @Json(name = "join") val join: Map<String, JoinedRoom> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class JoinedRoom(
    @Json(name = "timeline") val timeline: RoomTimeline? = null,
    @Json(name = "state") val state: RoomState? = null
)

@JsonClass(generateAdapter = true)
data class RoomTimeline(
    val events: List<MessageEvent> = emptyList(),
    @Json(name = "prev_batch") val prevBatch: String? = null,
    val limited: Boolean = false
)

@JsonClass(generateAdapter = true)
data class RoomState(
    val events: List<StateEvent> = emptyList()
)

@JsonClass(generateAdapter = true)
data class StateEvent(
    val type: String = "",
    @Json(name = "state_key") val stateKey: String = "",
    val content: RoomNameContent? = null
)

@JsonClass(generateAdapter = true)
data class RoomNameContent(
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class MessageEvent(
    @Json(name = "event_id") val eventId: String,
    @Json(name = "type") val type: String = "",
    val sender: String = "",
    val content: MessageContent? = null,
    @Json(name = "origin_server_ts") val timestamp: Long = 0
)

@JsonClass(generateAdapter = true)
data class MessageList(
    val chunk: List<MessageEvent>,
    val start: String,
    val end: String
)

@JsonClass(generateAdapter = true)
data class RoomInfo(
    @Json(name = "room_id") val roomId: String,
    @Json(name = "canonical_alias") val canonicalAlias: String? = null,
    val name: String? = null,
    val topic: String? = null
)

@JsonClass(generateAdapter = true)
data class Contact(
    @Json(name = "user_id") val userId: String,
    @Json(name = "display_name") val displayName: String,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    val department: String? = null,
    @Json(name = "employee_id") val employeeId: String? = null,
    @Json(name = "job_title") val jobTitle: String? = null,
    val email: String? = null
)
