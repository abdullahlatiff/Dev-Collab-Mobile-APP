// Helpers for the panels that slide up from the bottom, and Android's date and time dialogs.
package com.devcollab.app.utils

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.time.LocalDate
import java.time.LocalTime

// Opens a panel at full height instead of half
fun openFullHeight(sheet: BottomSheetDialogFragment) {
    val dialog = sheet.dialog as BottomSheetDialog
    dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
}

// Shows a calendar and gives back the chosen day
fun pickDate(context: Context, start: LocalDate, onChosen: (LocalDate) -> Unit) {
    // Android counts the months from 0, LocalDate from 1
    DatePickerDialog(context, { _, year, month, day ->
        onChosen(LocalDate.of(year, month + 1, day))
    }, start.year, start.monthValue - 1, start.dayOfMonth).show()
}

// Shows a clock and gives back the chosen time
fun pickTime(context: Context, start: LocalTime, onChosen: (LocalTime) -> Unit) {
    val is24Hour = DateFormat.is24HourFormat(context)
    TimePickerDialog(context, { _, hour, minute ->
        onChosen(LocalTime.of(hour, minute))
    }, start.hour, start.minute, is24Hour).show()
}
