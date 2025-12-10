package com.yourname.financeaccount.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.yourname.financeaccount.R
import com.yourname.financeaccount.databinding.BottomSheetAddBinding

class AddTransactionBottomSheet : BottomSheetDialogFragment() {

    private lateinit var binding: BottomSheetAddBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = BottomSheetAddBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAddExpense.setOnClickListener {
            dismiss()
            navigateToAdd("expense")
        }

        binding.btnAddIncome.setOnClickListener {
            dismiss()
            navigateToAdd("income")
        }

    }

    private fun navigateToAdd(type: String) {
        val navHostFragment =
            requireActivity().supportFragmentManager.findFragmentById(R.id.mainNavHost)
                    as androidx.navigation.fragment.NavHostFragment

        val navController = navHostFragment.navController

        navController.navigate(
            R.id.addTransactionFragment,
            bundleOf("type" to type)
        )
    }
}
