package com.track.team.auth

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.setStatusBarColor
import com.lymors.lycommons.extensions.StringExtensions.isValidEmail
import com.lymors.lycommons.utils.MyExtensions.showToast
import com.track.team.MainActivity
import com.track.team.R
import com.track.team.databinding.ActivitySignupBinding
import com.track.team.models.UserModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.primary)

        binding.loginBtn.setOnClickListener {
            startActivity(Intent(this@SignUpActivity, LoginActivity::class.java))
            finish()
        }

        binding.signUpBtn.setOnClickListener {
            val dialog = ProgressDialog(this)
            dialog.setMessage("Please wait...")
            dialog.setCancelable(false)

            val name = binding.nameEdt.text.toString().trim()
            val email = binding.emailEdt.text.toString().trim()
            val password = binding.passwordEdt.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter Name", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (email.isEmpty()) {
                Toast.makeText(this, "Enter Email", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (password.isEmpty()) {
                Toast.makeText(this, "Enter Password", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (!email.isValidEmail()) {
                Toast.makeText(this, "Enter correct Email", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (password.length < 6) {
                Toast.makeText(this, "Password should not be less than 6 characters", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                dialog.show()
                FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            lifecycleScope.launch {
                                withContext(Dispatchers.IO) {
                                    try {
                                        createUser(name, email, dialog, "Signup successful")
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            dialog.dismiss()
                                            showToast(e.message.toString())
                                        }
                                    }
                                }
                            }
                        } else {
                            dialog.dismiss()
                            showToast(task.exception?.message ?: "Signup failed")
                        }
                    }
            }
        }
    }

    private suspend fun createUser(
        name: String,
        email: String,
        dialog: ProgressDialog,
        successMessage: String
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        if (uid.isBlank()) {
            throw IllegalStateException("Signup failed: missing user")
        }

        val user = UserModel(
            key = uid,
            name = name,
            email = email,
        )

       var result =  firestoreViewModel.uploadAnyModel(MyPaths.usersPath , user)
        result.whenSuccess {
            dialog.dismiss()
            Toast.makeText(this@SignUpActivity, successMessage, Toast.LENGTH_SHORT).show()
            startActivity(Intent(this@SignUpActivity, MainActivity::class.java))
            finish()
        }

        result.whenError {
            dialog.dismiss()
            Toast.makeText(this@SignUpActivity, it.message.toString(), Toast.LENGTH_SHORT).show()
        }

    }
}
