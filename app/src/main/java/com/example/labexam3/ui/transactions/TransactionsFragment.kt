package com.example.labexam3.ui.transactions

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.labexam3.R
import com.example.labexam3.databinding.FragmentTransactionsBinding
import com.example.labexam3.data.Transaction
import com.example.labexam3.data.TransactionType
import com.example.labexam3.util.PreferenceManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.util.*

class TransactionsFragment : Fragment() {
    private var _binding: FragmentTransactionsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TransactionsViewModel
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var adapter: TransactionsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransactionsBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupAddButton()
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(
            requireActivity(),
            TransactionsViewModel.Factory(preferenceManager)
        )[TransactionsViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = TransactionsAdapter(
            onItemClick = { transaction ->
                showTransactionOptionsDialog(transaction)
            },
            onOptionsClick = { transaction ->
                showTransactionOptionsDialog(transaction)
            },
            preferenceManager = preferenceManager
        )
        binding.transactionsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.transactionsRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
            println("TransactionsFragment: Updated list with ${transactions.size} items")
        }
    }

    private fun setupAddButton() {
        binding.addTransactionFab.setOnClickListener {
            showAddTransactionDialog()
        }
    }

    private fun showAddTransactionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_transaction, null)
        val titleEditText = dialogView.findViewById<TextInputEditText>(R.id.titleEditText)
        val amountEditText = dialogView.findViewById<TextInputEditText>(R.id.amountEditText)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.categorySpinner)
        val typeRadioGroup = dialogView.findViewById<RadioGroup>(R.id.typeRadioGroup)
        val incomeRadioButton = dialogView.findViewById<RadioButton>(R.id.incomeRadioButton)

        setupCategorySpinner(categorySpinner, true)

        typeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val isIncome = checkedId == R.id.incomeRadioButton
            setupCategorySpinner(categorySpinner, isIncome)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Add Transaction")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = titleEditText.text.toString()
                val amount = amountEditText.text.toString().toDoubleOrNull()
                val category = categorySpinner.selectedItem.toString()
                val type = if (incomeRadioButton.isChecked) TransactionType.INCOME else TransactionType.EXPENSE

                if (validateInput(title, amount, category)) {
                    val transaction = Transaction(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        amount = amount!!,
                        category = category,
                        type = type,
                        date = Date()
                    )
                    viewModel.addTransaction(transaction)
                    Toast.makeText(context, "Transaction added successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTransactionOptionsDialog(transaction: Transaction) {
        val options = arrayOf("Edit", "Delete")
        AlertDialog.Builder(requireContext())
            .setTitle("Transaction Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditTransactionDialog(transaction)
                    1 -> showDeleteConfirmationDialog(transaction)
                }
            }
            .show()
    }

    private fun showEditTransactionDialog(transaction: Transaction) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_transaction, null)
        val titleEditText = dialogView.findViewById<TextInputEditText>(R.id.titleEditText)
        val amountEditText = dialogView.findViewById<TextInputEditText>(R.id.amountEditText)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.categorySpinner)
        val typeRadioGroup = dialogView.findViewById<RadioGroup>(R.id.typeRadioGroup)
        val incomeRadioButton = dialogView.findViewById<RadioButton>(R.id.incomeRadioButton)
        val expenseRadioButton = dialogView.findViewById<RadioButton>(R.id.expenseRadioButton)

        // Pre-fill the fields
        titleEditText.setText(transaction.title)
        amountEditText.setText(transaction.amount.toString())
        if (transaction.type == TransactionType.INCOME) {
            incomeRadioButton.isChecked = true
            setupCategorySpinner(categorySpinner, true)
        } else {
            expenseRadioButton.isChecked = true
            setupCategorySpinner(categorySpinner, false)
        }

        // Set the correct category selection
        val categories = resources.getStringArray(
            if (transaction.type == TransactionType.INCOME) R.array.income_categories
            else R.array.expense_categories
        )
        categorySpinner.setSelection(categories.indexOf(transaction.category))

        typeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val isIncome = checkedId == R.id.incomeRadioButton
            setupCategorySpinner(categorySpinner, isIncome)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Transaction")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val title = titleEditText.text.toString()
                val amount = amountEditText.text.toString().toDoubleOrNull()
                val category = categorySpinner.selectedItem.toString()
                val type = if (incomeRadioButton.isChecked) TransactionType.INCOME else TransactionType.EXPENSE

                if (validateInput(title, amount, category)) {
                    val updatedTransaction = transaction.copy(
                        title = title,
                        amount = amount!!,
                        category = category,
                        type = type
                    )
                    viewModel.updateTransaction(updatedTransaction)
                    Toast.makeText(context, "Transaction updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to delete this transaction?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTransaction(transaction)
                Toast.makeText(context, "Transaction deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupCategorySpinner(spinner: Spinner, isIncome: Boolean) {
        val categories = resources.getStringArray(
            if (isIncome) R.array.income_categories
            else R.array.expense_categories
        )
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun validateInput(title: String, amount: Double?, category: String): Boolean {
        return title.isNotBlank() && amount != null && amount > 0 && category.isNotBlank()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}