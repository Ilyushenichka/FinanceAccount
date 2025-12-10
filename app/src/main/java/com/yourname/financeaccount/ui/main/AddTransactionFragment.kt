package com.yourname.financeaccount.ui.main


import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.yourname.financeaccount.data.db.AppDatabase
import com.yourname.financeaccount.data.db.entities.TransactionEntity
import com.yourname.financeaccount.databinding.FragmentAddTransactionBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.widget.AdapterView



class AddTransactionFragment : Fragment() {

    private lateinit var binding: FragmentAddTransactionBinding
    private lateinit var db: AppDatabase
    private var userId: Int = 0

    private var selectedType = "expense" // expense / income
    private var selectedCategoryId = 0
    private var selectedDate = System.currentTimeMillis()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())
        userId = requireActivity().intent.getIntExtra("userId", 0)

        selectedType = arguments?.getString("type") ?: "expense"
        setupTypeSelector()
        setupDate()
        loadCategories()
        setupSaveButton()

    }

    private fun setupTypeSelector() {
        // ставим начальное состояние
        if (selectedType == "expense") {
            binding.btnExpense.isChecked = true
            binding.btnIncome.isChecked = false
        } else {
            binding.btnIncome.isChecked = true
            binding.btnExpense.isChecked = false
        }

        // слушатель переключения
        binding.tgType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener

            selectedType = if (checkedId == binding.btnExpense.id) {
                "expense"
            } else {
                "income"
            }

            // подгружаем категории под новый тип
            loadCategories()
        }
    }


    private fun setupDate() {
        updateDateText()

        binding.btnChangeDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selectedDate

            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d)
                    selectedDate = cal.timeInMillis
                    updateDateText()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun updateDateText() {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.tvDate.text = "Дата: ${format.format(Date(selectedDate))}"
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            val categories = withContext(Dispatchers.IO) {
                db.categoryDao().getCategoriesByType(selectedType)
            }

            if (categories.isEmpty()) {
                binding.spCategory.adapter = null
                selectedCategoryId = 0
                return@launch
            }

            val names = categories.map { it.name }

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                names
            ).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }

            binding.spCategory.adapter = adapter

            // начальное значение
            binding.spCategory.setSelection(0)
            selectedCategoryId = categories[0].id

            // слушатель выбора
            binding.spCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedCategoryId = categories[position].id
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // ничего делать не нужно
                }
            }
        }
    }


    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val amount = binding.etAmount.text.toString().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "Введите корректную сумму", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val comment = binding.etComment.text.toString()

            lifecycleScope.launch(Dispatchers.IO) {
                db.transactionDao().insertTransaction(
                    TransactionEntity(
                        userId = userId,
                        amount = amount,
                        categoryId = selectedCategoryId,
                        type = selectedType,
                        date = selectedDate,
                        comment = comment
                    )
                )

                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Операция сохранена", Toast.LENGTH_SHORT).show()
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }
}
