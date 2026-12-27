// Small helpers shared by the chat list, the open chat and the buttons that start a chat.
package com.devcollab.app.ui.chats

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.ViewAvatarBinding
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showMessage

// The other person's name, or the name of the group or project
fun chatName(context: Context, chat: Conversation): String {
    if (chat.type == "direct") return chat.other?.name ?: context.getString(R.string.deleted_user)
    if (chat.title.isNotEmpty()) return chat.title
    return chat.project?.title ?: context.getString(R.string.group)
}

fun showChatPicture(avatar: ViewAvatarBinding, chat: Conversation) {
    val name = chatName(avatar.root.context, chat)
    if (chat.type == "direct") {
        showAvatar(avatar, name, chat.other?.username ?: "", chat.other?.avatar)
    } else {
        // A project chat shows the project's cover. Groups have no picture
        showAvatar(avatar, name, name, chat.project?.cover)
    }
}

// Opens the chat as soon as the server has answered, or shows the error
fun openStartedChat(fragment: Fragment, viewModel: StartChatViewModel) {
    viewModel.state.observe(fragment.viewLifecycleOwner) { state ->
        if (state is UiState.Success) {
            viewModel.onResultShown()
            val navController = fragment.findNavController()
            // Back should go to the chat list, not to the New chat screen
            if (navController.currentDestination?.id == R.id.newChatFragment) {
                navController.popBackStack()
            }
            navController.navigate(R.id.chatFragment, argument("chatId", state.data))
        } else if (state is UiState.Error) {
            viewModel.onResultShown()
            showMessage(fragment.requireContext(), state.message)
        }
    }
}
