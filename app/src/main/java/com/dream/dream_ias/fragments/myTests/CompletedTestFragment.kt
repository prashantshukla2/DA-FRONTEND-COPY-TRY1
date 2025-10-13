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
import com.dream.dream_ias.model.Contestt
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlin.math.roundToInt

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
                        Log.d("CompletedTestFragment", "Received data: ${it.value?.data?.size} contests")
                        it.value?.data?.forEachIndexed { index, contest ->
                            Log.d("CompletedTestFragment", "Contest $index: contestName='${contest.contestName}', testTitle='${contest.testTitle}', contestId='${contest.contestId}'")
                        }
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

    class CompletedAdapter : BaseAdapter<Contestt>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return OngoingViewHolder(
                ItemCompletedTestBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            try {
                (holder as CompletedAdapter.OngoingViewHolder).apply {
                    val item = get(position)
                    Log.d("CompletedAdapter", "Contest at position $position: contestName='${item.contestName}', testTitle='${item.testTitle}', contestId='${item.contestId}'")
                    
                    // tvTitle -> testTitle
                    binding.tvTitle.text = item.contestName ?: item.testTitle ?: "Contest ${position + 1}"
                    
                    // tvContestCount -> totalContestCount
                    val contestCount = item.totalContestCount ?: 1
                    binding.tvContestCount.text = if (contestCount == 1) "$contestCount Contest" else "$contestCount Contests"
                    
                    // tvTimeLeft -> "Completed"
                    binding.tvTimeLeft.text = "Completed"
                    
                    // tvTime -> testDate + startTime (format: "12 Oct 2025, 06:10 pm")
                    binding.tvTime.text = item.testDate?.let { dateStr ->
                        try {
                            // Parse ISO date and format as "12 Oct 2025"
                            val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.ENGLISH)
                            val outputFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH)
                            val date = inputFormat.parse(dateStr)
                            val formattedDate = date?.let { outputFormat.format(it) } ?: dateStr
                            
                            // Append startTime if available (format: "5:44 PM" -> "05:44 pm")
                            if (!item.startTime.isNullOrEmpty()) {
                                "$formattedDate, ${item.startTime.lowercase()}"
                            } else {
                                formattedDate
                            }
                        } catch (e: Exception) {
                            // Fallback: try to extract just the date part if parsing fails
                            try {
                                val fallbackFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ENGLISH)
                                val outputFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH)
                                val date = fallbackFormat.parse(dateStr.substring(0, 10))
                                val formattedDate = date?.let { outputFormat.format(it) } ?: dateStr
                                
                                // Append startTime if available
                                if (!item.startTime.isNullOrEmpty()) {
                                    "$formattedDate, ${item.startTime.lowercase()}"
                                } else {
                                    formattedDate
                                }
                            } catch (e: Exception) {
                                // Last fallback - show raw date with time if available
                                if (!item.startTime.isNullOrEmpty()) {
                                    "$dateStr, ${item.startTime.lowercase()}"
                                } else {
                                    dateStr
                                }
                            }
                        }
                    } ?: ""
                    
                    // tvDesi -> testSubtitle
                    binding.tvDesi.text = item.testSubtitle ?: ""
                    
                    // textView80 -> prize amount with dynamic prize type using sumOfAllPrizeAmount
                    val prizeTypeText = when (item.prizeType?.lowercase()) {
                        "dreamcandidate" -> "DREAM"
                        "crosscutoff" -> "CUTOFF"
                        "custom" -> "CUSTOM"
                        "mega" -> "MEGA"
                        else -> "MEGA" // Default to MEGA if not specified
                    }
                    val prizeAmount = item.sumOfAllPrizeAmount ?: item.prize ?: 0
                    binding.textView80.text = "$prizeTypeText ₹ ${formatAmount(prizeAmount)}"

                }
            } catch (e: Exception) {
                Log.e("CompletedAdapter", "Error in onBindViewHolder: ${e.message}")
            }
        }

        inner class OngoingViewHolder(val binding: ItemCompletedTestBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {
                binding.btnContinue.setOnClickListener {
                    try {
                        val position = absoluteAdapterPosition
                        if (position >= 0 && position < itemCount) {
                            val item = get(position)
                            App.app.prefManager.testId = item.testId ?: ""
                            it.context.startActivity(
                                Intent(
                                    it.context,
                                    ResultsActivity::class.java
                                ).putExtra("from", "tests").putExtra("testId", item.testId)
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("CompletedAdapter", "Error in button click: ${e.message}")
                    }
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
