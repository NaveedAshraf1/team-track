package com.track.team.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.R
import com.track.team.databinding.ItemUserBinding
import com.track.team.models.UserModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UserSelectionBottomSheet : BottomSheetDialogFragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    private var onUserSelected: ((UserModel) -> Unit)? = null

    companion object {
        fun newInstance(onUserSelected: (UserModel) -> Unit): UserSelectionBottomSheet {
            val fragment = UserSelectionBottomSheet()
            fragment.onUserSelected = onUserSelected
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvUsers)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadUsers(recyclerView)
    }

    private fun loadUsers(recyclerView: RecyclerView) {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.usersPath, UserModel::class.java)
                .collect { result ->
                    result.whenSuccess { list ->
                        recyclerView.setData(list, ItemUserBinding::inflate) { b, item, _ ->
                            b.userName.text = item.name
                            b.userEmail.text = item.email
                            b.userRole.text = ""

                            b.root.setOnClickListener {
                                onUserSelected?.invoke(item)
                                dismiss()
                            }
                        }
                    }
                    result.whenError {
                        dismiss()
                    }
                }
        }
    }
}
