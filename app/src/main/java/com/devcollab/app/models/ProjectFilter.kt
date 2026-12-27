// Everything chosen on the Explore screen: search text, sorting and filters.
package com.devcollab.app.models

data class ProjectFilter(
    val search: String = "",
    val sort: String = "new",
    val category: String? = null,
    val statuses: List<String> = emptyList(),
    val tech: List<String> = emptyList(),
    val openToCollab: Boolean = false,
    val forSale: Boolean = false,
    // "copy", "transfer" or null for both
    val saleMode: String? = null,
    val minPrice: Int? = null,
    val maxPrice: Int? = null
) {

    // Turns the choices into the query the server expects, such as ?q=chat&forSale=true
    fun toQuery(page: Int): Map<String, String> {
        val query = mutableMapOf("sort" to sort, "page" to page.toString())
        if (search.isNotEmpty()) query["q"] = search
        if (category != null) query["category"] = category
        if (statuses.isNotEmpty()) query["status"] = statuses.joinToString(",")
        if (tech.isNotEmpty()) query["tech"] = tech.joinToString(",")
        if (openToCollab) query["openToCollab"] = "true"
        if (saleMode != null) query["saleMode"] = saleMode
        if (minPrice != null) query["minPrice"] = minPrice.toString()
        if (maxPrice != null) query["maxPrice"] = maxPrice.toString()
        if (forSale || usesPrice()) query["forSale"] = "true"
        return query
    }

    // Projects that aren't for sale have the price 0, so anything about price must leave them out
    private fun usesPrice(): Boolean {
        return minPrice != null || maxPrice != null || sort.startsWith("price")
    }
}
