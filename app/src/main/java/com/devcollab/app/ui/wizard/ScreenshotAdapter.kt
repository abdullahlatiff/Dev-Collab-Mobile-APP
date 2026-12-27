// Fills the row of uploaded screenshots in step 3, each with a remove button.
package com.devcollab.app.ui.wizard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.devcollab.app.databinding.ItemPhotoBinding
import com.devcollab.app.models.FileInfo
import com.devcollab.app.network.ApiClient
import com.devcollab.app.ui.project.ImageAdapter

class ScreenshotAdapter(private val onRemoveClick: (FileInfo) -> Unit) :
    ListAdapter<FileInfo, ScreenshotAdapter.ScreenshotHolder>(ImageAdapter.ImageDiff) {

    class ScreenshotHolder(val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScreenshotHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ScreenshotHolder(ItemPhotoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ScreenshotHolder, position: Int) {
        val image = getItem(position)
        holder.binding.imageView.load(ApiClient.imageUrl(image.fileId))
        holder.binding.removeButton.setOnClickListener { onRemoveClick(image) }
    }
}
