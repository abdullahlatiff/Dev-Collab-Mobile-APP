// The Overview tab: totals, projects by status, and bars for the last 14 days.
package com.devcollab.app.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentAdminStatsBinding
import com.devcollab.app.databinding.ItemStatBinding
import com.devcollab.app.models.AdminStats
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.dayAndMonth
import com.devcollab.app.utils.label
import com.devcollab.app.utils.money
import com.devcollab.app.utils.showState

class AdminStatsFragment : Fragment() {

    private var _binding: FragmentAdminStatsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminStatsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.stateView.retryButton.setOnClickListener { viewModel.load() }
        viewModel.state.observe(viewLifecycleOwner) { state ->
            showState(binding.stateView, binding.content, state)
            if (state is UiState.Success) showStats(state.data)
        }
        viewModel.load()
    }

    private fun showStats(stats: AdminStats) {
        val totals = stats.totals
        binding.totalsBox.removeAllViews()
        addStat(binding.totalsBox, getString(R.string.stat_users), totals.users.toString())
        addStat(binding.totalsBox, getString(R.string.stat_projects), totals.projects.toString())
        addStat(binding.totalsBox, getString(R.string.stat_for_sale), totals.forSale.toString())
        addStat(binding.totalsBox, getString(R.string.nav_orders), totals.orders.toString())
        addStat(binding.totalsBox, getString(R.string.stat_revenue), money(totals.revenue))
        addStat(binding.totalsBox, getString(R.string.stat_posts), totals.posts.toString())
        addStat(binding.totalsBox, getString(R.string.stat_reports), totals.openReports.toString())

        binding.statusBox.removeAllViews()
        for (status in listOf("idea", "in-progress", "abandoned", "completed")) {
            addStat(binding.statusBox, label(status), (stats.byStatus[status] ?: 0).toString())
        }

        val signups = mutableListOf<Int>()
        val sales = mutableListOf<Int>()
        for (day in stats.days) {
            signups.add(day.signups)
            sales.add(day.sales)
        }
        binding.signupsText.text = getString(R.string.stat_signups, signups.sum())
        binding.salesText.text = getString(R.string.stat_sales, sales.sum())
        showBars(binding.signupBars, signups)
        showBars(binding.saleBars, sales)

        if (stats.days.isNotEmpty()) {
            binding.datesText.text = getString(
                R.string.stat_dates, dayAndMonth(stats.days.first().date), dayAndMonth(stats.days.last().date)
            )
        }
    }

    // One line: the name on the left and the number on the right
    private fun addStat(box: LinearLayout, name: String, value: String) {
        val row = ItemStatBinding.inflate(layoutInflater, box, true)
        row.nameText.text = name
        row.valueText.text = value
    }

    // A simple bar chart: one view for each day. The highest day fills the whole height
    private fun showBars(box: LinearLayout, values: List<Int>) {
        box.removeAllViews()
        val highest = maxOf(1, values.maxOrNull() ?: 0)
        val fullHeight = resources.getDimensionPixelSize(R.dimen.bar_height)
        for (value in values) {
            val bar = View(requireContext())
            bar.setBackgroundResource(R.color.accent)
            // Width 0 and weight 1: all bars share the width. A day with 0 is a thin line
            val height = maxOf(2, fullHeight * value / highest)
            val params = LinearLayout.LayoutParams(0, height, 1f)
            params.setMargins(4, 0, 4, 0)
            box.addView(bar, params)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
