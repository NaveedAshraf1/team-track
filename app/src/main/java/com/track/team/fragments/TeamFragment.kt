package com.track.team.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.team.databinding.FragmentTeamBinding
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.models.User
import com.lymors.team.databinding.ItemUserBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TeamFragment : Fragment() {

    private val firestoreViewModel: FirestoreViewModel by viewModels()
    private val binding by viewBinding(FragmentTeamBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels("users", User::class.java).collect { result ->
                if (result is MyResult.Success) {
                    binding.teamRecyclerView.setData(result.data, ItemUserBinding::inflate) { b, item, _ ->
                        b.userName.text = item.name
                        b.userEmail.text = item.email
                        b.userRole.text = "Role: ${item.role.capitalize()}"
                        b.root.setOnClickListener {
                            // TODO: Navigate to user details
                        }
                    }
                }
            }
        }

        binding.inviteMemberFab.setOnClickListener {
           showToast( "Invite new member")
        }
    }

    private fun setupRecyclerView() {
        binding.teamRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }
}
