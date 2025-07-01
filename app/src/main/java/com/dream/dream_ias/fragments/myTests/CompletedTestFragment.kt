package com.dream.dream_ias.fragments.myTests

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.activity.results.ResultsActivity
import com.dream.dream_ias.activity.solution.SolutionForContestActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.MyTestMainFragListRes
import com.dream.dream_ias.databinding.FragmentCompletedTestBinding
import com.dream.dream_ias.databinding.ItemCompletedTestBinding
import com.dream.dream_ias.fragments.BaseFragment
import com.dream.dream_ias.model.Contest
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel

class CompletedTestFragment : BaseFragment<FragmentCompletedTestBinding>() {
    private lateinit var adapter: CompletedAdapter
    private var completed_examId: String = ""
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun getLayout(): FragmentCompletedTestBinding {
        return FragmentCompletedTestBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            completed_examId = arguments?.getString("test_completed_exam_id") ?: ""
            println("=====completed$completed_examId")
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }

    private fun myContestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        //viewModel._getMyContest(token, "completed", completed_examId, null)

        viewModel._getMyContestCompleted(token, completed_examId)
    }

    private fun observer() {
//        viewModel._getMyContestLiveData.observe(this) {
//            when (it) {
//                is Resource.Loading -> {
//                    Loaders.show(requireContext())
//                    Log.d("TAG", "observer: Loading")
//                }
//
//                is Resource.Success -> {
//                    Loaders.hide()
//                    if (it.value?.status == Constants.SUCCESS) {
//                        adapter = CompletedAdapter()
//                        binding.rvList.adapter = adapter
//                        adapter.set(it.value.data?.result!!)
//                        if (!it.value.data?.result!!.isNullOrEmpty()) {
//                            /*App.app.prefManager.contestId =
//                                it.value.data?.result?.get(0)?.contestId ?: ""
//                            App.app.prefManager.linkVideoSolution =
//                                it.value.data?.result?.get(0)?.questionsData?.solution?.link ?: ""
//                            App.app.prefManager.pdfSolution =
//                                it.value.data?.result?.get(0)?.questionsData?.solution?.pdf ?: ""*/
//                            binding.rvList.visibility = View.VISIBLE
//                            binding.lottieEmpty.visibility = View.GONE
//                        } else {
//                            binding.rvList.visibility = View.INVISIBLE
//                            binding.lottieEmpty.visibility = View.VISIBLE
//                        }
//
//                    } else {
//                        Loaders.hide()
//                        binding.rvList.visibility = View.INVISIBLE
//                        binding.lottieEmpty.visibility = View.VISIBLE
//                        CommonUtil.showSnackBar(
//                            requireContext(),
//                            it.value?.message.toString(),
//                            android.R.color.holo_red_light
//                        )
//                    }
//                }
//
//                is Resource.Failure -> {
//                    Loaders.hide()
//                    binding.rvList.visibility = View.INVISIBLE
//                    binding.lottieEmpty.visibility = View.VISIBLE
//                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
//                }
//
//                else -> {
//                    Loaders.hide()
//                    binding.rvList.visibility = View.INVISIBLE
//                    binding.lottieEmpty.visibility = View.VISIBLE
//                    CommonUtil.showSnackBar(
//                        requireContext(),
//                        "Something Went Wrong",
//                        android.R.color.holo_red_light
//                    )
//                }
//            }
//        }

        viewModel._getMyContestCompletedLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        adapter = CompletedAdapter()
                        binding.rvList.adapter = adapter
                        adapter.set(it.value.data)
                        if (!it.value.data.isNullOrEmpty()) {
                            /*App.app.prefManager.contestId =
                                it.value.data?.result?.get(0)?.contestId ?: ""
                            App.app.prefManager.linkVideoSolution =
                                it.value.data?.result?.get(0)?.questionsData?.solution?.link ?: ""
                            App.app.prefManager.pdfSolution =
                                it.value.data?.result?.get(0)?.questionsData?.solution?.pdf ?: ""*/
                            binding.rvList.visibility = View.VISIBLE
                            binding.lottieEmpty.visibility = View.GONE
                        } else {
                            binding.rvList.visibility = View.INVISIBLE
                            binding.lottieEmpty.visibility = View.VISIBLE
                        }

                    } else {
                        Loaders.hide()
                        binding.rvList.visibility = View.INVISIBLE
                        binding.lottieEmpty.visibility = View.VISIBLE
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    binding.rvList.visibility = View.INVISIBLE
                    binding.lottieEmpty.visibility = View.VISIBLE
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    binding.rvList.visibility = View.INVISIBLE
                    binding.lottieEmpty.visibility = View.VISIBLE
                    CommonUtil.showSnackBar(
                        requireContext(),
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }

        }

    }

    class CompletedAdapter : BaseAdapter<Contest>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return OngoingViewHolder(
                ItemCompletedTestBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as CompletedAdapter.OngoingViewHolder).apply {
                binding.tvTitle.text = get(absoluteAdapterPosition).testTitle?:""
                // binding.tvBottomTitle.visibility = View.GONE // Not present in UI, removed
                // binding.textView80.text = "MEGA ₹ 1.2 Lakhs" // Prize amount not available from backend, commented out
                // binding.tvBottomQuestion.text = "30 MCQs" // MCQ count not available from backend, commented out
                binding.tvContestCount.text =
                    "${get(absoluteAdapterPosition).totalContestCount} Contests"
            }
        }

        inner class OngoingViewHolder(val binding: ItemCompletedTestBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {
                binding.btnContinue.setOnClickListener {
                    /*it.context.startActivity(
                        Intent(
                            it.context,
                            SolutionForContestActivity::class.java
                        ).putExtra("from","my_test_main_completed")
                    )*/
                    App.app.prefManager.testId =
                        get(absoluteAdapterPosition)?.testId.toString()?: ""
//                    App.app.prefManager.linkVideoSolution =
//                        get(absoluteAdapterPosition)?.questionsData?.solution?.link ?: ""
//                    App.app.prefManager.pdfSolution =
//                        get(absoluteAdapterPosition)?.questionsData?.solution?.pdf ?: ""
                    it.context.startActivity(
                        Intent(
                            it.context,
                            ResultsActivity::class.java
                        ).putExtra("from", "tests").putExtra("testId" ,get(absoluteAdapterPosition)?.testId.toString() )
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            myContestList()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)

        }
    }

}
