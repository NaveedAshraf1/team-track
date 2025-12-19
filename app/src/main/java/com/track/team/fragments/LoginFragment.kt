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
class LoginFragment : Fragment() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Assume binding is used
        // binding.loginButton.setOnClickListener {
        //     val email = binding.emailEditText.text.toString()
        //     val password = binding.passwordEditText.text.toString()
        //     lifecycleScope.launch {
        //         val result = authViewModel.signInWithEmailAndPassword(email, password)
        //         if (result is com.lymors.lycommons.utils.MyResult.Success) {
        //             findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
        //         } else {
        //             // Show error
        //         }
        //     }
        // }

        // binding.signupButton.setOnClickListener {
        //     findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
        // }
    }
}
