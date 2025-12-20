package com.track.team.auth

import android.app.ProgressDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.track.team.R
import com.track.team.databinding.ActivityForgotPasswordBinding
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.extensions.ScreenExtensions.setStatusBarColor
import com.lymors.lycommons.extensions.StringExtensions.isValidEmail

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.primary)

        val email = intent.getStringExtra("email").orEmpty()
        binding.emailEdt.setText(email)

        binding.resetBtn.setOnClickListener {
            val dialog = ProgressDialog(this)
            dialog.setMessage("Please wait...")
            dialog.setCancelable(false)

            val emailInput = binding.emailEdt.text.toString().trim()

            if (emailInput.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
            } else if (!emailInput.isValidEmail()) {
                Toast.makeText(this, "Please enter valid email", Toast.LENGTH_SHORT).show()
            } else {
                dialog.show()
                FirebaseAuth.getInstance().sendPasswordResetEmail(emailInput)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this@ForgotPasswordActivity, "Reset email sent", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                            finish()
                        } else {
                            Toast.makeText(this@ForgotPasswordActivity, task.exception?.message ?: "Failed to send reset email", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                    }
            }
        }
    }
}
