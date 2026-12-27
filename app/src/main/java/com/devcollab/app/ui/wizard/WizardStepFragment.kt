// The parent of all five steps. It holds what they have in common.
package com.devcollab.app.ui.wizard

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels

abstract class WizardStepFragment : Fragment() {

    // requireParentFragment() is WizardFragment, so all steps get the same ViewModel
    protected val wizard: WizardViewModel by viewModels({ requireParentFragment() })

    // Copies what is on the screen into wizard.form
    abstract fun readInputs()

    // Shows an error under each wrong field, and returns false if there is one
    open fun checkInputs(): Boolean = true

    // Runs before the step closes, the phone rotates or the person leaves the app
    override fun onPause() {
        super.onPause()
        readInputs()
    }
}
