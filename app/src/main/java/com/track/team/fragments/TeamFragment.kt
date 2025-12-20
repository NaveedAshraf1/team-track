package com.track.team.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.databinding.FragmentTeamBinding
import com.track.team.databinding.ItemUserBinding
import com.track.team.objects.MyPaths
import com.track.team.models.UserModel
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TeamFragment : Fragment() {


    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel
    private val binding by viewBinding(FragmentTeamBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)

        setupRecyclerView()

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.usersPath, UserModel::class.java).collect { result ->
                result.whenSuccess { users ->
                    binding.teamRecyclerView.setData(users, ItemUserBinding::inflate) { b, item, _ ->
                        b.userName.text = item.name
                        b.userEmail.text = item.email
                        b.root.setOnClickListener {
                            // TODO: Navigate to user details
                        }
                    }
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("TeamFragment", "loadUsers: ${it.message.toString()}")
                }
            }
        }
    }

    private fun setupRecyclerView() {
        binding.teamRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }
}
