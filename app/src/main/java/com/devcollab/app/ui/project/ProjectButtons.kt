// The buttons on the project page. Which ones show depends on who is looking:
// the owner, a team member or a visitor.
package com.devcollab.app.ui.project

import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentProjectDetailBinding
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectAccess
import com.devcollab.app.ui.report.openReport
import com.devcollab.app.utils.argument
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProjectButtons(
    private val fragment: ProjectDetailFragment,
    private val binding: FragmentProjectDetailBinding,
    private val viewModel: ProjectDetailViewModel,
    private val projectId: String
) {

    fun setUp() {
        val navController = fragment.findNavController()
        binding.editButton.setOnClickListener {
            navController.navigate(R.id.wizardFragment, argument("projectId", projectId))
        }
        binding.workspaceButton.setOnClickListener {
            navController.navigate(R.id.workspaceFragment, argument("projectId", projectId))
        }
        binding.trashButton.setOnClickListener { askMoveToTrash() }
        binding.joinButton.setOnClickListener {
            viewModel.startJoinRequest()
            JoinRequestBottomSheet().show(fragment.childFragmentManager, "join")
        }
        binding.reportButton.setOnClickListener { openReport(fragment, "project", projectId) }
        binding.cancelRequestButton.setOnClickListener { viewModel.cancelJoinRequest() }
        binding.leaveButton.setOnClickListener { askLeaveTeam() }
        binding.buyButton.setOnClickListener {
            navController.navigate(R.id.checkoutFragment, argument("projectId", projectId))
        }
    }

    fun show(project: Project, access: ProjectAccess) {
        val isInTrash = project.deletedAt != null
        val isInTeam = access.isOwner || access.isMember
        val hasAsked = access.pendingRequestId != null

        binding.ownerButtons.isVisible = access.isOwner && !isInTrash
        // A draft has no team yet
        binding.workspaceButton.isVisible = isInTeam && !project.isDraft && !isInTrash
        binding.leaveButton.isVisible = access.isMember && !access.isOwner && !isInTrash
        binding.joinButton.isVisible = !isInTeam && project.openToCollab && !hasAsked && !isInTrash
        binding.cancelRequestButton.isVisible = !isInTeam && hasAsked && !isInTrash

        // The team already has the files, and one copy is enough
        val sale = project.sale
        binding.buyButton.isVisible = sale.mode != "none" && !isInTeam && !access.boughtCopy && !isInTrash
        binding.buyButton.setText(if (sale.mode == "transfer") R.string.buy_ownership else R.string.buy_copy)
        binding.ownCopyText.isVisible = access.boughtCopy && !isInTeam

        binding.reportButton.isVisible = !access.isOwner

        val owner = project.owner
        binding.messageButton.isVisible = !access.isOwner && owner != null
        if (owner != null) {
            binding.messageButton.setOnClickListener { fragment.messageOwner(owner) }
        }
    }

    private fun askMoveToTrash() {
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.trash_question)
            .setMessage(R.string.trash_explanation)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.move_to_trash) { _, _ -> viewModel.moveToTrash(projectId) }
            .show()
    }

    private fun askLeaveTeam() {
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.leave_question)
            .setMessage(R.string.leave_explanation)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.leave_team) { _, _ -> fragment.leaveTeam() }
            .show()
    }
}
