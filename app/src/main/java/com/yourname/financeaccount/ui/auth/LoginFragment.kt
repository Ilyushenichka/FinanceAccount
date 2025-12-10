package com.yourname.financeaccount.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.yourname.financeaccount.R
import com.yourname.financeaccount.data.db.AppDatabase
import com.yourname.financeaccount.data.db.entities.UserEntity
import com.yourname.financeaccount.databinding.FragmentLoginBinding
import com.yourname.financeaccount.ui.auth.adapters.UserSpinnerAdapter
import com.yourname.financeaccount.ui.main.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.AdapterView
import androidx.navigation.fragment.findNavController


class LoginFragment : Fragment() {

    private lateinit var binding: FragmentLoginBinding
    private lateinit var db: AppDatabase
    private var userList = listOf<UserEntity>()
    private var selectedUser: UserEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())

        loadUsers()
        setupRegisterButton()
        setupPinListener()
    }

    /** Загружаем список пользователей из БД */
    private fun loadUsers() {
        lifecycleScope.launch {
            userList = withContext(Dispatchers.IO) {
                db.userDao().getAllUsers()
            }

            if (userList.isEmpty()) {
                binding.etPin.visibility = View.GONE
                return@launch
            }

            val adapter = UserSpinnerAdapter(requireContext(), userList)
            binding.spUserList.adapter = adapter

            binding.spUserList.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        selectedUser = userList[position]
                        binding.etPin.visibility = View.VISIBLE
                        binding.etPin.text.clear()
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        selectedUser = null
                        binding.etPin.visibility = View.GONE
                    }
                }

        }
    }

    /** Обработка кнопки регистрации */
    private fun setupRegisterButton() {
        binding.tvGoRegister.setOnClickListener {
            requireActivity().supportFragmentManager
                .findFragmentById(R.id.authNavHost)
                ?.findNavController()
                ?.navigate(R.id.action_login_to_register)
        }
    }

    /** Проверяем PIN после ввода 4 цифр */
    private fun setupPinListener() {
        binding.etPin.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s?.length == 4) {
                    checkPin(s.toString())
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    /** Проверка PIN-кода */
    private fun checkPin(input: String) {
        val user = selectedUser ?: return

        if (input == user.pinCode) {
            Toast.makeText(requireContext(), "Добро пожаловать, ${user.fullName}", Toast.LENGTH_SHORT).show()
            openMainActivity(user.id)
        } else {
            Toast.makeText(requireContext(), "Неверный PIN-код", Toast.LENGTH_SHORT).show()
            binding.etPin.text.clear()
        }
    }

    /** Переход на основное окно */
    private fun openMainActivity(userId: Int) {
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.putExtra("userId", userId)
        startActivity(intent)
        requireActivity().finish()
    }
}
