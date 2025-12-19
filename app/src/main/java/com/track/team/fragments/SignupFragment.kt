package com.track.team.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.lymors.lycommons.data.viewmodels.AuthViewModel
import com.lymors.team.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignupFragment : Fragment() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_signup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Assume binding is used
        // binding.signupButton.setOnClickListener {
        //     val email = binding.emailEditText.text.toString()
        //     val password = binding.passwordEditText.text.toString()
        //     val name = binding.nameEditText.text.toString()
        //     lifecycleScope.launch {
        //         val result = authViewModel.signUpWithEmailAndPassword(email, password)
        //         if (result is com.lymors.lycommons.utils.MyResult.Success) {
        //             // Save user to Firestore
        //             // Then navigate to dashboard
        //             findNavController().navigate(R.id.action_signupFragment_to_dashboardFragment)
        //         } else {
        //             // Show error
        //         }
        //     }
        // }

        // binding.loginButton.setOnClickListener {
        //     findNavController().navigate(R.id.action_signupFragment_to_loginFragment)
        // }
    }
}
