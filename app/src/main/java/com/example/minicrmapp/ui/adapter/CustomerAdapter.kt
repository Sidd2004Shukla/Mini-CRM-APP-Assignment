package com.example.minicrmapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.minicrmapp.data.entity.Customer
import com.example.minicrmapp.databinding.ItemCustomerBinding
import java.text.SimpleDateFormat
import java.util.Locale

class CustomerAdapter(
    private val onCustomerClick: (Customer) -> Unit,
    private val onEditClick: (Customer) -> Unit,
    private val onDeleteClick: (Customer) -> Unit
) : ListAdapter<Customer, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CustomerViewHolder(
        private val binding: ItemCustomerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: Customer) {
            binding.apply {
                tvCustomerName.text = customer.name
                tvCustomerEmail.text = customer.email
                tvCustomerPhone.text = customer.phone
                tvCustomerCompany.text = customer.company
                
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                tvCustomerCreatedAt.text = "Created: ${dateFormat.format(customer.createdAt)}"
                
                // Set click listeners
                root.setOnClickListener { onCustomerClick(customer) }
                btnEditCustomer.setOnClickListener { onEditClick(customer) }
                btnDeleteCustomer.setOnClickListener { onDeleteClick(customer) }
            }
        }
    }

    private class CustomerDiffCallback : DiffUtil.ItemCallback<Customer>() {
        override fun areItemsTheSame(oldItem: Customer, newItem: Customer): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Customer, newItem: Customer): Boolean {
            return oldItem == newItem
        }
    }
} 