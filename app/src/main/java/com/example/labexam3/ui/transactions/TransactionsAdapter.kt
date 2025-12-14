package com.example.labexam3.ui.transactions

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam3.databinding.ItemTransactionBinding
import com.example.labexam3.data.Transaction
import com.example.labexam3.data.TransactionType
import com.example.labexam3.util.PreferenceManager
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.*

class TransactionsAdapter(
    private val onItemClick: (Transaction) -> Unit,
    private val onOptionsClick: (Transaction) -> Unit,
    private val preferenceManager: PreferenceManager
) : ListAdapter<Transaction, TransactionsAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
            binding.optionsButton.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onOptionsClick(getItem(position))
                }
            }
        }

        fun bind(transaction: Transaction) {
            val currency = preferenceManager.getCurrency()
            val formatter = DecimalFormat("#,##0.00").apply {
                decimalFormatSymbols = DecimalFormatSymbols(Locale.getDefault()).apply {
                    currencySymbol = currency
                }
            }

            binding.amountText.text = "${currency}${formatter.format(transaction.amount)}"
            binding.categoryText.text = transaction.category
            binding.dateText.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                .format(transaction.date)
        }
    }

    private class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
} 