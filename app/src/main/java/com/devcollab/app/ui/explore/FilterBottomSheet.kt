// The filter panel that slides up over Explore.
// It shares ExploreViewModel, so "Show projects" reloads the list behind it.
package com.devcollab.app.ui.explore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.devcollab.app.databinding.SheetFiltersBinding
import com.devcollab.app.models.BrowseMeta
import com.devcollab.app.models.ProjectFilter
import com.devcollab.app.utils.chosenValues
import com.devcollab.app.utils.fillChoices
import com.devcollab.app.utils.openFullHeight
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FilterBottomSheet : BottomSheetDialogFragment() {

    private var _binding: SheetFiltersBinding? = null
    private val binding get() = _binding!!

    // requireParentFragment() is ExploreFragment: this gives us its ViewModel, not a new one
    private val viewModel: ExploreViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetFiltersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        openFullHeight(this)

        viewModel.meta.observe(viewLifecycleOwner) { meta -> showChoices(meta, viewModel.filter) }
        showSwitches(viewModel.filter)

        binding.applyButton.setOnClickListener { onApplyClicked() }
        binding.clearButton.setOnClickListener { onClearClicked() }
    }

    private fun showChoices(meta: BrowseMeta, filter: ProjectFilter) {
        fillChoices(binding.categoryGroup, meta.categories, listOfNotNull(filter.category))
        fillChoices(binding.statusGroup, meta.statuses, filter.statuses)
        fillChoices(binding.techGroup, meta.tech, filter.tech)
    }

    private fun showSwitches(filter: ProjectFilter) {
        binding.openSwitch.isChecked = filter.openToCollab
        binding.saleSwitch.isChecked = filter.forSale
        binding.minPriceInput.setText(filter.minPrice?.toString() ?: "")
        binding.maxPriceInput.setText(filter.maxPrice?.toString() ?: "")
        fillChoices(binding.saleModeGroup, listOf("copy", "transfer"), listOfNotNull(filter.saleMode))
    }

    private fun onApplyClicked() {
        val newFilter = viewModel.filter.copy(
            category = chosenValues(binding.categoryGroup).firstOrNull(),
            statuses = chosenValues(binding.statusGroup),
            tech = chosenValues(binding.techGroup),
            openToCollab = binding.openSwitch.isChecked,
            forSale = binding.saleSwitch.isChecked,
            saleMode = chosenValues(binding.saleModeGroup).firstOrNull(),
            minPrice = binding.minPriceInput.text.toString().toIntOrNull(),
            maxPrice = binding.maxPriceInput.text.toString().toIntOrNull()
        )
        viewModel.applyFilter(newFilter)
        dismiss()
    }

    // Keeps the search text and sorting, removes everything else
    private fun onClearClicked() {
        val old = viewModel.filter
        viewModel.applyFilter(ProjectFilter(search = old.search, sort = old.sort))
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
