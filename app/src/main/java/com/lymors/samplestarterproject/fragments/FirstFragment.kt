package com.lymors.samplestarterproject.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.lymors.lycommons.data.viewmodels.MainViewModel
import com.lymors.lycommons.utils.Utils.setData
import com.lymors.samplestarterproject.UserModel
import com.lymors.samplestarterproject.databinding.FragmentFirstBinding
import com.lymors.samplestarterproject.databinding.SampleRowUsersBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FirstFragment : Fragment() {
    private lateinit var binding: FragmentFirstBinding
    private var userModels = listOf<UserModel>()

    @Inject
    lateinit var mainViewModel: MainViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFirstBinding.inflate(inflater, container, false)
        lifecycleScope.launch {
            // Fetch all restaurants
            mainViewModel.collectAnyModels("users", UserModel::class.java).collect { users ->
                userModels = users.ifEmpty { getDummyData() }
                setRecyclerView(userModels)
            }
        }
        return binding.root
    }

    private fun setRecyclerView(list: List<UserModel>) {
          binding.recyclerview.setData(list, SampleRowUsersBinding::inflate) { binding, item, position ->
                binding.name.text = item.name
                Log.i("TAG","position:$position")
          }
    }


    private fun getDummyData(): List<UserModel>{
        return listOf(
            UserModel("Haris"),
            UserModel("Naran"),
            UserModel("Ali"),
            UserModel("Ahmed"),
            UserModel("Ali"),
            UserModel("Ahmed"),
            UserModel("Ali"),
            UserModel("Ahmed"),)
    }

}
