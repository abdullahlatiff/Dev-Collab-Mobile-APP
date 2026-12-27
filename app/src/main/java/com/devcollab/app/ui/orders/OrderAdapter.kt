// Fills the cards on the Orders screen.
package com.devcollab.app.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemOrderBinding
import com.devcollab.app.models.Order
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.label
import com.devcollab.app.utils.money
import com.devcollab.app.utils.saleLabel
import com.devcollab.app.utils.timeAgo

class OrderAdapter(private val listener: Listener) :
    ListAdapter<Order, OrderAdapter.OrderHolder>(OrderDiff) {

    // What can be tapped on a card. OrdersFragment decides what happens
    interface Listener {
        fun onOrderClick(order: Order)
        fun onPersonClick(person: UserCard?)
        fun onRefundClick(order: Order)
    }

    class OrderHolder(val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root)

    // true on the Sales tab
    var isSales = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderHolder {
        val inflater = LayoutInflater.from(parent.context)
        return OrderHolder(ItemOrderBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: OrderHolder, position: Int) {
        val order = getItem(position)
        val binding = holder.binding
        val context = holder.itemView.context
        val isPaid = order.status == "paid"

        binding.titleText.text = order.projectTitle
        binding.statusText.text = label(order.status)
        binding.statusText.setTextColor(
            ContextCompat.getColor(context, if (isPaid) R.color.success else R.color.status_abandoned)
        )
        binding.amountText.text = context.getString(R.string.price_tag, money(order.amount), saleLabel(order.mode))
        binding.referenceText.text = context.getString(
            R.string.order_reference, order.paymentRef, order.cardLast4, timeAgo(order.createdAt)
        )

        // On the Sales tab the other person is the buyer
        val person = if (isSales) order.buyer else order.seller
        val personName = person?.name ?: context.getString(R.string.deleted_user)
        binding.personText.text = context.getString(
            if (isSales) R.string.sold_to else R.string.bought_from, personName
        )
        binding.personText.setOnClickListener { listener.onPersonClick(person) }

        binding.refundButton.isVisible = order.canRefund
        binding.refundButton.setOnClickListener { listener.onRefundClick(order) }
        binding.closedText.isVisible = !isSales && isPaid && !order.canRefund
        binding.root.setOnClickListener { listener.onOrderClick(order) }
    }

    object OrderDiff : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(old: Order, new: Order) = old.id == new.id
        override fun areContentsTheSame(old: Order, new: Order) = old == new
    }
}
