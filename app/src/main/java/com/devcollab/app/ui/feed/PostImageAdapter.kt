// Fills the pictures of one post, in a grid of two columns.
// One picture is as wide as the card. Two or four pictures stand in pairs.
package com.devcollab.app.ui.feed

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemPostImageBinding
import com.devcollab.app.network.ApiClient
import com.devcollab.app.utils.showPicture

class PostImageAdapter : RecyclerView.Adapter<PostImageAdapter.ImageHolder>() {

    class ImageHolder(val binding: ItemPostImageBinding) : RecyclerView.ViewHolder(binding.root)

    private var imageIds = listOf<String>()

    // Tells the grid how many of its two columns a picture takes
    val spans = object : GridLayoutManager.SpanSizeLookup() {
        override fun getSpanSize(position: Int): Int = if (isWide(position)) 2 else 1
    }

    // This is not a ListAdapter, because that changes the list a moment later. A post card that is
    // used again would then show the pictures of the old post first, and change its height
    @SuppressLint("NotifyDataSetChanged")
    fun show(newImageIds: List<String>) {
        // After a like the pictures are the same, so they don't have to load again
        if (newImageIds == imageIds) return
        imageIds = newImageIds
        notifyDataSetChanged()
    }

    // The last picture is wide when it has no neighbour: 1 of 1, or 3 of 3
    private fun isWide(position: Int): Boolean {
        return position == imageIds.size - 1 && imageIds.size % 2 == 1
    }

    override fun getItemCount(): Int = imageIds.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ImageHolder(ItemPostImageBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ImageHolder, position: Int) {
        val picture = holder.binding.root
        val context = picture.context
        val url = ApiClient.imageUrl(imageIds[position]) ?: return
        val heightId = if (isWide(position)) R.dimen.post_picture_wide else R.dimen.post_picture_half
        picture.layoutParams.height = context.resources.getDimensionPixelSize(heightId)
        picture.load(url)
        // The card shows only the middle of a tall picture. A tap shows all of it
        picture.setOnClickListener { showPicture(context, url, context.getString(R.string.post_picture)) }
    }
}
