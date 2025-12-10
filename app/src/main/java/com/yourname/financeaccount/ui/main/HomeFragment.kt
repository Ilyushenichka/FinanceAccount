package com.yourname.financeaccount.ui.main

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.yourname.financeaccount.R
import com.yourname.financeaccount.data.db.AppDatabase
import com.yourname.financeaccount.data.db.entities.TransactionEntity
import com.yourname.financeaccount.data.db.entities.UserEntity
import com.yourname.financeaccount.databinding.FragmentHomeBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.navigation.fragment.findNavController
import android.widget.Toast
import android.content.Intent
import com.yourname.financeaccount.ui.auth.AuthActivity
import com.github.mikephil.charting.formatter.ValueFormatter
import com.yourname.financeaccount.ui.main.EditProfileFragment

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var db: AppDatabase
    private var userId: Int = -1
    private var user: UserEntity? = null

    private lateinit var categoryNames: Map<Int, String>


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())

        // Получаем userId из Activity
        userId = requireActivity().intent.getIntExtra("userId", -1)

        if (userId == -1) return

        loadUserData()
        loadFinanceData()

        binding.fabAdd.setOnClickListener {
            AddTransactionBottomSheet().show(parentFragmentManager, "AddBS")
        }

        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.editProfileFragment)
        }



        binding.btnLogout.setOnClickListener {
            val intent = Intent(requireContext(), AuthActivity::class.java)

            // Чтобы нельзя было вернуться назад в MainActivity
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
        }

        binding.btnGetEconomy.setOnClickListener {
            binding.tvEconomyResult.text =
                "Заглушка 1"
        }

        binding.btnGetStocks.setOnClickListener {
            binding.tvStocksResult.text =
                "Заглушка 2"
        }

    }

    /** 🔹 Загружаем данные пользователя */
    private fun loadUserData() {
        lifecycleScope.launch {
            user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }

            user?.let {
                binding.tvUserName.text = it.fullName

                if (it.profilePhoto != null) {
                    binding.ivProfilePhoto.setImageURI(android.net.Uri.parse(it.profilePhoto))
                }
            }
        }
    }

    /** 🔹 Загружаем транзакции пользователя и строим диаграммы */
    private fun loadFinanceData() {
        lifecycleScope.launch {

            // 1️⃣ Загружаем категории в Map
            categoryNames = withContext(Dispatchers.IO) {
                db.categoryDao().getAllCategories().associate {
                    it.id to it.name
                }
            }

            // 2️⃣ Загружаем транзакции
            val transactions = withContext(Dispatchers.IO) {
                db.transactionDao().getTransactionsByUser(userId)
            }

            // 3️⃣ Обновляем UI
            updateBalance(transactions)
            setupExpensesChart(transactions)
            setupIncomeChart(transactions)
        }
    }


    /** 🔸 Обновление данных баланса */
    private fun updateBalance(transactions: List<TransactionEntity>) {
        val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
        val balance = income - expense

        binding.tvIncome.text = "Доходы: +${income} ₽"
        binding.tvExpense.text = "Расходы: -${expense} ₽"
        binding.tvBalance.text = "Баланс: ${balance} ₽"
    }

    /** 🔸 Диаграмма расходов */
    private fun setupExpensesChart(transactions: List<TransactionEntity>) {
        val exp = transactions.filter { it.type == "expense" }

        if (exp.isEmpty()) {
            binding.pieExpenses.clear()
            binding.pieExpenses.setNoDataText("Нет данных")
            return
        }

        val grouped = exp.groupBy { it.categoryId }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val entries = grouped.map { PieEntry(it.value.toFloat(), categoryNames[it.key] ?: "Категория")
        }

        val colors = listOf(
            Color.parseColor("#FFCDD2"), // red pastel
            Color.parseColor("#F8BBD0"),
            Color.parseColor("#E1BEE7"),
            Color.parseColor("#D1C4E9"),
            Color.parseColor("#C5CAE9"),
            Color.parseColor("#BBDEFB")
        )

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.sliceSpace = 3f
        dataSet.valueTextSize = 12f

        binding.pieExpenses.data = PieData(dataSet)
        binding.pieExpenses.description.isEnabled = false
        binding.pieExpenses.setEntryLabelColor(Color.BLACK)
        binding.pieExpenses.setUsePercentValues(false)
        dataSet.valueFormatter = RubleValueFormatter()
        binding.pieExpenses.animateY(900, Easing.EaseInOutQuad)
        binding.pieExpenses.invalidate()
    }

    /** 🔸 Диаграмма доходов */
    private fun setupIncomeChart(transactions: List<TransactionEntity>) {
        val inc = transactions.filter { it.type == "income" }

        if (inc.isEmpty()) {
            binding.pieIncome.clear()
            binding.pieIncome.setNoDataText("Нет данных")
            return
        }

        val grouped = inc.groupBy { it.categoryId }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val entries = grouped.map { PieEntry(it.value.toFloat(), categoryNames[it.key] ?: "Категория")
        }

        val colors = listOf(
            Color.parseColor("#C8E6C9"), // green pastel
            Color.parseColor("#DCEDC8"),
            Color.parseColor("#F0F4C3"),
            Color.parseColor("#FFECB3"),
            Color.parseColor("#FFE0B2"),
            Color.parseColor("#FFCCBC")
        )

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.sliceSpace = 3f
        dataSet.valueTextSize = 12f

        binding.pieIncome.data = PieData(dataSet)
        binding.pieIncome.description.isEnabled = false
        binding.pieIncome.setEntryLabelColor(Color.BLACK)
        binding.pieIncome.setUsePercentValues(false)
        dataSet.valueFormatter = RubleValueFormatter()
        binding.pieIncome.animateY(900, Easing.EaseInOutQuad)
        binding.pieIncome.invalidate()
    }

    class RubleValueFormatter : ValueFormatter() {
        override fun getFormattedValue(value: Float): String {
            return "${value.toInt()} ₽"
        }
    }



}
