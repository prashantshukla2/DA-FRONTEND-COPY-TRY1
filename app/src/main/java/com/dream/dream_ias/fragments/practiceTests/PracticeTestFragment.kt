package com.dream.dream_ias.fragments.practiceTests

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.R
import com.dream.dream_ias.apiResponse.ExamNameListRes
import com.dream.dream_ias.databinding.DialogInsufficientFundsBinding
import com.dream.dream_ias.databinding.FragmentPracticeTestBinding
import com.dream.dream_ias.fragments.BaseFragment
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class PracticeTestFragment : BaseFragment<FragmentPracticeTestBinding>() {
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private var list = ArrayList<ExamNameListRes.Data.Result>()
    private var iddd: String? = ""
    override fun getLayout(): FragmentPracticeTestBinding {
        return FragmentPracticeTestBinding.inflate(layoutInflater)
    }

    private fun examCategoryList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._exam_CategoryList(token)
    }

    private fun myTestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._myTest(token, iddd ?: "")
    }

    private fun observer() {
        viewModel._examcategoryList.observe(this) {
            if (lifecycle.currentState == Lifecycle.State.RESUMED)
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
                            binding.viewPager.post {
                                binding.viewPager.setCurrentItem(selectedTabPosition, false)
                            }

                            // Save the selected tab position when a tab is selected
                            binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                                override fun onTabSelected(tab: TabLayout.Tab?) {
                                    tab?.let {
                                        App.app.prefManager.selectedTab = it.position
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

                    is Resource.Error -> {
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.throwable?.getError(requireContext())?.message.toString(),
                            R.color.red
                        )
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
        viewModel._myTestLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    // Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    // Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        App.app.prefManager.isPracticeSubS = it.value.data?.subscribed == true
                        println("======testPrr${it.value.data?.subscribed}")

                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            binding.viewPager.isUserInputEnabled = false
            /*examCategoryList()
            myTestList()
            observer()*/
            /*binding.viewPager.adapter = ViewPagerAdapter()*/
            /*binding.viewPager.isUserInputEnabled = false
        binding.viewPager.offscreenPageLimit = 1*/

            /*TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "IAS"
                1 -> "RAS"
                2 -> "UPPCS"
                3 -> "BPSC"
                4 -> "MPSC"
                else -> "UPSC"
            }
        }.attach()*/
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

    private fun showInsufficientFundsDialog(desc: String) {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogInsufficientFundsBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.setCancelable(true)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.tvMessage.text = desc
        dialogBinding.btnAddMoney.text = "Okay"
        dialogBinding.btnAddMoney.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    inner class ViewPagerAdapter : FragmentStateAdapter(requireActivity()) {
        override fun getItemCount(): Int {
            return list.size
        }

        override fun createFragment(position: Int): Fragment {
            return SubPracticeTestFragment().apply {
                arguments = Bundle().apply {
                    iddd = list.get(position)._id ?: ""
                    putString("practice_examId", list.get(position)._id)
                    putString("examName", list[position].examName ?: "")
                }
            }
        }

    }

    override fun onResume() {
        super.onResume()
        /*examCategoryList()
        myTestList()*/
        showInsufficientFundsDialog("Coming Soon!")
        val selectedTabPosition = App.app.prefManager.selectedTab
        binding.viewPager.post {
            binding.viewPager.setCurrentItem(selectedTabPosition, false)
        }
    }


}