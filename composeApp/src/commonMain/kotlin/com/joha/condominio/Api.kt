package com.joha.condominio

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.post
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

expect val apiBaseUrl: String

private val http = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

@Serializable
data class AuthRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(
    val full_name: String,
    val email: String,
    val apartment: String,
    val password: String,
)

@Serializable
data class Resident(
    val id: Int,
    val full_name: String,
    val email: String,
    val apartment: String,
    val role: String = "resident",
    val has_profile_photo: Boolean = false,
)

@Serializable
data class AuthResponse(val access_token: String, val resident: Resident)

@Serializable
data class Notice(
    val id: Int,
    val title: String,
    val body: String,
    val created_at: String,
    val has_photo: Boolean = false,
)

@Serializable
data class PushTokenRequest(val token: String, val platform: String)

@Serializable
data class PushConfig(val available: Boolean)

@Serializable
data class Payment(
    val id: Int,
    val period: String,
    val amount_cents: Int,
    val currency: String,
    val method: String,
    val status: String,
    val receipt_code: String? = null,
    val checkout_url: String? = null,
    val resident_name: String? = null,
    val apartment: String? = null,
)

@Serializable
data class PaymentConfig(
    val currency: String,
    val fee_configured: Boolean,
    val fee_cents: Int? = null,
    val card_enabled: Boolean,
    val transfer_enabled: Boolean,
)

@Serializable
data class AdminDashboard(
    val period: String,
    val collected_cents: Int,
    val payments_count: Int,
    val residents_owing: Int,
    val owing_residents: List<OwingResident> = emptyList(),
    val pending_payment_records: List<PendingPayment> = emptyList(),
    val open_issues: Int,
    val pending_payments: Int,
    val currency: String,
)

@Serializable
data class OwingResident(val id: Int, val full_name: String, val apartment: String)

@Serializable
data class PendingPayment(
    val id: Int,
    val resident_id: Int,
    val full_name: String,
    val apartment: String,
    val period: String,
    val amount_cents: Int,
    val currency: String,
    val method: String,
    val status: String,
)

@Serializable
data class MaintenanceStatus(
    val period: String,
    val due_date: String,
    val days_remaining: Int,
    val reminder_due: Boolean,
    val paid: Boolean,
)

@Serializable
data class Visit(
    val id: Int,
    val resident_id: Int,
    val visitor_name: String,
    val scheduled_at: String,
    val vehicle_plate: String? = null,
    val parking_space: String? = null,
    val status: String,
    val checked_in_at: String? = null,
    val checked_out_at: String? = null,
    val resident_name: String? = null,
    val apartment: String? = null,
)

@Serializable
data class Issue(
    val id: Int,
    val resident_id: Int,
    val title: String,
    val details: String,
    val status: String,
    val has_photo: Boolean,
    val resident_name: String? = null,
    val apartment: String? = null,
)

@Serializable
data class Package(
    val id: Int,
    val resident_id: Int,
    val resident_name: String,
    val apartment: String,
    val description: String,
    val status: String,
    val has_photo: Boolean,
    val created_at: String = "",
    val notified_residents: Int? = null,
)

@Serializable
data class FeatureNotice(
    val id: Int,
    val title: String,
    val body: String,
    val created_at: String,
    val has_photo: Boolean = false,
)

@Serializable
data class AppNotification(
    val id: Int,
    val title: String,
    val body: String,
    val created_at: String,
    val read_at: String? = null,
)

@Serializable
data class RentalListing(
    val id: Int,
    val owner_id: Int,
    val owner_name: String,
    val apartment: String,
    val title: String,
    val description: String,
    val monthly_price_cents: Int,
    val has_photo: Boolean,
    val status: String,
    val created_at: String,
)

@Serializable
data class RentalChat(
    val id: Int,
    val listing_id: Int,
    val listing_title: String,
    val other_name: String? = null,
    val last_message: String? = null,
    val last_message_at: String? = null,
)

