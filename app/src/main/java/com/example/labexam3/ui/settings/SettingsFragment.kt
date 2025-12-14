package com.example.labexam3.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.labexam3.databinding.FragmentSettingsBinding
import com.example.labexam3.ui.dashboard.DashboardViewModel
import com.example.labexam3.ui.transactions.TransactionsViewModel
import com.example.labexam3.util.PreferenceManager

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var transactionsViewModel: TransactionsViewModel
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewModels()
        try {
            setupCurrencySpinner()
            setupSaveButton()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error setting up settings: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupViewModels() {
        transactionsViewModel = ViewModelProvider(
            requireActivity(),
            TransactionsViewModel.Factory(preferenceManager)
        )[TransactionsViewModel::class.java]

        dashboardViewModel = ViewModelProvider(
            requireActivity(),
            DashboardViewModel.Factory(transactionsViewModel, preferenceManager)
        )[DashboardViewModel::class.java]
    }

    private fun setupCurrencySpinner() {
        val currencies = arrayOf("LKR", "USD", "EUR", "GBP", "JPY")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            currencies
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.currencySpinner.adapter = adapter

        // Set the current currency
        dashboardViewModel.currency.observe(viewLifecycleOwner) { currency ->
            try {
                val position = currencies.indexOf(currency)
                if (position >= 0) {
                    binding.currencySpinner.setSelection(position)
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error setting currency: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSaveButton() {
        binding.saveButton.setOnClickListener {
            try {
                val selectedCurrency = binding.currencySpinner.selectedItem.toString()
                dashboardViewModel.updateCurrency(selectedCurrency)
                transactionsViewModel.updateCurrency(selectedCurrency)
                Toast.makeText(
                    requireContext(),
                    "Currency updated to $selectedCurrency",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error saving currency: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 