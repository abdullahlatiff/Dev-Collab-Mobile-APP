// Fills the list of project files in step 3, each with a remove button.
package com.devcollab.app.ui.wizard

import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.databinding.ItemFileBinding
import com.devcollab.app.models.FileInfo
import com.devcollab.app.ui.project.ImageAdapter

class FileAdapter(private val onRemoveClick: (FileInfo) -> Unit) :
    ListAdapter<FileInfo, FileAdapter.FileHolder>(ImageAdapter.ImageDiff) {

    class FileHolder(val binding: ItemFileBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileHolder {
        val inflater = LayoutInflater.from(parent.context)
        return FileHolder(ItemFileBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: FileHolder, position: Int) {
        val file = getItem(position)
        holder.binding.nameText.text = file.name
        holder.binding.sizeText.text = Formatter.formatShortFileSize(holder.itemView.context, file.size)
        holder.binding.removeButton.setOnClickListener { onRemoveClick(file) }
    }
}
