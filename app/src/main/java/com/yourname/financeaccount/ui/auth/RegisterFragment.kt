package com.yourname.financeaccount.ui.auth

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.yourname.financeaccount.data.db.AppDatabase
import com.yourname.financeaccount.data.db.entities.UserEntity
import com.yourname.financeaccount.databinding.FragmentRegisterBinding
import com.yourname.financeaccount.ui.main.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.io.File
import java.io.FileOutputStream

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase

    private var selectedPhotoUri: Uri? = null
    private var savedPhotoPath: String? = null   // ✅ путь к локальному файлу аватара

    // Галерея
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {

            selectedPhotoUri = result.data?.data
            binding.imageProfile.setImageURI(selectedPhotoUri)

            // ✅ Сохраняем фото во внутреннюю память
            selectedPhotoUri?.let { uri ->
                savedPhotoPath = saveImageToInternalStorage(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())

        binding.tvChoosePhoto.setOnClickListener { pickPhoto() }
        binding.btnCreate.setOnClickListener { createProfile() }
    }

    /** Открытие галереи */
    private fun pickPhoto() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    /** Создание профиля */
    private fun createProfile() {
        val fullName = binding.etFullName.text.toString().trim()
        val birthDateText = binding.etBirthDate.text.toString().trim()
        val pin = binding.etPin.text.toString().trim()

        if (fullName.isEmpty() || birthDateText.isEmpty() || pin.length != 4) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        dateFormat.isLenient = false

        val birthDateMillis = try {
            val date = dateFormat.parse(birthDateText)
            if (date != null && date.time <= System.currentTimeMillis()) date.time else null
        } catch (e: Exception) {
            null
        }

        if (birthDateMillis == null) {
            Toast.makeText(
                requireContext(),
                "Введите корректную дату рождения (гггг-мм-дд)",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val newUser = UserEntity(
            fullName = fullName,
            birthDate = birthDateMillis,
            pinCode = pin,
            profilePhoto = savedPhotoPath   // ✅ ВАЖНО: сохраняем файл, а не content:// URI
        )

        lifecycleScope.launch {
            val userId = withContext(Dispatchers.IO) {
                db.userDao().insertUser(newUser)
            }

            Toast.makeText(requireContext(), "Профиль создан!", Toast.LENGTH_SHORT).show()
            openMainActivity(userId.toInt())
        }
    }

    /** Сохраняем фото во внутреннюю память */
    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val context = requireContext()
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null

            val fileName = "avatar_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)

            inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath   // ← именно это сохраняем в БД
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** Автоматический вход после регистрации */
    private fun openMainActivity(userId: Int) {
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.putExtra("userId", userId)
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
