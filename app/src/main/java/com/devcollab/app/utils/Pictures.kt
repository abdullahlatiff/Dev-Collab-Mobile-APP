// Shows avatars and covers. When there is no picture, the person's initials or a
// coloured gradient show instead, in the same colours as the website.
package com.devcollab.app.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.ImageView
import coil3.load
import coil3.request.transformations
import coil3.transform.CircleCropTransformation
import com.devcollab.app.databinding.ViewAvatarBinding
import com.devcollab.app.network.ApiClient

private val GRADIENTS = listOf(
    listOf("#3B64A8", "#4B3F8F"),
    listOf("#1F7A72", "#1D4F6E"),
    listOf("#B5482A", "#7A2C46"),
    listOf("#6D4FA8", "#8A3A78"),
    listOf("#93641D", "#8A3B22"),
    listOf("#3A7A4C", "#1F5F63"),
    listOf("#A0416A", "#6A3A86"),
    listOf("#4D6080", "#35506A")
)

// The initials are drawn first and the photo on top, so they show while it loads
fun showAvatar(avatar: ViewAvatarBinding, name: String, username: String, imageId: String?) {
    avatar.initialsText.text = initials(name)
    val circle = gradientFor(username)
    circle.shape = GradientDrawable.OVAL
    avatar.initialsText.background = circle

    // A null address clears the photo of the previous list item
    avatar.photoView.load(ApiClient.imageUrl(imageId)) {
        transformations(CircleCropTransformation())
    }
}

fun showCover(view: ImageView, title: String, imageId: String?) {
    view.background = gradientFor(title)
    view.load(ApiClient.imageUrl(imageId))
}

// Shows one picture on the whole screen. A tap closes it
fun showPicture(context: Context, url: String, name: String) {
    val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar)
    val picture = ImageView(context)
    picture.contentDescription = name
    picture.load(url)
    picture.setOnClickListener { dialog.dismiss() }
    dialog.setContentView(picture)
    dialog.show()
}

// The same text always gives the same gradient
private fun gradientFor(text: String): GradientDrawable {
    val colors = GRADIENTS[gradientIndex(text)]
    return GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.parseColor(colors[0]), Color.parseColor(colors[1]))
    )
}

// hashCode() turns text into a number with the same formula as the website (h * 31 + letter).
// floorMod then gives 0 to 7, also when that number is negative.
fun gradientIndex(text: String): Int {
    return Math.floorMod(text.hashCode(), GRADIENTS.size)
}
