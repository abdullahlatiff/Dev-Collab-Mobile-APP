// Fills the row of chosen photos on the New post screen.
package com.devcollab.app.ui.newpost

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.devcollab.app.databinding.ItemPhotoBinding

class PhotoAdapter(private val onRemoveClick: (Uri) -> Unit) :
    ListAdapter<Uri, PhotoAdapter.PhotoHolder>(PhotoDiff) {

    class PhotoHolder(val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoHolder {
        val inflater = LayoutInflater.from(parent.context)
        return PhotoHolder(ItemPhotoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: PhotoHolder, position: Int) {
        val photo = getItem(position)
        holder.binding.imageView.load(photo)
        holder.binding.removeButton.setOnClickListener { onRemoveClick(photo) }
    }

    object PhotoDiff : DiffUtil.ItemCallback<Uri>() {
        override fun areItemsTheSame(old: Uri, new: Uri) = old == new
        override fun areContentsTheSame(old: Uri, new: Uri) = old == new
    }
}
