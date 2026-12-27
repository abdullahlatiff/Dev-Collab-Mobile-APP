// The Orders screen: what I bought and what I sold, with the totals and refunds.
package com.devcollab.app.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.DialogRefundBinding
import com.devcollab.app.databinding.FragmentOrdersBinding
import com.devcollab.app.models.Order
import com.devcollab.app.models.OrderList
import com.devcollab.app.models.OrderSummary
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.money
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout

class OrdersFragment : Fragment(), OrderAdapter.Listener {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OrdersViewModel by viewModels()
    private val adapter = OrderAdapter(this)

    // In the order of the layout
    private val tabNames = listOf("purchases", "sales")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.orderList.adapter = adapter
        binding.stateView.retryButton.setOnClickListener { viewModel.load() }
        // A notification about a sale opens the Sales tab
        viewModel.loadOnce(requireArguments().getString("tab") ?: "purchases")
        setUpTabs()

        viewModel.state.observe(viewLifecycleOwner) { state -> showOrders(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
    }

    private fun setUpTabs() {
        // Select the open tab before listening for taps
        binding.tabs.selectTab(binding.tabs.getTabAt(tabNames.indexOf(viewModel.tab)))
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = viewModel.openTab(tabNames[tab.position])
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) = viewModel.load()
        })
    }

    private fun showOrders(state: UiState<OrderList>) {
        showState(binding.stateView, binding.content, state)
        if (state is UiState.Success) {
            val isSales = viewModel.tab == "sales"
            showSummary(state.data.summary, isSales)
            binding.emptyText.isVisible = state.data.items.isEmpty()
            binding.emptyText.setText(if (isSales) R.string.sales_empty else R.string.purchases_empty)
            adapter.isSales = isSales
            adapter.submitList(state.data.items)
        }
    }

    private fun showSummary(summary: OrderSummary, isSales: Boolean) {
        binding.totalLabel.setText(if (isSales) R.string.revenue else R.string.spent)
        binding.totalText.text = money(summary.total)
        binding.countText.text = summary.count.toString()
        binding.refundedText.text = summary.refunded.toString()
    }

    // The adapter calls these when something on a card is tapped
    override fun onOrderClick(order: Order) {
        val project = order.project
        // After the seller deletes a project, only people with a paid copy can open it
        val isMyCopy = viewModel.tab == "purchases" && order.mode == "copy" && order.status == "paid"
        if (project == null || (project.deletedAt != null && !isMyCopy)) {
            showMessage(requireContext(), getString(R.string.project_gone))
        } else {
            findNavController().navigate(R.id.projectDetailFragment, argument("projectId", project.id))
        }
    }

    override fun onPersonClick(person: UserCard?) {
        // Deleted accounts have no profile
        if (person == null || person.username.isEmpty()) return
        findNavController().navigate(R.id.profileFragment, argument("username", person.username))
    }

    override fun onRefundClick(order: Order) {
        val dialog = DialogRefundBinding.inflate(layoutInflater)
        val isTransfer = order.mode == "transfer"
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.refund_question)
            .setMessage(if (isTransfer) R.string.refund_transfer_warning else R.string.refund_copy_warning)
            .setView(dialog.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.refund) { _, _ ->
                viewModel.refund(order, dialog.reasonInput.text.toString().trim())
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.orderList.adapter = null
        _binding = null
    }
}
