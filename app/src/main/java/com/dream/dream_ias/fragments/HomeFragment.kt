package com.dream.dream_ias.fragments

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.apiResponse.ExamNameListRes
import com.dream.dream_ias.databinding.FragmentHomeBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class HomeFragment : BaseFragment<FragmentHomeBinding>() {
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private var list = ArrayList<ExamNameListRes.Data.Result>()

    override fun getLayout(): FragmentHomeBinding {
        return FragmentHomeBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            binding.viewPager.isUserInputEnabled = false
            examCategoryList()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} ${e.message}")
        }
    }

    private fun examCategoryList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._exam_CategoryList(token)
    }

    private fun observer() {
        viewModel._examcategoryList.observe(viewLifecycleOwner) {
            if (lifecycle.currentState == Lifecycle.State.RESUMED) {
                when (it) {
                    is Resource.Loading -> {
                        Log.d("TAG", "observer: Loading")
                    }
                    is Resource.Success -> {
                        if (it.value?.status == Constants.SUCCESS) {
                            list.clear()
                            list.addAll(it.value.data?.result!!)
                            binding.viewPager.adapter = ViewPagerAdapter()

                            TabLayoutMediator(
                                binding.tabLayout,
                                binding.viewPager
                            ) { tab, position ->
                                tab.text = list[position].examName
                            }.attach()

                            // Retrieve saved position and set the selected tab
                            val selectedTabPosition = App.app.prefManager.selectedTab
                            val safePosition = if (selectedTabPosition in list.indices) selectedTabPosition else 0
                            binding.viewPager.post {
                                binding.viewPager.setCurrentItem(safePosition, false)
                            }

                            // Save the selected tab position when a tab is selected
                            binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                                override fun onTabSelected(tab: TabLayout.Tab?) {
                                    tab?.let {
                                        App.app.prefManager.selectedTab = it.position

                                        //saveSelectedTabPosition(it.position)
                                    }
                                }

                                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                                override fun onTabReselected(tab: TabLayout.Tab?) {}
                            })

                        } else {
                            CommonUtil.showSnackBar(
                                requireContext(),
                                it.value?.message.toString(),
                                android.R.color.holo_red_light
                            )
                        }
                    }
                    is Resource.Failure -> {
                        ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                    }
                    else -> {
                        CommonUtil.showSnackBar(
                            requireContext(),
                            "Something Went Wrong",
                            android.R.color.holo_red_light
                        )
                    }
                }
            }
        }
    }

    inner class ViewPagerAdapter : FragmentStateAdapter(requireActivity()) {
        override fun getItemCount(): Int {
            return list.size
        }

        override fun createFragment(position: Int): Fragment {
            return SubHomeFragment().apply {
                arguments = Bundle().apply {
                    putString("id", list[position]._id)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Uncomment if you want to re-fetch the data every time
        // examCategoryList()
        val selectedTabPosition = App.app.prefManager.selectedTab
        binding.viewPager.post {
            binding.viewPager.setCurrentItem(selectedTabPosition, false)
        }
    }
}
