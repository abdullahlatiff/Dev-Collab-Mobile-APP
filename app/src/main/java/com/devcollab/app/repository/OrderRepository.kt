// Everything about buying: paying, the list of orders, and refunds.
package com.devcollab.app.repository

import com.devcollab.app.models.CardDetails
import com.devcollab.app.models.CheckoutRequest
import com.devcollab.app.models.Order
import com.devcollab.app.models.OrderList
import com.devcollab.app.models.RefundRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser

class OrderRepository(private val api: ApiService = ApiClient.service) {

    suspend fun pay(projectId: String, card: CardDetails): UiState<Order> {
        return try {
            UiState.Success(api.checkout(CheckoutRequest(projectId, card)).order)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // role is "buyer" (what I bought) or "seller" (what I sold)
    suspend fun getOrders(role: String): UiState<OrderList> {
        return try {
            UiState.Success(withSavedCopy("orders:$role", OrderList::class.java) { api.getOrders(role) })
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun refund(orderId: String, reason: String): UiState<Order> {
        return try {
            UiState.Success(api.refundOrder(orderId, RefundRequest(reason)).order)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
