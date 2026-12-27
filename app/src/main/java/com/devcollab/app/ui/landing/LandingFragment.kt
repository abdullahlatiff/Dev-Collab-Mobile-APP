// The welcome screen for logged-out people: a short intro, Log in and Sign up buttons,
// and trending projects. Opening a project needs an account, so tapping one opens Login.
package com.devcollab.app.ui.landing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.PagerSnapHelper
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentLandingBinding
import com.devcollab.app.ui.explore.ProjectAdapter

class LandingFragment : Fragment() {

    private var _binding: FragmentLandingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LandingViewModel by viewModels()
    private val adapter = ProjectAdapter { openLogin() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLandingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.loginButton.setOnClickListener { openLogin() }
        binding.registerButton.setOnClickListener {
            findNavController().navigate(R.id.action_landing_to_register)
        }

        binding.trendingList.adapter = adapter
        // Swiping sideways always stops on a whole card
        PagerSnapHelper().attachToRecyclerView(binding.trendingList)
        viewModel.trending.observe(viewLifecycleOwner) { projects ->
            binding.trendingHeading.isVisible = projects.isNotEmpty()
            adapter.submitList(projects)
        }
    }

    private fun openLogin() {
        findNavController().navigate(R.id.action_landing_to_login)
    }

    // The view is destroyed before the Fragment, so let go of it here
    override fun onDestroyView() {
        super.onDestroyView()
        binding.trendingList.adapter = null
        _binding = null
    }
}
