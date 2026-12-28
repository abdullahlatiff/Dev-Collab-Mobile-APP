// Notifications and AI answers carry paths of the website. This finds the screen of the app that shows the same.
package com.devcollab.app.utils

import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R

// The id of a screen in nav_main.xml, and the value it needs
data class AppScreen(val id: Int, val argumentName: String = "", val value: String = "")

// Opens the screen for a link: a path of the website, or a full address for the browser
fun openWebLink(fragment: Fragment, link: String) {
    if (link.startsWith("https://") || link.startsWith("http://")) {
        openLink(fragment.requireContext(), link)
        return
    }
    val screen = screenFor(link)
    if (screen == null) {
        showMessage(fragment.requireContext(), fragment.getString(R.string.screen_missing))
    } else {
        fragment.findNavController().navigate(screen.id, argument(screen.argumentName, screen.value))
    }
}

// "/projects/64f..." -> the project page. Returns null if the app has no such screen
fun screenFor(link: String): AppScreen? {
    // "/workspace/64f...?tab=meetings" -> "workspace", "64f..."
    val parts = link.substringBefore("?").trim('/').split("/")
    val last = parts.last()
    // A list such as "/orders" has only one part
    if (parts.size == 1) {
        return when (last) {
            "requests" -> AppScreen(R.id.requestsFragment)
            "orders" -> AppScreen(R.id.ordersFragment, "tab", if (link.endsWith("tab=sales")) "sales" else "purchases")
            "feed" -> AppScreen(R.id.homeFragment)
            "explore" -> AppScreen(R.id.exploreFragment)
            "people" -> AppScreen(R.id.peopleFragment)
            "my-projects" -> AppScreen(R.id.myProjectsFragment)
            "messages" -> AppScreen(R.id.chatsFragment)
            "notifications" -> AppScreen(R.id.notificationsFragment)
            "settings" -> AppScreen(R.id.settingsFragment)
            "admin" -> AppScreen(R.id.adminFragment)
            else -> null
        }
    }
    if (link == "/projects/new") return AppScreen(R.id.wizardFragment)
    return when (parts[0]) {
        "u" -> AppScreen(R.id.profileFragment, "username", last)
        "feed" -> AppScreen(R.id.postDetailFragment, "postId", last)
        "projects" -> AppScreen(R.id.projectDetailFragment, "projectId", last)
        "workspace" -> AppScreen(R.id.workspaceFragment, "projectId", last)
        "messages" -> AppScreen(R.id.chatFragment, "chatId", last)
        else -> null
    }
}
