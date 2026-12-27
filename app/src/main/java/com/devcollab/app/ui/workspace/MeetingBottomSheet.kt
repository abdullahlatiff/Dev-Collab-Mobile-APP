// The panel to plan a meeting. It shares MeetingsViewModel with MeetingsFragment.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.SheetMeetingBinding
import com.devcollab.app.models.MeetingForm
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.addChoice
import com.devcollab.app.utils.chosenValues
import com.devcollab.app.utils.clockTime
import com.devcollab.app.utils.dayAndMonth
import com.devcollab.app.utils.openFullHeight
import com.devcollab.app.utils.openLink
import com.devcollab.app.utils.pickDate
import com.devcollab.app.utils.pickTime
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class MeetingBottomSheet : BottomSheetDialogFragment() {

    private var _binding: SheetMeetingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MeetingsViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetMeetingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        openFullHeight(this)
        val form = viewModel.form
        binding.linkInput.setText(form.meetUrl)
        binding.titleInput.setText(form.title)
        binding.agendaInput.setText(form.agenda)
        for (minutes in MeetingForm.DURATIONS) {
            val text = getString(R.string.minutes, minutes)
            addChoice(binding.durationGroup, minutes.toString(), text, minutes == form.durationMins)
        }
        showDateAndTime()

        // Google makes the meeting. The person copies its link and comes back
        binding.createLinkButton.setOnClickListener {
            openLink(requireContext(), "https://meet.google.com/new")
        }
        binding.dateButton.setOnClickListener { openDatePicker() }
        binding.timeButton.setOnClickListener { openTimePicker() }
        binding.saveButton.setOnClickListener { onSaveClicked() }
        viewModel.saveState.observe(viewLifecycleOwner) { state -> showSaveState(state) }
    }

    private fun openDatePicker() {
        pickDate(requireContext(), viewModel.form.date ?: LocalDate.now()) { date ->
            viewModel.form = viewModel.form.copy(date = date)
            showDateAndTime()
        }
    }

    private fun openTimePicker() {
        pickTime(requireContext(), viewModel.form.time ?: LocalTime.now()) { time ->
            viewModel.form = viewModel.form.copy(time = time)
            showDateAndTime()
        }
    }

    private fun showDateAndTime() {
        val date = viewModel.form.date
        val time = viewModel.form.time
        binding.dateButton.text = if (date == null) getString(R.string.choose_date) else dayAndMonth(date.toString())
        binding.timeButton.text = if (time == null) getString(R.string.choose_time) else clockTime(time)
    }

    // Copies the fields into the ViewModel, where they survive a rotation
    private fun readInputs() {
        viewModel.form = viewModel.form.copy(
            title = binding.titleInput.text.toString().trim(),
            agenda = binding.agendaInput.text.toString().trim(),
            meetUrl = binding.linkInput.text.toString().trim(),
            durationMins = chosenValues(binding.durationGroup).first().toInt()
        )
    }

    private fun onSaveClicked() {
        readInputs()
        val form = viewModel.form
        val isLinkOk = MeetingForm.isMeetLinkOk(form.meetUrl)
        val isTitleOk = form.title.length >= 2
        val startsAt = form.startsAt(ZoneId.systemDefault())

        binding.linkLayout.error = if (isLinkOk) null else getString(R.string.error_meet_link)
        binding.titleLayout.error = if (isTitleOk) null else getString(R.string.error_title)
        showTextOrHide(binding.errorText, if (startsAt == null) getString(R.string.error_date_time) else "")
        if (isLinkOk && isTitleOk && startsAt != null) viewModel.saveMeeting(startsAt)
    }

    private fun showSaveState(state: UiState<Unit>?) {
        binding.saveButton.isEnabled = state !is UiState.Loading
        showTextOrHide(binding.errorText, if (state is UiState.Error) state.message else "")
        if (state is UiState.Success) dismiss()
    }

    override fun onPause() {
        super.onPause()
        readInputs()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
