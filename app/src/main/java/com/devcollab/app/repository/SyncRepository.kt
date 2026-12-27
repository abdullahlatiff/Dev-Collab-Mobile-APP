// Copies the main lists from the server into SQLite, also for screens that aren't open yet.
// The other repositories save what they load, so this class only has to ask for everything once.
package com.devcollab.app.repository

import com.devcollab.app.models.ProjectFilter

class SyncRepository {

    // Runs when the app opens and when the connection comes back. Errors are ignored: next time it tries again
    suspend fun copyFromServer() {
        val posts = PostRepository()
        for (tab in listOf("for-you", "following", "saved")) {
            posts.getPosts(tab, null, null)
        }

        val myProjects = MyProjectRepository()
        for (tab in listOf("published", "drafts", "collaborating", "purchased", "trash")) {
            myProjects.getMyProjects(tab)
        }

        ProjectRepository().getProjects(ProjectFilter(), 1)
        UserRepository().getPeople("", null, false, 1)
        ChatRepository().getConversations()
        NotificationRepository().getNotifications(false, 1)

        val requests = JoinRequestRepository()
        requests.getRequests("incoming")
        requests.getRequests("outgoing")

        val orders = OrderRepository()
        orders.getOrders("buyer")
        orders.getOrders("seller")
    }
}
