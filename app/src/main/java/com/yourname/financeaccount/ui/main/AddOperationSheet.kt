package com.yourname.financeaccount.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.yourname.financeaccount.databinding.BottomsheetAddOperationBinding

class AddOperationSheet(
    private val onIncomeClick: () -> Unit,
    private val onExpenseClick: () -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var binding: BottomsheetAddOperationBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = BottomsheetAddOperationBinding.inflate(inflater, container, false)

        binding.btnAddIncome.setOnClickListener {
            dismiss()
            onIncomeClick()
        }

        binding.btnAddExpense.setOnClickListener {
            dismiss()
            onExpenseClick()
        }

        return binding.root
    }
}
