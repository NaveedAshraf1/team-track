package com.track.team.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ContextExtensions
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.track.team.models.Project
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.*

@AndroidEntryPoint
class CreateProjectFragment : Fragment() {

    private val firestoreViewModel: FirestoreViewModel by viewModels()
    private val binding by viewBinding(FragmentCreateProjectBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.saveProjectButton.setOnClickListener {
            createProject()
        }
    }

    private fun createProject() {
        val name = binding.projectNameEdit.text.toString().trim()
        val description = binding.projectDescriptionEdit.text.toString().trim()

        if (name.isEmpty()) {
            ContextExtensions.showToast(requireContext(), "Project name is required")
            return
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            ContextExtensions.showToast(requireContext(), "User not logged in")
            return
        }

        val project = Project(
            name = name,
            description = description,
            createdBy = currentUser.uid,
            teamMemberIds = listOf(currentUser.uid) // Add creator as member
        )

        lifecycleScope.launch {
            val result = firestoreViewModel.uploadAnyModel("projects", project)
            if (result is MyResult.Success) {
                ContextExtensions.showToast(requireContext(), "Project created successfully")
                findNavController().navigateUp()
            } else {
                ContextExtensions.showToast(requireContext(), "Failed to create project")
            }
        }
    }
}
