package com.example.labexam3.ui.transactions

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.labexam3.data.Transaction
import com.example.labexam3.util.PreferenceManager

class TransactionsViewModel(private val preferenceManager: PreferenceManager) : ViewModel() {

    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _currency = MutableLiveData<String>()
    val currency: LiveData<String> = _currency

    init {
        loadTransactions()
        _currency.value = preferenceManager.getCurrency()
    }

    private fun loadTransactions() {
        val savedTransactions = preferenceManager.getTransactions()
        _transactions.value = savedTransactions
        println("TransactionsViewModel: Loaded ${savedTransactions.size} transactions")
    }

    fun addTransaction(transaction: Transaction) {
        val currentList = _transactions.value.orEmpty().toMutableList()
        currentList.add(transaction)
        _transactions.postValue(currentList)
        saveTransactions(currentList)
        println("TransactionsViewModel: Added transaction - New total: ${currentList.size}")
    }

    fun updateTransaction(transaction: Transaction) {
        val currentList = _transactions.value.orEmpty().toMutableList()
        val index = currentList.indexOfFirst { it.id == transaction.id }
        if (index != -1) {
            currentList[index] = transaction
            _transactions.postValue(currentList)
            saveTransactions(currentList)
            println("TransactionsViewModel: Updated transaction at index $index")
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        val currentList = _transactions.value.orEmpty().toMutableList()
        currentList.removeAll { it.id == transaction.id }
        _transactions.postValue(currentList)
        saveTransactions(currentList)
        println("TransactionsViewModel: Deleted transaction - Remaining: ${currentList.size}")
    }

    private fun saveTransactions(transactions: List<Transaction>) {
        preferenceManager.saveTransactions(transactions)
    }

    fun updateCurrency(newCurrency: String) {
        preferenceManager.setCurrency(newCurrency)
        _currency.postValue(newCurrency)
        // Reload transactions to trigger UI update
        loadTransactions()
    }

    fun refreshTransactions() {
        loadTransactions()
    }

    class Factory(private val preferenceManager: PreferenceManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TransactionsViewModel::class.java)) {
                return TransactionsViewModel(preferenceManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}