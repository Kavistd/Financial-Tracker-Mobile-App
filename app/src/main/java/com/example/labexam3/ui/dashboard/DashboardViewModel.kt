package com.example.labexam3.ui.dashboard

import androidx.lifecycle.*
import com.example.labexam3.data.Transaction
import com.example.labexam3.data.TransactionType
import com.example.labexam3.ui.transactions.TransactionsViewModel
import com.example.labexam3.util.PreferenceManager

class DashboardViewModel(
    private val transactionsViewModel: TransactionsViewModel,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _totalIncome = MutableLiveData<Double>()
    val totalIncome: LiveData<Double> = _totalIncome

    private val _totalExpenses = MutableLiveData<Double>()
    val totalExpenses: LiveData<Double> = _totalExpenses

    private val _balance = MutableLiveData<Double>()
    val balance: LiveData<Double> = _balance

    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _currency = MutableLiveData<String>()
    val currency: LiveData<String> = _currency

    private var transactionObserver: Observer<List<Transaction>>? = null

    init {
        // Initialize with default values
        _totalIncome.value = 0.0
        _totalExpenses.value = 0.0
        _balance.value = 0.0
        _currency.value = preferenceManager.getCurrency()

        // Create and store the observer
        transactionObserver = Observer<List<Transaction>> { transactions ->
            _transactions.value = transactions
            updateTotals(transactions)
            println("DashboardViewModel: Received ${transactions.size} transactions update")
        }

        // Start observing transactions
        transactionObserver?.let {
            transactionsViewModel.transactions.observeForever(it)
        }

        // Load initial transactions
        loadTransactions()
    }

    private fun updateTotals(transactions: List<Transaction>) {
        var incomeTotal = 0.0
        var expenseTotal = 0.0

        transactions.forEach { transaction ->
            when (transaction.type) {
                TransactionType.INCOME -> incomeTotal += transaction.amount
                TransactionType.EXPENSE -> expenseTotal += transaction.amount
            }
        }

        _totalIncome.postValue(incomeTotal)
        _totalExpenses.postValue(expenseTotal)
        _balance.postValue(incomeTotal - expenseTotal)

        println("DashboardViewModel: Updated totals - Income: $incomeTotal, Expenses: $expenseTotal, Balance: ${incomeTotal - expenseTotal}")
    }

    private fun loadTransactions() {
        val loadedTransactions = preferenceManager.getTransactions()
        _transactions.value = loadedTransactions
        updateTotals(loadedTransactions)
        println("DashboardViewModel: Loaded ${loadedTransactions.size} transactions")
    }

    fun refreshTransactions() {
        loadTransactions()
    }

    fun updateCurrency(newCurrency: String) {
        preferenceManager.setCurrency(newCurrency)
        _currency.postValue(newCurrency)
        loadTransactions()
        println("DashboardViewModel: Updated currency to $newCurrency")
    }

    fun updateDashboardData(transactions: List<Transaction>) {
        updateTotals(transactions)
    }

    override fun onCleared() {
        super.onCleared()
        // Remove the observer when the ViewModel is cleared
        transactionObserver?.let {
            transactionsViewModel.transactions.removeObserver(it)
        }
    }

    class Factory(
        private val transactionsViewModel: TransactionsViewModel,
        private val preferenceManager: PreferenceManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                return DashboardViewModel(transactionsViewModel, preferenceManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}