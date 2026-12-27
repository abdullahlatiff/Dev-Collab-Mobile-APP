// Fills the row of screenshots on the project page.
package com.devcollab.app.ui.project

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.devcollab.app.databinding.ItemImageBinding
import com.devcollab.app.models.FileInfo
import com.devcollab.app.network.ApiClient

class ImageAdapter : ListAdapter<FileInfo, ImageAdapter.ImageHolder>(ImageDiff) {

    class ImageHolder(val binding: ItemImageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ImageHolder(ItemImageBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ImageHolder, position: Int) {
        holder.binding.imageView.load(ApiClient.imageUrl(getItem(position).fileId))
    }

    object ImageDiff : DiffUtil.ItemCallback<FileInfo>() {
        override fun areItemsTheSame(old: FileInfo, new: FileInfo) = old.fileId == new.fileId
        override fun areContentsTheSame(old: FileInfo, new: FileInfo) = old == new
    }
}
