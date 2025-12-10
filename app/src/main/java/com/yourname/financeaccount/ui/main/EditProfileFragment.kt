package com.yourname.financeaccount.ui.main

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.yourname.financeaccount.data.db.AppDatabase
import com.yourname.financeaccount.data.db.entities.UserEntity
import com.yourname.financeaccount.databinding.FragmentEditProfileBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase
    private var user: UserEntity? = null
    private var userId: Int = -1

    private var selectedPhotoUri: Uri? = null
    private var savedPhotoPath: String? = null   // <<< ВАЖНО: путь к локальному файлу

    // Выбор фото
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedPhotoUri = result.data?.data
            binding.ivPhotoPreview.setImageURI(selectedPhotoUri)

            // сохраняем в память → сохраняем путь
            selectedPhotoUri?.let {
                savedPhotoPath = saveImageToInternalStorage(it)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())
        userId = requireActivity().intent.getIntExtra("userId", -1)

        loadUser()

        binding.tvChangePhoto.setOnClickListener {
            pickPhoto()
        }

        binding.btnSaveChanges.setOnClickListener {
            saveChanges()
        }
    }

    private fun pickPhoto() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    private fun loadUser() {
        lifecycleScope.launch {
            user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }

            user?.let {
                binding.etName.setText(it.fullName)
                binding.etBirthDate.setText(convertDate(it.birthDate))
                binding.etPin.setText(it.pinCode)

                if (it.profilePhoto != null) {
                    savedPhotoPath = it.profilePhoto
                    binding.ivPhotoPreview.setImageURI(Uri.parse(it.profilePhoto))
                }
            }
        }
    }

    private fun saveChanges() {
        val u = user ?: return

        val updated = u.copy(
            fullName = binding.etName.text.toString(),
            pinCode = binding.etPin.text.toString(),
            birthDate = u.birthDate,
            profilePhoto = savedPhotoPath ?: u.profilePhoto  // <<< используем локальный файл!
        )

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                db.userDao().updateUser(updated)
            }
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    /** Сохранение фото во внутреннюю память (то же, что в RegisterFragment!) */
    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val context = requireContext()
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null

            val fileName = "avatar_edit_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)

            inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun convertDate(millis: Long): String =
        java.text.SimpleDateFormat("yyyy-MM-dd").format(millis)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
