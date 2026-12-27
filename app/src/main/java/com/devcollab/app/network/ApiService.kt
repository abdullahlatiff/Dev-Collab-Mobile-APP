// The list of server endpoints. Retrofit writes the code behind these functions.
// Paths have no leading "/", otherwise the "/api" part of the base URL is lost.
package com.devcollab.app.network

import com.devcollab.app.models.AccountDeletion
import com.devcollab.app.models.ActivityList
import com.devcollab.app.models.AdminNote
import com.devcollab.app.models.AdminOrder
import com.devcollab.app.models.AdminStats
import com.devcollab.app.models.AdminUser
import com.devcollab.app.models.AppNotification
import com.devcollab.app.models.AssistantReply
import com.devcollab.app.models.AssistantRequest
import com.devcollab.app.models.AuditEntry
import com.devcollab.app.models.Badges
import com.devcollab.app.models.BrowseMeta
import com.devcollab.app.models.CheckoutRequest
import com.devcollab.app.models.ColumnOrder
import com.devcollab.app.models.CommentList
import com.devcollab.app.models.CommentRequest
import com.devcollab.app.models.CommentResponse
import com.devcollab.app.models.ConversationList
import com.devcollab.app.models.ConversationResponse
import com.devcollab.app.models.JoinRequestAnswer
import com.devcollab.app.models.JoinRequestList
import com.devcollab.app.models.JoinRequestResponse
import com.devcollab.app.models.LikeResponse
import com.devcollab.app.models.LoginRequest
import com.devcollab.app.models.MediaResponse
import com.devcollab.app.models.MeetingList
import com.devcollab.app.models.MessagePage
import com.devcollab.app.models.NewDirectChat
import com.devcollab.app.models.NewGroup
import com.devcollab.app.models.NewJoinRequest
import com.devcollab.app.models.NewMeeting
import com.devcollab.app.models.NewMessage
import com.devcollab.app.models.NewReport
import com.devcollab.app.models.OkResponse
import com.devcollab.app.models.OrderList
import com.devcollab.app.models.OrderResponse
import com.devcollab.app.models.Paged
import com.devcollab.app.models.PasswordChange
import com.devcollab.app.models.PostPage
import com.devcollab.app.models.PostResponse
import com.devcollab.app.models.ProfileForm
import com.devcollab.app.models.ProfileResponse
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectChanges
import com.devcollab.app.models.ProjectForm
import com.devcollab.app.models.ProjectList
import com.devcollab.app.models.ProjectResponse
import com.devcollab.app.models.RefundRequest
import com.devcollab.app.models.RegisterRequest
import com.devcollab.app.models.Report
import com.devcollab.app.models.ReportAnswer
import com.devcollab.app.models.TaskList
import com.devcollab.app.models.TaskResponse
import com.devcollab.app.models.UserCard
import com.devcollab.app.models.UserChange
import com.devcollab.app.models.UserResponse
import com.devcollab.app.models.WorkspaceResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap
import retrofit2.http.Streaming
import retrofit2.http.Url

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): UserResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): UserResponse

    @POST("auth/logout")
    suspend fun logout(): OkResponse

    // Returns the logged-in user, or 401 if the session has ended
    @GET("auth/me")
    suspend fun getMe(): UserResponse

    // Explore. The map holds the search, sort and filters (see ProjectFilter)
    @GET("browse/projects")
    suspend fun getProjects(@QueryMap query: Map<String, String>): Paged<Project>

    // A plain array, not an object
    @GET("browse/trending")
    suspend fun getTrending(): List<Project>

    // Categories and technologies for the filter screen
    @GET("browse/meta")
    suspend fun getBrowseMeta(): BrowseMeta

    @GET("projects/{id}")
    suspend fun getProject(@Path("id") id: String): ProjectResponse

    // Retrofit leaves out any @Query that is null
    @GET("users")
    suspend fun getPeople(
        @Query("q") search: String?,
        @Query("kind") kind: String?,
        @Query("available") available: String?,
        @Query("page") page: Int
    ): Paged<UserCard>

    @GET("users/{username}")
    suspend fun getProfile(@Path("username") username: String): ProfileResponse

    // The feed. A cursor is the id of the last post we already have
    @GET("feed")
    suspend fun getPosts(
        @Query("tab") tab: String?,
        @Query("author") author: String?,
        @Query("cursor") cursor: String?
    ): PostPage

    @GET("feed/posts/{id}")
    suspend fun getPost(@Path("id") id: String): PostResponse

    // Multipart: a request that can carry files next to the text
    @Multipart
    @POST("feed/posts")
    suspend fun createPost(
        @Part("text") text: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): PostResponse

    @DELETE("feed/posts/{id}")
    suspend fun deletePost(@Path("id") id: String): OkResponse

    @POST("feed/posts/{id}/like")
    suspend fun like(@Path("id") id: String): LikeResponse

    @DELETE("feed/posts/{id}/like")
    suspend fun unlike(@Path("id") id: String): LikeResponse

    @POST("feed/posts/{id}/bookmark")
    suspend fun addBookmark(@Path("id") id: String)

    @DELETE("feed/posts/{id}/bookmark")
    suspend fun removeBookmark(@Path("id") id: String)

    @GET("feed/posts/{id}/comments")
    suspend fun getComments(@Path("id") postId: String): CommentList

    @POST("feed/posts/{id}/comments")
    suspend fun addComment(@Path("id") postId: String, @Body request: CommentRequest): CommentResponse

    @DELETE("feed/comments/{id}")
    suspend fun deleteComment(@Path("id") id: String): OkResponse

    // My projects
    @GET("projects/mine")
    suspend fun getMyProjects(@Query("tab") tab: String): ProjectList

    @POST("projects")
    suspend fun createProject(@Body form: ProjectForm): ProjectResponse

    // PATCH changes only the fields that are sent
    @PATCH("projects/{id}")
    suspend fun updateProject(@Path("id") id: String, @Body changes: ProjectChanges): ProjectResponse

    @POST("projects/{id}/publish")
    suspend fun publishProject(@Path("id") id: String): ProjectResponse

    // Moves the project to the trash
    @DELETE("projects/{id}")
    suspend fun deleteProject(@Path("id") id: String): OkResponse

    @POST("projects/{id}/restore")
    suspend fun restoreProject(@Path("id") id: String): ProjectResponse

    @DELETE("projects/{id}/permanent")
    suspend fun deleteProjectForever(@Path("id") id: String): OkResponse

    @Multipart
    @POST("projects/{id}/cover")
    suspend fun uploadCover(@Path("id") id: String, @Part cover: MultipartBody.Part): MediaResponse

    @Multipart
    @POST("projects/{id}/images")
    suspend fun uploadScreenshot(@Path("id") id: String, @Part image: MultipartBody.Part): MediaResponse

    @Multipart
    @POST("projects/{id}/files")
    suspend fun uploadProjectFile(@Path("id") id: String, @Part file: MultipartBody.Part): MediaResponse

    @DELETE("projects/{id}/images/{fileId}")
    suspend fun removeScreenshot(@Path("id") id: String, @Path("fileId") fileId: String): MediaResponse

    @DELETE("projects/{id}/files/{fileId}")
    suspend fun removeProjectFile(@Path("id") id: String, @Path("fileId") fileId: String): MediaResponse

    // Joining teams
    @GET("collab/requests")
    suspend fun getJoinRequests(@Query("box") box: String): JoinRequestList

    @POST("collab/requests")
    suspend fun sendJoinRequest(@Body request: NewJoinRequest): JoinRequestResponse

    @PATCH("collab/requests/{id}")
    suspend fun answerJoinRequest(@Path("id") id: String, @Body answer: JoinRequestAnswer): JoinRequestResponse

    // With my own id: leave the team
    @DELETE("collab/projects/{id}/members/{userId}")
    suspend fun removeMember(@Path("id") projectId: String, @Path("userId") userId: String): OkResponse

    // The workspace of a team
    @GET("workspace/{id}")
    suspend fun getWorkspace(@Path("id") projectId: String): WorkspaceResponse

    @GET("workspace/{id}/tasks")
    suspend fun getTasks(@Path("id") projectId: String): TaskList

    // The body is ready-made JSON, because it must contain the fields that are null
    @POST("workspace/{id}/tasks")
    suspend fun createTask(@Path("id") projectId: String, @Body task: RequestBody): TaskResponse

    @PATCH("workspace/{id}/tasks/{taskId}")
    suspend fun updateTask(
        @Path("id") projectId: String,
        @Path("taskId") taskId: String,
        @Body task: RequestBody
    ): TaskResponse

    @POST("workspace/{id}/tasks/reorder")
    suspend fun reorderTasks(@Path("id") projectId: String, @Body order: ColumnOrder): OkResponse

    @DELETE("workspace/{id}/tasks/{taskId}")
    suspend fun deleteTask(@Path("id") projectId: String, @Path("taskId") taskId: String): OkResponse

    @GET("workspace/{id}/meetings")
    suspend fun getMeetings(@Path("id") projectId: String): MeetingList

    // The answer isn't needed, because the list is loaded again
    @POST("workspace/{id}/meetings")
    suspend fun createMeeting(@Path("id") projectId: String, @Body meeting: NewMeeting)

    @DELETE("workspace/{id}/meetings/{meetingId}")
    suspend fun cancelMeeting(@Path("id") projectId: String, @Path("meetingId") meetingId: String): OkResponse

    @GET("workspace/{id}/activity")
    suspend fun getActivity(@Path("id") projectId: String): ActivityList

    // Chats
    @GET("chat/conversations")
    suspend fun getConversations(): ConversationList

    @GET("chat/conversations/{id}")
    suspend fun getConversation(@Path("id") id: String): ConversationResponse

    @POST("chat/conversations/direct")
    suspend fun openDirectChat(@Body chat: NewDirectChat): ConversationResponse

    @POST("chat/conversations/group")
    suspend fun createGroup(@Body group: NewGroup): ConversationResponse

    @POST("chat/conversations/{id}/leave")
    suspend fun leaveChat(@Path("id") id: String): OkResponse

    // Also marks the chat as read
    @GET("chat/conversations/{id}/messages")
    suspend fun getMessages(
        @Path("id") id: String,
        @Query("after") after: String?,
        @Query("before") before: String?
    ): MessagePage

    // The answer isn't needed, because the chat asks for new messages afterwards
    @POST("chat/conversations/{id}/messages")
    suspend fun sendMessage(@Path("id") id: String, @Body message: NewMessage)

    @Multipart
    @POST("chat/conversations/{id}/messages")
    suspend fun sendMessageWithFiles(
        @Path("id") id: String,
        @Part("text") text: RequestBody,
        @Part files: List<MultipartBody.Part>
    )

    // Notifications
    @GET("notifications")
    suspend fun getNotifications(@Query("unread") unread: String?, @Query("page") page: Int): Paged<AppNotification>

    @GET("notifications/badges")
    suspend fun getBadges(): Badges

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): OkResponse

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): OkResponse

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: String): OkResponse

    // Buying and refunds
    @POST("market/checkout")
    suspend fun checkout(@Body request: CheckoutRequest): OrderResponse

    @GET("market/orders")
    suspend fun getOrders(@Query("as") role: String): OrderList

    @POST("market/orders/{id}/refund")
    suspend fun refundOrder(@Path("id") id: String, @Body request: RefundRequest): OrderResponse

    // Files of projects, chats and posts. @Streaming: the bytes arrive little by little,
    // instead of being collected in the memory first. @Url: the address is given by the caller
    @Streaming
    @GET
    suspend fun download(@Url address: String): ResponseBody

    // Settings. The change of password also brings a new login cookie
    @PATCH("users/me")
    suspend fun updateProfile(@Body form: ProfileForm): UserResponse

    // kind is "avatar" or "cover"
    @Multipart
    @POST("users/me/{kind}")
    suspend fun uploadPicture(@Path("kind") kind: String, @Part photo: MultipartBody.Part): UserResponse

    @DELETE("users/me/{kind}")
    suspend fun removePicture(@Path("kind") kind: String): UserResponse

    @PATCH("auth/password")
    suspend fun changePassword(@Body change: PasswordChange): OkResponse

    // @DELETE can't send a body, so this one is written with @HTTP
    @HTTP(method = "DELETE", path = "auth/account", hasBody = true)
    suspend fun deleteAccount(@Body deletion: AccountDeletion): OkResponse

    // Follow and report. The answers only say that it worked, so they aren't needed
    @POST("users/{id}/follow")
    suspend fun follow(@Path("id") userId: String)

    @DELETE("users/{id}/follow")
    suspend fun unfollow(@Path("id") userId: String)

    @POST("reports")
    suspend fun sendReport(@Body report: NewReport)

    // Ask AI
    @POST("browse/assistant")
    suspend fun askAssistant(@Body request: AssistantRequest): AssistantReply

    // Admin. Functions without a return type: the list is loaded again, so the answer isn't needed
    @GET("admin/stats")
    suspend fun getAdminStats(): AdminStats

    @GET("admin/users")
    suspend fun getAdminUsers(@Query("q") search: String, @Query("page") page: Int): Paged<AdminUser>

    @PATCH("admin/users/{id}")
    suspend fun changeUser(@Path("id") id: String, @Body change: UserChange)

    @GET("admin/projects")
    suspend fun getAdminProjects(
        @Query("q") search: String,
        @Query("deleted") deleted: String?,
        @Query("page") page: Int
    ): Paged<Project>

    @HTTP(method = "DELETE", path = "admin/projects/{id}", hasBody = true)
    suspend fun removeProjectAsAdmin(@Path("id") id: String, @Body note: AdminNote)

    @POST("admin/projects/{id}/restore")
    suspend fun restoreProjectAsAdmin(@Path("id") id: String)

    @GET("admin/orders")
    suspend fun getAdminOrders(@Query("page") page: Int): Paged<AdminOrder>

    @POST("admin/orders/{id}/refund")
    suspend fun refundAsAdmin(@Path("id") id: String, @Body request: RefundRequest)

    @GET("admin/reports")
    suspend fun getReports(@Query("status") status: String, @Query("page") page: Int): Paged<Report>

    @PATCH("admin/reports/{id}")
    suspend fun answerReport(@Path("id") id: String, @Body answer: ReportAnswer)

    @GET("admin/audit")
    suspend fun getAuditLog(@Query("page") page: Int): Paged<AuditEntry>
}
