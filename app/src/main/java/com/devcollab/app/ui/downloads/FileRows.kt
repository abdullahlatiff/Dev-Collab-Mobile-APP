// The list of files on the project page and on posts: one row for each file.
package com.devcollab.app.ui.downloads

import android.text.format.Formatter
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemDownloadBinding
import com.devcollab.app.models.FileInfo

// A locked file shows only its name and size. Tapping any other file calls onClick
fun showFileRows(box: LinearLayout, files: List<FileInfo>, onClick: (FileInfo) -> Unit) {
    box.isVisible = files.isNotEmpty()
    // Post cards are used again for other posts, so remove the old rows first
    box.removeAllViews()
    for (file in files) {
        val row = ItemDownloadBinding.inflate(LayoutInflater.from(box.context), box, true).root
        val size = Formatter.formatShortFileSize(box.context, file.size)
        row.text = box.context.getString(R.string.two_parts, file.name, size)
        if (file.fileId != null) {
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_download, 0, 0, 0)
            row.setOnClickListener { onClick(file) }
        }
    }
}
