// Tests OrderRepository against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.CardDetails
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class OrderRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: OrderRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = OrderRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun pay_sendsTheCardAndReadsTheOrder() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(201).setBody(
                """{ "order": { "_id": "o1", "projectTitle": "StudySync", "mode": "copy", "amount": 15,
                    "paymentRef": "SIM-1", "project": { "_id": "p1", "owner": "u2" } } }"""
            )
        )

        val result = repository.pay("p1", CardDetails("Ali", "4242424242424242", "12/28", "123")) as UiState.Success

        val request = server.takeRequest()
        assertEquals("/api/market/checkout", request.path)
        assertEquals(
            """{"projectId":"p1","card":{"name":"Ali","number":"4242424242424242","expiry":"12/28","cvc":"123"}}""",
            request.body.readUtf8()
        )
        assertEquals("SIM-1", result.data.paymentRef)
        assertEquals("u2", result.data.project?.owner?.id)
    }

    // The checkout screen shows these messages under the fields
    @Test
    fun pay_returnsTheErrorOfEachField() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(400).setBody(
                """{ "message": "Card number is not valid",
                    "details": [{ "field": "card.number", "message": "Card number is not valid" }] }"""
            )
        )

        val result = repository.pay("p1", CardDetails("Ali", "1", "12/28", "123")) as UiState.Error

        assertEquals("Card number is not valid", result.fieldErrors["card.number"])
    }

    @Test
    fun getOrders_readsOrdersOfDeletedAccounts() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """{ "items": [{ "_id": "o1", "buyer": null, "project": null, "status": "refunded" }],
                    "summary": { "count": 1, "total": 0, "refunded": 1 }, "refundDays": 7 }"""
            )
        )

        val result = repository.getOrders("seller") as UiState.Success

        assertEquals("/api/market/orders?as=seller", server.takeRequest().path)
        assertNull(result.data.items[0].buyer)
        assertFalse(result.data.items[0].canRefund)
        assertEquals(1, result.data.summary.refunded)
    }
}
