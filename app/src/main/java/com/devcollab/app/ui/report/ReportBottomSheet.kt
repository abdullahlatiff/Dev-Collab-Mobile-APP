// The panel to report a person, project, post or comment. All screens use this one.
package com.devcollab.app.ui.report

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.SheetReportBinding
import com.devcollab.app.models.NewReport
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.openFullHeight
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

// Opens the panel. type is "user", "project", "post" or "comment"
fun openReport(fragment: Fragment, type: String, id: String) {
    val values = Bundle()
    values.putString("type", type)
    values.putString("id", id)
    val sheet = ReportBottomSheet()
    sheet.arguments = values
    sheet.show(fragment.childFragmentManager, "report")
}

class ReportBottomSheet : BottomSheetDialogFragment() {

    private var _binding: SheetReportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        openFullHeight(this)
        binding.sendButton.setOnClickListener { onSendClicked() }
        viewModel.state.observe(viewLifecycleOwner) { state -> showSendState(state) }
    }

    private fun onSendClicked() {
        viewModel.send(
            NewReport(
                targetType = requireArguments().getString("type") ?: "",
                targetId = requireArguments().getString("id") ?: "",
                reason = chosenReason(),
                details = binding.detailsInput.text.toString().trim()
            )
        )
    }

    // The server's word for the chosen radio button
    private fun chosenReason(): String {
        return when (binding.reasonGroup.checkedRadioButtonId) {
            R.id.spamButton -> "spam"
            R.id.abuseButton -> "abuse"
            R.id.scamButton -> "scam"
            R.id.copyrightButton -> "copyright"
            R.id.inappropriateButton -> "inappropriate"
            else -> "other"
        }
    }

    private fun showSendState(state: UiState<Unit>) {
        binding.sendButton.isEnabled = state !is UiState.Loading
        showTextOrHide(binding.errorText, if (state is UiState.Error) state.message else "")
        if (state is UiState.Success) {
            showMessage(requireContext(), getString(R.string.report_sent))
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