@Serializable
data class CommunityChat(
    val id: Int,
    val resident_id: Int,
    val kind: String,
    val resident_name: String,
    val resident_apartment: String,
    val created_at: String,
    val updated_at: String,
    val security_id: Int? = null,
    val security_name: String? = null,
    val delivery_person_name: String? = null,
    val delivery_company: String? = null,
    val tower: String? = null,
    val floor: String? = null,
    val status: String = "open",
    val last_message: String? = null,
    val last_message_at: String? = null,
)

@Serializable
data class ChatMessage(
    val id: Int,
    val chat_id: Int,
    val sender_id: Int,
    val sender_name: String,
    val body: String,
    val created_at: String,
)

class CondoApi {
    suspend fun login(email: String, password: String): AuthResponse =
        post("/auth/login", AuthRequest(email, password))

    suspend fun register(
        name: String,
        email: String,
        apartment: String,
        password: String,
    ): AuthResponse = post(
        "/auth/register",
        RegisterRequest(name, email, apartment, password),
    )

    suspend fun notices(token: String): List<Notice> {
        val response = http.get("$apiBaseUrl/notices") { bearerAuth(token) }
        if (!response.status.isSuccess()) error(response.bodyAsText())
        return response.body()
    }

    suspend fun pushConfig(token: String): PushConfig = get("/push/config", token)

    suspend fun paymentConfig(token: String): PaymentConfig = get("/payments/config", token)

    suspend fun maintenanceStatus(token: String): MaintenanceStatus =
        get("/payments/maintenance-status", token)

    suspend fun payments(token: String): List<Payment> = get("/payments", token)

    suspend fun adminPayments(token: String): List<Payment> = get("/admin/payments", token)

    suspend fun adminDashboard(token: String): AdminDashboard = get("/admin/dashboard", token)

    suspend fun adminResidents(token: String): List<Resident> = get("/admin/residents", token)

    suspend fun updateResidentRole(token: String, residentId: Int, role: String): Resident =
        patch("/admin/residents/$residentId/role", ResidentRoleRequest(role), token)

    suspend fun updateProfile(token: String, fullName: String): Resident =
        patch("/me/profile", ProfileRequest(fullName), token)

    suspend fun uploadProfilePhoto(token: String, photo: ByteArray, photoType: String) {
        uploadPhoto("/me/photo", token, photo, photoType, "profile-photo")
    }

