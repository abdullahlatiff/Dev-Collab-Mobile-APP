// The logged-in part of the app: toolbar, bottom bar, and the current screen between them.
// The screens are Fragments, listed in navigation/nav_main.xml.
package com.devcollab.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.ActivityMainBinding
import com.devcollab.app.models.Badges
import com.devcollab.app.network.OfflineState
import com.devcollab.app.ui.auth.AuthActivity
import com.devcollab.app.ui.downloads.DownloadViewModel
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showMessage

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private val viewModel: MainViewModel by viewModels()
    private val downloadViewModel: DownloadViewModel by viewModels()

    // Android's "Save as" screen. The person chooses the folder, so the app needs no permission
    private val saveAs = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { place -> downloadViewModel.save(place) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpNavigation()
        binding.toolbar.setOnMenuItemClickListener { item -> onMenuItemClicked(item) }

        viewModel.loggedOut.observe(this) { loggedOut ->
            if (loggedOut) openAuth()
        }
        viewModel.user.observe(this) { user ->
            // The server checks this too, so hiding the item is only for tidiness
            binding.toolbar.menu.findItem(R.id.action_admin).isVisible = user?.role == "admin"
        }
        viewModel.badges.observe(this) { badges -> showBadges(badges) }
        OfflineState.isOffline.observe(this) { isOffline ->
            binding.offlineText.isVisible = isOffline
            viewModel.onConnectionChanged(isOffline)
        }
        observeDownloads()
    }

    // Every screen can start a download, so this is done here, in one place
    private fun observeDownloads() {
        downloadViewModel.nameToSave.observe(this) { name ->
            if (name != null) {
                downloadViewModel.onPlaceAsked()
                saveAs.launch(name)
            }
        }
        downloadViewModel.message.observe(this) { message ->
            if (message != null) {
                showMessage(this, message)
                downloadViewModel.onMessageShown()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.startPolling()
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopPolling()
    }

    // Connects the toolbar and bottom bar to the screens
    private fun setUpNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        navController = navHost.navController

        // The bottom bar screens show no back arrow. All other screens do.
        val topScreens = AppBarConfiguration(binding.bottomNav.menu)
        binding.toolbar.setupWithNavController(navController, topScreens)
        binding.bottomNav.setupWithNavController(navController)
        binding.bottomNav.setOnItemSelectedListener { item -> onTabClicked(item) }

        // These screens need the space for the keyboard
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val screensWithoutBar = listOf(
                R.id.newPostFragment, R.id.postDetailFragment, R.id.wizardFragment, R.id.chatFragment,
                R.id.checkoutFragment, R.id.editProfileFragment, R.id.assistantFragment
            )
            binding.bottomNav.isVisible = destination.id !in screensWithoutBar
        }

        // Tapping the tab that is already open goes back to its first screen
        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }
    }

    // "New" isn't a tab: it opens the wizard on top of the current screen
    private fun onTabClicked(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_new_project) {
            navController.navigate(R.id.wizardFragment)
            return false
        }
        NavigationUI.onNavDestinationSelected(item, navController)
        // Always true, so the tab lights up even when it reopens a screen on top of its first one.
        // Tapping it again then goes to its first screen (see setOnItemReselectedListener)
        return true
    }

    // Returns true when the tap was handled
    private fun onMenuItemClicked(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_search -> openExplore()
            R.id.action_assistant -> openAssistant()
            R.id.action_notifications -> openScreen(R.id.notificationsFragment)
            R.id.action_profile -> openMyProfile()
            R.id.action_people -> openScreen(R.id.peopleFragment)
            R.id.action_requests -> openScreen(R.id.requestsFragment)
            R.id.action_orders -> openScreen(R.id.ordersFragment)
            R.id.action_settings -> openScreen(R.id.settingsFragment)
            R.id.action_admin -> openScreen(R.id.adminFragment)
            R.id.action_logout -> viewModel.logout()
            else -> return false
        }
        return true
    }

    // Does nothing if the screen is already open. Otherwise it would open twice
    private fun openScreen(screenId: Int) {
        if (navController.currentDestination?.id != screenId) navController.navigate(screenId)
    }

    // A dot on the bell, a number at Chats, and a number in the account menu
    private fun showBadges(badges: Badges) {
        val bell = binding.toolbar.menu.findItem(R.id.action_notifications)
        bell.setIcon(if (badges.notifications > 0) R.drawable.ic_bell_dot else R.drawable.ic_bell)

        val chatBadge = binding.bottomNav.getOrCreateBadge(R.id.chatsFragment)
        chatBadge.number = badges.messages
        chatBadge.isVisible = badges.messages > 0

        val requests = binding.toolbar.menu.findItem(R.id.action_requests)
        requests.title = if (badges.requests > 0) {
            getString(R.string.requests_number, badges.requests)
        } else {
            getString(R.string.nav_requests)
        }

        val admin = binding.toolbar.menu.findItem(R.id.action_admin)
        admin.title = if (badges.reports > 0) {
            getString(R.string.admin_number, badges.reports)
        } else {
            getString(R.string.nav_admin)
        }
    }

    // A tab remembers the screens opened in it, so also go back to its first screen
    private fun openExplore() {
        binding.bottomNav.selectedItemId = R.id.exploreFragment
        navController.popBackStack(R.id.exploreFragment, false)
    }

    // Tells the AI which project is open, so "this project" makes sense
    private fun openAssistant() {
        if (navController.currentDestination?.id == R.id.assistantFragment) return
        val projectId = navController.currentBackStackEntry?.arguments?.getString("projectId")
        val page = if (projectId.isNullOrEmpty()) "" else "/projects/$projectId"
        navController.navigate(R.id.assistantFragment, argument("page", page))
    }

    private fun openMyProfile() {
        val user = viewModel.user.value
        if (user == null) {
            // Not loaded yet, for example because the server was off
            Toast.makeText(this, R.string.still_loading, Toast.LENGTH_SHORT).show()
            viewModel.loadUser()
        } else if (openUsername() != user.username) {
            navController.navigate(R.id.profileFragment, argument("username", user.username))
        }
    }

    // The person whose profile is open now, or null on any other screen
    private fun openUsername(): String? {
        return navController.currentBackStackEntry?.arguments?.getString("username")
    }

    private fun openAuth() {
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
