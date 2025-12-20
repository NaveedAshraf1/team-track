package com.track.team.auth


import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.extensions.ScreenExtensions.setStatusBarColor
import com.lymors.lycommons.extensions.StringExtensions.isValidEmail
import com.track.team.MainActivity
import com.track.team.R
import com.track.team.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.primary)

        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
            finish()
        }

        binding.forgotPassword.setOnClickListener {
            val email = binding.emailEdt.text.toString()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            } else {
                val intent = Intent(this@LoginActivity, ForgotPasswordActivity::class.java)
                intent.putExtra("email", email)
                startActivity(intent)
            }
        }

        binding.signUpTv.setOnClickListener {
            startActivity(Intent(this@LoginActivity, SignUpActivity::class.java))
        }

        binding.loginBtn.setOnClickListener {
            val dialog = ProgressDialog(this)
            dialog.setMessage("Please wait...")
            dialog.setCancelable(false)

            val email = binding.emailEdt.text.toString().trim()
            val password = binding.passwordEdt.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Please Enter Email", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (!email.isValidEmail()) {
                Toast.makeText(this, "Please Enter valid email address", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (password.isEmpty()) {
                Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else if (password.length < 6) {
                Toast.makeText(this, "Please enter strong password", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                dialog.show()
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this@LoginActivity, "Login successful", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this@LoginActivity, task.exception?.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                    }
            }
        }
    }
}