    suspend fun deleteProfilePhoto(token: String) {
        val response = http.delete("$apiBaseUrl/me/photo") { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
    }

    suspend fun profilePhoto(token: String): ByteArray = getBytes("/me/photo", token)

    suspend fun createPayment(token: String, period: String, method: String): Payment =
        post("/payments", PaymentRequest(period, method), token)

    suspend fun confirmTransfer(token: String, paymentId: Int): Payment =
        post("/admin/payments/$paymentId/confirm", EmptyRequest, token)

    suspend fun visits(token: String): List<Visit> = get("/visits", token)

    suspend fun guardVisits(token: String): List<Visit> = get("/guard/visits/today", token)

    suspend fun guardVisitHistory(token: String): List<Visit> = get("/guard/visits/history", token)

    suspend fun createVisit(
        token: String,
        visitor: String,
        scheduledAt: String,
        plate: String,
        parkingSpace: String?,
    ): Visit = post(
        "/visits",
        VisitRequest(visitor, scheduledAt, plate.ifBlank { null }, parkingSpace?.trim()?.takeIf { plate.isNotBlank() && it.isNotEmpty() }),
        token,
    )

    suspend fun updateVisit(token: String, visitId: Int, action: String): Visit =
        post("/guard/visits/$visitId/$action", EmptyRequest, token)

    suspend fun issues(token: String): List<Issue> = get("/issues", token)

    suspend fun adminIssues(token: String): List<Issue> = get("/admin/issues", token)

    suspend fun issuePhoto(token: String, issueId: Int): ByteArray = getBytes("/issues/$issueId/photo", token)

    suspend fun packagePhoto(token: String, packageId: Int): ByteArray = getBytes("/packages/$packageId/photo", token)

    suspend fun createIssue(
        token: String,
        title: String,
        details: String,
        photo: ByteArray?,
        photoType: String?,
    ) {
        val response = http.submitFormWithBinaryData(
            url = "$apiBaseUrl/issues",
            formData = formData {
                append("title", title)
                append("details", details)
                if (photo != null && photoType != null) {
                    append("photo", photo, Headers.build {
                        append(HttpHeaders.ContentType, photoType)
                        append(HttpHeaders.ContentDisposition, "filename=\"report-photo\"")
                    })
                }
            },
        ) { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
    }

    suspend fun updateIssue(token: String, issueId: Int, status: String): Issue =
        patch("/admin/issues/$issueId", IssueStatusRequest(status), token)

    suspend fun createNotice(
        token: String,
        title: String,
        body: String,
        photo: ByteArray?,
        photoType: String?,
    ): FeatureNotice {
        val fields = formData {
            append("title", title)
            append("body", body)
            if (photo != null && photoType != null) {
                append("photo", photo, Headers.build {
                    append(HttpHeaders.ContentType, photoType)
                    append(HttpHeaders.ContentDisposition, "filename=\"notice-photo\"")
                })
            }
        }
        val response = http.submitFormWithBinaryData(
            url = "$apiBaseUrl/admin/notices",
            formData = fields,
        ) { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
        return response.body()
    }

    suspend fun noticePhoto(token: String, noticeId: Int): ByteArray = getBytes("/notices/$noticeId/photo", token)

    suspend fun rentals(token: String): List<RentalListing> = get("/rentals", token)

    suspend fun rentalPhoto(token: String, listingId: Int): ByteArray = getBytes("/rentals/$listingId/photo", token)

    suspend fun createRental(
        token: String,
        title: String,
        description: String,
        monthlyPrice: String,
        photo: ByteArray?,
        photoType: String?,
    ): RentalListing {
        val formData = formData {
            append("title", title)
            append("description", description)
            append("monthly_price", monthlyPrice)
            if (photo != null && photoType != null) {
                append("photo", photo, Headers.build {
                    append(HttpHeaders.ContentType, photoType)
                    append(HttpHeaders.ContentDisposition, "filename=\"rental-photo\"")
                })
            }
        }
        val response = http.submitFormWithBinaryData(
            url = "$apiBaseUrl/rentals",
            formData = formData,
        ) { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
        return response.body()
    }

    suspend fun startRentalChat(token: String, listingId: Int): ChatSession =
        post("/rentals/$listingId/chat", EmptyRequest, token)

    suspend fun rentalChats(token: String): List<RentalChat> = get("/chats", token)

    suspend fun chatMessages(token: String, chatId: Int): List<ChatMessage> =
        get("/chats/$chatId/messages", token)

    suspend fun sendChatMessage(token: String, chatId: Int, body: String): ChatMessage =
        post("/chats/$chatId/messages", ChatMessageRequest(body), token)

    suspend fun communityChats(token: String): List<CommunityChat> = get("/support/chats", token)

    suspend fun createCommunityChat(
        token: String,
        kind: String,
        message: String,
        deliveryPersonName: String? = null,
        deliveryCompany: String? = null,
        tower: String? = null,
        floor: String? = null,
    ): CommunityChat = post(
        "/support/chats",
        CommunityChatRequest(kind, message, deliveryPersonName, deliveryCompany, tower, floor),
        token,
    )

    suspend fun communityChatMessages(token: String, chatId: Int): List<ChatMessage> =
        get("/support/chats/$chatId/messages", token)

    suspend fun sendCommunityChatMessage(token: String, chatId: Int, body: String): ChatMessage =
        post("/support/chats/$chatId/messages", ChatMessageRequest(body), token)

    suspend fun packages(token: String): List<Package> = get("/packages", token)

    suspend fun staffPackages(token: String): List<Package> = get("/staff/packages", token)

    suspend fun notifications(token: String): List<AppNotification> = get("/notifications", token)

    suspend fun markNotificationRead(token: String, notificationId: Int) {
        val response = http.post("$apiBaseUrl/notifications/$notificationId/read") {
            bearerAuth(token)
        }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
    }

    suspend fun markPackageReceived(token: String, packageId: Int): Package =
        post("/packages/$packageId/received", EmptyRequest, token)

    suspend fun registerPackage(
        token: String,
        apartment: String,
        description: String,
        photo: ByteArray?,
        photoType: String?,
    ): Package {
        val response = http.submitFormWithBinaryData(
            url = "$apiBaseUrl/staff/packages",
            formData = formData {
                append("apartment", apartment)
                append("description", description)
                if (photo != null && photoType != null) {
                    append("photo", photo, Headers.build {
                        append(HttpHeaders.ContentType, photoType)
                        append(HttpHeaders.ContentDisposition, "filename=\"package-photo\"")
                    })
                }
            },
        ) { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
        return response.body()
    }

    suspend fun registerPushToken(authToken: String, deviceToken: String, platform: String) {
        val response = http.post("$apiBaseUrl/push-tokens") {
            bearerAuth(authToken)
            contentType(ContentType.Application.Json)
            setBody(PushTokenRequest(deviceToken, platform))
        }
        if (!response.status.isSuccess()) {
            throw IllegalStateException(response.bodyAsText().take(240))
        }
    }

    private suspend fun uploadPhoto(path: String, token: String, photo: ByteArray, photoType: String, filename: String) {
        val response = http.submitFormWithBinaryData(
            url = "$apiBaseUrl$path",
            formData = formData {
                append("photo", photo, Headers.build {
                    append(HttpHeaders.ContentType, photoType)
                    append(HttpHeaders.ContentDisposition, "filename=\"$filename\"")
                })
            },
        ) { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
    }

    private suspend fun getBytes(path: String, token: String): ByteArray {
        val response = http.get("$apiBaseUrl$path") { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
        return response.body()
    }

    suspend fun unregisterPushToken(authToken: String, deviceToken: String, platform: String) {
        val response = http.delete("$apiBaseUrl/push-tokens") {
            bearerAuth(authToken)
            contentType(ContentType.Application.Json)
            setBody(PushTokenRequest(deviceToken, platform))
        }
        if (!response.status.isSuccess()) {
            throw IllegalStateException(response.bodyAsText().take(240))
        }
    }

    private suspend inline fun <reified TResponse : Any, reified TPayload : Any> post(
        path: String,
        payload: TPayload,
        token: String? = null,
    ): TResponse {
        val response = http.post("$apiBaseUrl$path") {
            if (token != null) bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
        if (!response.status.isSuccess()) {
            val detail = response.bodyAsText().take(240)
            throw IllegalStateException(detail.ifBlank { "Error de conexión (${response.status.value})" })
        }
        return response.body()
    }

    private suspend inline fun <reified TResponse : Any> get(path: String, token: String): TResponse {
        val response = http.get("$apiBaseUrl$path") { bearerAuth(token) }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
        return response.body()
    }

    private suspend inline fun <reified TResponse : Any, reified TPayload : Any> patch(
        path: String,
        payload: TPayload,
        token: String,
    ): TResponse {
        val response = http.patch("$apiBaseUrl$path") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
        if (!response.status.isSuccess()) throw IllegalStateException(response.bodyAsText().take(240))
        return response.body()
    }
}

@Serializable
private data class PaymentRequest(val period: String, val method: String)

@Serializable
private data class VisitRequest(
    val visitor_name: String,
    val scheduled_at: String,
    val vehicle_plate: String?,
    val parking_space: String?,
)

@Serializable
private data class IssueStatusRequest(val status: String)

@Serializable
private data class ResidentRoleRequest(val role: String)

@Serializable
private data class ProfileRequest(val full_name: String)

@Serializable
private data class ChatMessageRequest(val body: String)

@Serializable
private data class CommunityChatRequest(
    val kind: String,
    val message: String,
    val delivery_person_name: String?,
    val delivery_company: String?,
    val tower: String?,
    val floor: String?,
)

@Serializable
data class ChatSession(val id: Int, val listing_id: Int, val owner_id: Int, val renter_id: Int)

@Serializable
private data object EmptyRequest
