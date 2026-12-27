// Groups of chips the person can choose from. Used by the Explore filters, the wizard and the workspace.
package com.devcollab.app.utils

import android.view.LayoutInflater
import android.view.View
import com.devcollab.app.databinding.ItemFilterChipBinding
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

// Adds one selectable chip for each value
fun fillChoices(group: ChipGroup, values: List<String>, selected: List<String>) {
    group.removeAllViews()
    for (value in values) {
        val text = if (value == "transfer") saleLabel(value) else label(value)
        addChoice(group, value, text, value in selected)
    }
}

// Adds one chip. The text is for the person, the value for the server
fun addChoice(group: ChipGroup, value: String, text: String, isSelected: Boolean) {
    val inflater = LayoutInflater.from(group.context)
    val chip = ItemFilterChipBinding.inflate(inflater, group, false).root
    chip.id = View.generateViewId()
    chip.text = text
    chip.tag = value
    chip.isChecked = isSelected
    group.addView(chip)
}

// The server's words for the chosen chips
fun chosenValues(group: ChipGroup): List<String> {
    val values = mutableListOf<String>()
    for (chipId in group.checkedChipIds) {
        values.add(group.findViewById<Chip>(chipId).tag as String)
    }
    return values
}
