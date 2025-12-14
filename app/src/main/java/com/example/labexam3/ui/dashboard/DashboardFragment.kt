package com.example.labexam3.ui.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.labexam3.databinding.FragmentDashboardBinding
import com.example.labexam3.data.Transaction
import com.example.labexam3.data.TransactionType
import com.example.labexam3.ui.transactions.TransactionsViewModel
import com.example.labexam3.util.PreferenceManager
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: DashboardViewModel
    private lateinit var transactionsViewModel: TransactionsViewModel
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewModel()
        setupViews()
        observeViewModel()
    }

    private fun setupViewModel() {
        transactionsViewModel = ViewModelProvider(
            requireActivity(),
            TransactionsViewModel.Factory(preferenceManager)
        )[TransactionsViewModel::class.java]

        viewModel = ViewModelProvider(
            this,
            DashboardViewModel.Factory(transactionsViewModel, preferenceManager)
        )[DashboardViewModel::class.java]
    }

    private fun setupViews() {
        // Set initial colors
        binding.totalIncomeText.setTextColor(Color.parseColor("#4CAF50")) // Green
        binding.totalExpenseText.setTextColor(Color.parseColor("#F44336")) // Red
    }

    private fun observeViewModel() {
        // Observe total income
        viewModel.totalIncome.observe(viewLifecycleOwner) { income ->
            updateIncomeDisplay(income)
            println("DashboardFragment: Total Income: $income")
        }

        // Observe total expenses
        viewModel.totalExpenses.observe(viewLifecycleOwner) { expenses ->
            updateExpensesDisplay(expenses)
            println("DashboardFragment: Total Expenses: $expenses")
        }

        // Observe balance
        viewModel.balance.observe(viewLifecycleOwner) { balance ->
            updateBalanceDisplay(balance)
            println("DashboardFragment: Balance: $balance")
        }

        // Observe currency
        viewModel.currency.observe(viewLifecycleOwner) { currency ->
            // Refresh all displays with new currency
            viewModel.totalIncome.value?.let { updateIncomeDisplay(it) }
            viewModel.totalExpenses.value?.let { updateExpensesDisplay(it) }
            viewModel.balance.value?.let { updateBalanceDisplay(it) }
        }

        // Observe transactions to update dashboard
        transactionsViewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            viewModel.updateDashboardData(transactions)
            println("DashboardFragment: Transactions updated - ${transactions.size} transactions")
        }
    }

    private fun updateIncomeDisplay(amount: Double) {
        val currency = viewModel.currency.value ?: preferenceManager.getCurrency()
        val formatter = createCurrencyFormatter(currency)
        binding.totalIncomeText.text = "${currency}${formatter.format(amount)}"
        binding.totalIncomeText.setTextColor(Color.parseColor("#4CAF50")) // Green
    }

    private fun updateExpensesDisplay(amount: Double) {
        val currency = viewModel.currency.value ?: preferenceManager.getCurrency()
        val formatter = createCurrencyFormatter(currency)
        binding.totalExpenseText.text = "${currency}${formatter.format(amount)}"
        binding.totalExpenseText.setTextColor(Color.parseColor("#F44336")) // Red
    }

    private fun updateBalanceDisplay(amount: Double) {
        val currency = viewModel.currency.value ?: preferenceManager.getCurrency()
        val formatter = createCurrencyFormatter(currency)
        binding.balanceText.text = "${currency}${formatter.format(amount)}"
        // Set balance color based on value
        binding.balanceText.setTextColor(
            if (amount >= 0) Color.parseColor("#4CAF50") // Green for positive
            else Color.parseColor("#F44336") // Red for negative
        )
    }

    private fun createCurrencyFormatter(currency: String): DecimalFormat {
        return DecimalFormat("#,##0.00").apply {
            decimalFormatSymbols = DecimalFormatSymbols(Locale.getDefault()).apply {
                currencySymbol = currency
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}