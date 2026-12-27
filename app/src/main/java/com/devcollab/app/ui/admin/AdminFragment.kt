// The Admin screen. It only holds the tabs. Each tab is a Fragment of its own.
package com.devcollab.app.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentAdminBinding
import com.devcollab.app.utils.argument
import com.google.android.material.tabs.TabLayout

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminStatsViewModel by viewModels()

    // In the same order as the tabs in the layout
    private val tabNames = listOf("overview", "reports", "users", "projects", "orders", "audit")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tabs.selectTab(binding.tabs.getTabAt(viewModel.tab))
        showTab(viewModel.tab)
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showTab(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    private fun showTab(position: Int) {
        viewModel.tab = position
        val name = tabNames[position]
        // After rotating, the right tab is already there
        if (childFragmentManager.findFragmentByTag(name) == null) {
            val fragment = if (name == "overview") AdminStatsFragment() else AdminListFragment()
            fragment.arguments = argument("list", name)
            childFragmentManager.beginTransaction()
                .replace(R.id.tabContainer, fragment, name)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
