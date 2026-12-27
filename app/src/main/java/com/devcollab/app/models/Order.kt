// Buying a project: what the app sends, and the orders that come back.
// All payments are simulated. No real money moves.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class Order(
    @SerializedName("_id") val id: String = "",
    // null if the account was deleted
    val buyer: UserCard? = null,
    val seller: UserCard? = null,
    // null if the project no longer exists
    val project: Project? = null,
    // The title on the day of the sale
    val projectTitle: String = "",
    // "copy" or "transfer"
    val mode: String = "copy",
    val amount: Double = 0.0,
    // Such as "SIM-3F9A1B2C4D"
    val paymentRef: String = "",
    val cardLast4: String = "",
    // "paid" or "refunded"
    val status: String = "paid",
    val createdAt: String? = null,
    // The server decides this: my purchase, paid, and not older than 7 days
    val canRefund: Boolean = false
)

data class OrderResponse(val order: Order = Order())

data class OrderList(
    val items: List<Order> = emptyList(),
    val summary: OrderSummary = OrderSummary()
)

data class OrderSummary(
    val count: Int = 0,
    // Only paid orders. Refunded ones are left out
    val total: Double = 0.0,
    val refunded: Int = 0
)

data class CheckoutRequest(val projectId: String, val card: CardDetails)

// Always a test card. expiry looks like "12/28"
data class CardDetails(val name: String, val number: String, val expiry: String, val cvc: String)

data class RefundRequest(val reason: String)
