package com.dream.dream_ias.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.activity.ContestsListActivity
import com.dream.dream_ias.activity.InformationActivity
import com.dream.dream_ias.activity.testInfo.InstructionActivity
import com.dream.dream_ias.activity.testInfo.TestInfoActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.TestContestListRes
import com.dream.dream_ias.databinding.FragmentMyContestsListBinding
import com.dream.dream_ias.databinding.ItemMyContestListBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.CommonUtil.showTooltip
import com.dream.dream_ias.viewModel.AuthViewModel

class MyContestsFragment : BaseFragment<FragmentMyContestsListBinding>() {
    private lateinit var adapter: ContestsListAdapter
    private var examId: String = ""
    private var contestId: String = ""
    private val finalTime: String = ""
    var contestList: ArrayList<TestContestListRes.Data.Result>? = ArrayList()
    private val activity: ContestsListActivity by lazy {
        requireActivity() as ContestsListActivity
    }
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun getLayout(): FragmentMyContestsListBinding {
        return FragmentMyContestsListBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            examId = arguments?.getString("examId").toString()
            contestId = arguments?.getString("contestId").toString()
            println("=======examId$examId")
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
        binding.btnStartTest.setOnClickListener {
            // Start the test for the joined contest (assuming all contests are for the same test)
            contestList?.firstOrNull()?.let { contest ->
                val context = requireContext()
                val intent = Intent(context, InstructionActivity::class.java)
                intent.putExtra("finalTime", contest.testDuration ?: "")
                intent.putExtra("videoTime", contest.liveStreaming ?: "")
                intent.putExtra("videoAvailabe", contest.liveStreaming ?: "")
                intent.putExtra("contestId", contest._id)
                context.startActivity(intent)
                App.app.prefManager.contestId = contest._id ?: ""
                App.app.prefManager.testId = contest.testId ?: ""
                App.app.prefManager.questionId = contest.quesPaperId ?: ""
                App.app.prefManager.userId = ""
            }
        }
    }

    private fun myContestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        // Use the same API call as ContestsListFragment to get TestContestListRes data
        viewModel._myTestContest(token, contestId)
    }

    private fun observer() {
        viewModel._myTestContestLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        adapter = ContestsListAdapter()
                        binding.rvList.adapter = adapter
                        adapter.set(it.value.data?.result!!)

                        activity.binding.tabLayout.getTabAt(1)
                            ?.setText("My Contest (${it.value.data?.result?.size ?: 0})")
                        if (it.value.data?.result!!.isEmpty()) {
                            binding.lottieEmpty.visibility = View.VISIBLE
                            binding.rvList.visibility = View.GONE
                        } else {
                            binding.lottieEmpty.visibility = View.GONE
                            binding.rvList.visibility = View.VISIBLE
                            contestList = it.value.data?.result
                        }

                    } else {
                        binding.lottieEmpty.visibility = View.VISIBLE
                        binding.rvList.visibility = View.GONE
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
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.rvList.visibility = View.GONE
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.rvList.visibility = View.GONE
                    CommonUtil.showSnackBar(
                        requireContext(),
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }
    }

    class ContestsListAdapter : BaseAdapter<TestContestListRes.Data.Result>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ViewHolder(
                ItemMyContestListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as ContestsListAdapter.ViewHolder).apply {
                binding.tvTitle.text = get(absoluteAdapterPosition).testTitle ?: ""
                if ((get(absoluteAdapterPosition).entryFee?.entryFee) == 0) {
                    binding.tvEntry.text = "Free Contest"
                } else {
                    binding.tvEntry.text = "Fee"
                }
                binding.tvOfferPrice.text = "₹${get(absoluteAdapterPosition).entryFee?.entryFee ?: 0}"

                binding.tvBottomQuestion.text =
                    "${get(absoluteAdapterPosition).questions ?: 0} Questions"
                binding.tvBottomTime.text =
                    "${get(absoluteAdapterPosition).duration ?: ""}"

                if (get(absoluteAdapterPosition).prizeType?.equals("crosscutOff") == true) {
                    if (get(absoluteAdapterPosition).dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${get(absoluteAdapterPosition).crosscutOff?.get(0)?.prizeAmount ?: 0}"
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${get(absoluteAdapterPosition).dreamCandidatePrizeAmount ?: 0}"
                    }
                } else if (get(absoluteAdapterPosition).prizeType?.equals("dreamcandidate") == true) {
                    binding.tvBottomPrice.text =
                        "₹${get(absoluteAdapterPosition).prizeAmount ?: 0}"
                } else if(get(absoluteAdapterPosition).prizeType =="custom"){
                    binding.tvBottomPrice.text =
                        "₹${get(absoluteAdapterPosition).dreamCandidatePrizeAmount ?: 0}"
                }else{
                    if (get(absoluteAdapterPosition).dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${get(absoluteAdapterPosition).rangeAmount?.get(0)?.amount ?: 0}"
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${get(absoluteAdapterPosition).dreamCandidatePrizeAmount ?: 0}"
                    }
                }

            }
        }

        inner class ViewHolder(val binding: ItemMyContestListBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {

                binding.root.setOnClickListener {
                    // Use the same approach as ContestsListFragment
                    try {
                        it.context.startActivity(
                            Intent(
                                it.context,
                                TestInfoActivity::class.java
                            ).apply {
                                // Since these are joined contests, set status as JOINED
                                putExtra(BundleKey.TYPE.name, BundleKey.JOINED.name)
                                putExtra("list", get(absoluteAdapterPosition))
                            }
                        )
                    } catch (e: Exception) {
                        Log.e("TAG", "Error: " + e.message)
                    }
                }

                binding.tvInfo.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context, InformationActivity::class.java
                        ).putExtra(
                            "instruction",
                            get(absoluteAdapterPosition).Instructions ?: ""
                        ).putExtra(
                            "test_id", get(absoluteAdapterPosition).testId ?: ""
                        ).putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra("examId", get(absoluteAdapterPosition).examId ?: "")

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
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }
}