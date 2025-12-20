package com.track.team.activities

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.utils.MyExtensions.showToast
import com.lymors.lycommons.utils.MyResult
import com.track.team.databinding.ActivityCreateProjectBinding
import com.track.team.models.ProjectModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CreateProjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateProjectBinding
    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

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

        val dialog = ProgressDialog(this)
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
            dialog.dismiss()
            result.whenSuccess {
                showToast("Project created successfully")
                finish()
            }
            result.whenError {
                Log.i("CreateProjectActivity", "createProject: ${it.message.toString()}")
                showToast(it.message.toString())
            }
        }
    }
}
