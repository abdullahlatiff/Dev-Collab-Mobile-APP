// Small helpers used by several screens.
package com.devcollab.app.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ViewStateBinding
import com.devcollab.app.models.UiState
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

// Shows exactly one of the three: loading circle, content, or error with Retry
fun showState(stateView: ViewStateBinding, content: View, state: UiState<*>) {
    stateView.progressBar.isVisible = state is UiState.Loading
    stateView.errorGroup.isVisible = state is UiState.Error
    content.isVisible = state is UiState.Success
    if (state is UiState.Error) {
        stateView.errorText.text = state.message
    }
}

// Follows an arrow (action) of the navigation file. Does nothing if the open screen has no such arrow:
// when two buttons are touched at once, the first has already changed the screen, and navigate() would crash
fun navigateSafely(fragment: Fragment, actionId: Int) {
    val navController = fragment.findNavController()
    if (navController.currentDestination?.getAction(actionId) != null) navController.navigate(actionId)
}

// Runs loadMore each time the list is scrolled to its end
fun onEndReached(list: RecyclerView, loadMore: () -> Unit) {
    list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            // 1 means "down": false when there is nothing left below
            if (dy > 0 && !recyclerView.canScrollVertically(1)) {
                loadMore()
            }
        }
    })
}

// Runs loadOlder each time the list is scrolled to its top
fun onTopReached(list: RecyclerView, loadOlder: () -> Unit) {
    list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            // -1 means "up": false when there is nothing left above
            if (dy < 0 && !recyclerView.canScrollVertically(-1)) {
                loadOlder()
            }
        }
    })
}

// Fills a group with small labels. An empty list hides the group and its heading.
fun showChips(heading: View?, group: ChipGroup, texts: List<String>) {
    heading?.isVisible = texts.isNotEmpty()
    group.isVisible = texts.isNotEmpty()
    group.removeAllViews()
    for (text in texts) {
        val chip = Chip(group.context)
        chip.text = text
        chip.isClickable = false
        group.addView(chip)
    }
}

// Hides the view when there is nothing to show
fun showTextOrHide(view: TextView, text: String) {
    view.text = text
    view.isVisible = text.isNotEmpty()
}

// Writes the status in its own colour on a light tint of the same colour
fun showStatus(view: TextView, status: String) {
    val colorId = when (status) {
        "in-progress" -> R.color.status_in_progress
        "abandoned" -> R.color.status_abandoned
        "completed" -> R.color.status_completed
        else -> R.color.status_idea
    }
    val color = ContextCompat.getColor(view.context, colorId)
    view.text = label(status)
    view.setTextColor(color)
    view.setBackgroundResource(R.drawable.bg_badge)
    // 33 of 255 is 13% opacity. mutate() stops the tint from changing other badges
    view.background.mutate().setTint(color)
    view.background.alpha = 33
}

// A short text at the bottom of the screen that disappears by itself
fun showMessage(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

// Opens a web address in the browser
fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.no_browser, Toast.LENGTH_SHORT).show()
    }
}

// Packs one value for the next screen, which reads it with requireArguments()
fun argument(name: String, value: String): Bundle {
    val bundle = Bundle()
    bundle.putString(name, value)
    return bundle
}
