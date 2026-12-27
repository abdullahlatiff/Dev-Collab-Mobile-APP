// One page of a long list. T is the type of the items, such as Project or UserCard.
package com.devcollab.app.models

data class Paged<T>(
    val items: List<T> = emptyList(),
    // How many items there are on all pages together
    val total: Int = 0,
    val page: Int = 1,
    val pages: Int = 1
)
