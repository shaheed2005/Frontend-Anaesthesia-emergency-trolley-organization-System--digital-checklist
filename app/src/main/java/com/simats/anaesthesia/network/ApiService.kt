package com.simats.anaesthesia.network

import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @POST("api/register")
    fun register(@Body request: RegisterRequest): Call<AuthResponse>

    @POST("api/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("forgot-password/send-password")
    fun forgotPassword(@Body request: ForgotPasswordRequest): Call<SimpleResponse>

    @PUT("api/users/{email}/approve")
    fun approveUser(@Path("email") email: String): Call<SimpleResponse>

    @PUT("api/users/{email}/reject")
    fun rejectUser(@Path("email") email: String): Call<SimpleResponse>

    @POST("api/trolleys/create")
    fun createTrolley(@Body request: CreateTrolleyRequest): Call<CreateTrolleyResponse>

    @GET("api/trolleys")
    fun getTrolleys(): Call<List<Trolley>>

    @POST("api/checklist/start")
    fun startChecklist(@Body request: StartChecklistRequest): Call<StartChecklistResponse>

    @PUT("api/checklist/submit")
    fun submitChecklist(@Body request: SubmitChecklistRequest): Call<SimpleResponse>

    @POST("api/checklist/item")
    fun addItemStatus(@Body request: AddItemStatusRequest): Call<SimpleResponse>

    @GET("api/checklist/session/{session_id}/items")
    fun getSessionItems(@Path("session_id") sessionId: Int): Call<List<SessionItem>>

    @POST("api/verify")
    fun verify(@Body request: VerifyRequest): Call<VerifyResponse>

    @POST("api/emergency-check")
    fun emergencyCheck(@Body request: EmergencyCheckRequest): Call<EmergencyCheckResponse>

    @GET("api/list-users")
    fun getUsers(): Call<List<UserResponse>>

    @GET("api/audit-logs")
    fun getAuditLogs(): Call<List<AuditLog>>

    @POST("api/profile/update")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<SimpleResponse>

    @Multipart
    @POST("api/profile/upload-image")
    fun uploadProfileImage(
        @Part("user_id") userId: okhttp3.RequestBody,
        @Part image: okhttp3.MultipartBody.Part
    ): Call<SimpleResponse>
}

// Request/Response Data Classes

data class UserResponse(
    val id: Int,
    val full_name: String,
    val email: String,
    val role: String,
    val status: String,
    @SerializedName("created_at", alternate = ["date_join", "date_joined", "member_since"]) val created_at: String
)

data class RegisterRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val confirm_password: String,
    val role: String,
    val admin_id: String? = null,
    val nurse_id: String? = null,
    val anaesthetist_id: String? = null,
    val hospital_code: String? = null,
    val admin_setup_code: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class AuthResponse(
    val message: String? = null,
    val error: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val user_id: Int? = null,
    val full_name: String? = null,
    val role: String? = null,
    @SerializedName("nurse_id", alternate = ["nurseId", "nurseid", "nurse id", "staff_id", "staffId", "emp_id", "employee_id"]) val nurse_id: String? = null,
    @SerializedName("anaesthetist_id", alternate = ["anaesthetistId", "anaesthetistid", "anaesthetist id"]) val anaesthetist_id: String? = null,
    @SerializedName("created_at", alternate = ["date_join", "date_joined", "member_since", "join_date"]) val created_at: String? = null,
    val hospital_name: String? = null,
    val error: String? = null
)

data class SimpleResponse(
    val status: Boolean? = null,
    val message: String? = null,
    val error: String? = null
)

data class CreateTrolleyRequest(
    val name: String,
    val location: String,
    val type: String,
    val created_by: Int
)

data class CreateTrolleyResponse(
    val message: String,
    val trolley_id: Int
)

data class Trolley(
    val id: Int,
    val name: String,
    val location: String,
    val type: String,
    val status: String,
    val created_by: Int?,
    val created_at: String,
    @SerializedName("last_session_id") val last_session_id: Int? = null
)

data class StartChecklistRequest(
    val trolley_id: Int,
    val nurse_id: Int
)

data class StartChecklistResponse(
    val message: String,
    val session_id: Int
)

data class SubmitChecklistRequest(
    val session_id: Int,
    val trolley_id: Int,
    val nurse_id: Int
)

data class AddItemStatusRequest(
    val session_id: Int,
    val item_id: Int? = null,
    val item_name: String,
    val condition_status: String,
    val expiry_date: String? = null,
    val remarks: String? = null
)

data class SessionItem(
    val id: Int,
    val item_id: Int?,
    val item_name: String,
    val condition_status: String,
    val expiry_date: String?,
    val remarks: String?
)

data class VerifyRequest(
    val session_id: Int,
    val anaesthetist_id: Int,
    val decision: String,
    val remarks: String?
)

data class VerifyResponse(
    val message: String,
    val decision: String
)

data class EmergencyCheckRequest(
    val trolley_id: Int,
    val anaesthetist_id: Int,
    val checks: List<EmergencyCheckItem>
)

data class EmergencyCheckItem(
    val item_name: String,
    val response: String // YES / NO
)

data class EmergencyCheckResponse(
    val message: String,
    val trolley_status: String
)

data class AuditLog(
    val id: Int,
    val user_id: Int,
    val action_description: String,
    val created_at: String
)

data class UpdateProfileRequest(
    val user_id: Int,
    val full_name: String,
    val email: String,
    val phone: String,
    val department: String,
    val staff_id: String? = null
)
