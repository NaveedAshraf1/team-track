package com.track.team.fragments

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.track.team.databinding.FragmentCreateProjectBinding
import com.track.team.models.ProjectModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CreateProjectFragment : Fragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel
    private val binding by viewBinding(FragmentCreateProjectBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)

        binding.saveProjectButton.setOnClickListener {
            createProject()
        }
    }

    private fun createProject() {
        val name = binding.projectNameEdit.text.toString().trim()
        val description = binding.projectDescriptionEdit.text.toString().trim()

        if (name.isEmpty()) {
            showToast("Project name is required")
            return
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            showToast("User not logged in")
            return
        }

        val dialog = ProgressDialog(requireContext())
        dialog.setMessage("Creating project...")
        dialog.setCancelable(false)
        dialog.show()

        val project = ProjectModel(
            name = name,
            description = description,
            createdBy = currentUser.uid.toString(),
        )

        lifecycleScope.launch {
            val result = firestoreViewModel.uploadAnyModel(MyPaths.projectsPath, project)
           result.whenSuccess {
                dialog.dismiss()
                showToast("Project created successfully")
                findNavController().navigateUp()
            }
           result.whenError{
               dialog.dismiss()
               Log.i("TAG", "createProject: ${it.message.toString()}")
                showToast(it.message.toString())
            }
        }
    }
}
