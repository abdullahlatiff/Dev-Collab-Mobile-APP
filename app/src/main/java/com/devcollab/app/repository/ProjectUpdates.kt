// Tells open screens that one of my projects changed, so they load it again.
// The number goes up by one with every change. My projects, Explore and the project page watch it.
package com.devcollab.app.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object ProjectUpdates {

    private val _number = MutableLiveData(0)
    val number: LiveData<Int> = _number

    fun onProjectChanged() {
        _number.value = (_number.value ?: 0) + 1
    }
}
