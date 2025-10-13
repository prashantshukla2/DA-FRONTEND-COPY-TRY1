package com.dream.dream_ias.fragments

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.activity.ContestsListActivity
import com.dream.dream_ias.activity.InformationActivity
import com.dream.dream_ias.activity.testInfo.TestInfoActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.TestContestListRes
import com.dream.dream_ias.databinding.FragmentContestsListBinding
import com.dream.dream_ias.databinding.ItemContestsListBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlin.math.log

class ContestsListFragment : BaseFragment<FragmentContestsListBinding>() {
    private val TAG = "ContestsListFragment"
    
    private var id: String = ""
    private var list = ArrayList<TestContestListRes.Data.Result>()

    private val activity: ContestsListActivity by lazy {
        requireActivity() as ContestsListActivity
    }

    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private lateinit var adapter: ContestsListAdapter

    override fun getLayout(): FragmentContestsListBinding {
        return FragmentContestsListBinding.inflate(layoutInflater)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            id = arguments?.getString("id").toString()
            println("=======conet$id")
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }

    fun myTestContestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._myTestContest(token, id)
    }

    private fun observer() {
        viewModel._myTestContestLiveData.observe(requireActivity()) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    if (it.value?.status == Constants.SUCCESS) {
                        list.clear()
                        list.addAll(it.value.data?.result!!)
                        
                        // Debug logging for received data
                        Log.d("ContestCardDebug", "=== RECEIVED DATA IN CONTESTS LIST ===")
                        it.value.data?.result?.forEach { contest ->
                            Log.d("ContestCardDebug", "Contest: ${contest.testTitle}")
                            Log.d("ContestCardDebug", "Prize Type: ${contest.prizeType}")
                            Log.d("ContestCardDebug", "totalPrizeAmount: ${contest.totalPrizeAmount}")
                            Log.d("ContestCardDebug", "prizeAmount: ${contest.prizeAmount}")
                            Log.d("ContestCardDebug", "SolutionData PDF: ${contest.solutionData?.pdf}")
                            Log.d("ContestCardDebug", "SolutionData Link: ${contest.solutionData?.link}")
                            Log.d("ContestCardDebug", "SolutionData Available: ${contest.solutionData?.solAvailable}")
                        }
                        Log.d("ContestCardDebug", "=== END RECEIVED DATA ===")
                        
                        adapter = ContestsListAdapter()
                        binding.rvList.adapter = adapter
                        adapter.set(list)

                        if (list.isEmpty()) {
                            binding.lottieEmpty.visibility = View.VISIBLE
                            binding.rvList.visibility = View.GONE
                        } else {
                            binding.lottieEmpty.visibility = View.GONE
                            binding.rvList.visibility = View.VISIBLE
                            activity.binding.tabLayout.getTabAt(0)
                                ?.setText("Contest (${list.size})")
                            //activity.binding.tvTittle.text = list[0].testTitle ?: ""
                        }

                    } else {
                        binding.lottieEmpty.visibility = View.VISIBLE
                        binding.rvList.visibility = View.GONE
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.rvList.visibility = View.GONE
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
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
        viewModel._getContestEntryLiveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    if (it.value?.status == Constants.SUCCESS) {
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value.message.toString(),
                            android.R.color.holo_green_dark
                        )
                        myTestContestList()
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

    inner class ContestsListAdapter : BaseAdapter<TestContestListRes.Data.Result>() {


        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ViewHolder(
                ItemContestsListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as ContestsListAdapter.ViewHolder).apply {
                // Reset all views first to prevent ViewHolder reuse issues
                binding.tvDreamCandidatePrize.visibility = View.GONE
                binding.tvDreamCandidatePrize.text = ""

                binding.tvTitle.text = get(position).testTitle ?: ""
                if (get(absoluteAdapterPosition).hasUserEntered == true) {
                    binding.llEntryPrice.visibility = View.INVISIBLE
                    binding.divider6.visibility = View.INVISIBLE
                    binding.tvDiscountedPrice.visibility = View.GONE
                    binding.tvOfferPrice.text = "Joined"
                } else {
                    val entryFee = get(position).entryFee?.entryFee ?: 0
                    val discount = get(position).entryFee?.discount ?: 0
                    val finalPrice = entryFee - discount
                    
                    binding.llEntryPrice.visibility = View.VISIBLE
                    binding.divider6.visibility = View.VISIBLE
                    
                    if (entryFee == 0) {
                        // Free contest
                        binding.tvEntry.text = "Entry: "
                        binding.tvEntryAmount.text = "Free"
                        binding.tvEntryAmount.setTextColor(ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                        binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                        binding.tvDiscountedPrice.visibility = View.GONE
                    } else if (discount > 0) {
                        // Contest with discount
                        binding.tvEntry.text = "Entry: "
                        binding.tvEntryAmount.text = "₹$entryFee"
                        binding.tvEntryAmount.setTextColor(ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                        binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                        binding.tvDiscountedPrice.visibility = View.GONE
                    } else {
                        // Regular paid contest
                        binding.tvEntry.text = "Entry: "
                        binding.tvEntryAmount.text = "₹$entryFee"
                        binding.tvEntryAmount.setTextColor(ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                        binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                        binding.tvDiscountedPrice.visibility = View.GONE
                    }
                    
                    binding.tvOfferPrice.text = "₹$finalPrice"
                }
//                if (list[position].prizeType.equals("dreamcandidate")) {
//                    binding.tvTotalAmount.text =
//                        "₹ ${get(absoluteAdapterPosition).dreamCandidateAmount ?: 0}"
//                } else {
//                    var amount = 0
//                    for (contest in get(position).prizeRanges ?: emptyList()) {
//                        if (contest.prizeAmount != 0) {
//                            amount += (contest.prizeAmount ?: 0)
//                        }
//                    }
//                    binding.tvTotalAmount.text = "₹ ${amount ?: 0}"
//
//                    /*if (!list.get(position).rangeAmount.isNullOrEmpty()) {
//                        if (list.get(position).rangeAmount?.get(0)?.amount != null) {
//                            var amount: Int = 0
//                            for (amt in list.get(position).rangeAmount!!) {
//                                amount += amt.amount ?: 0
//                            }
//                            binding.tvTotalAmount.text = "₹ $amount"
//                        } else {
//                            binding.tvTotalAmount.text =
//                                "₹ ${get(absoluteAdapterPosition).dreamCandidateAmount ?: 0}"
//                        }
//                    }*/
//                }

                // Use totalPrizeAmount for individual contest prize display
                val totalPrizeAmount = list[position].totalPrizeAmount ?: 0
                binding.tvTotalAmount.text = "₹ $totalPrizeAmount"
                
                // Debug logging for contest cards
                Log.d("ContestCardDebug", "=== CONTEST CARD DEBUG ===")
                Log.d("ContestCardDebug", "Contest: ${list[position].testTitle}")
                Log.d("ContestCardDebug", "Prize Type: ${list[position].prizeType}")
                Log.d("ContestCardDebug", "totalPrizeAmount: $totalPrizeAmount")
                Log.d("ContestCardDebug", "prizeAmount: ${list[position].prizeAmount}")
                Log.d("ContestCardDebug", "=== END CONTEST CARD DEBUG ===")
                if (get(absoluteAdapterPosition).studentEntrySpotsNo != null) {
                    if (get(absoluteAdapterPosition).spots?.totalNoOfSpots == null) {
                        binding.indicator.visibility = View.GONE
                        binding.tvSpotLeft.visibility = View.GONE
                        binding.tvSpotCount.visibility = View.GONE
                    } else {
                        binding.indicator.visibility = View.VISIBLE
                        binding.tvSpotLeft.visibility = View.VISIBLE
                        binding.tvSpotCount.visibility = View.VISIBLE
                        val totalSport = get(absoluteAdapterPosition).spots?.totalNoOfSpots ?: 0
                        val fillSport = get(absoluteAdapterPosition).studentEntrySpotsNo ?: 0
                        val leftSport = totalSport - fillSport
                        binding.tvSpotLeft.text = "$leftSport Spots Left"
                        binding.indicator.progress = updateProgress(
                            get(absoluteAdapterPosition).spots?.totalNoOfSpots ?: 0,
                            get(absoluteAdapterPosition).studentEntrySpotsNo ?: 0
                        )
                        binding.tvSpotCount.text =
                            "${get(position).spots?.totalNoOfSpots ?: ""} Spots"
                    }
                } else {
                    binding.tvSpotLeft.text =
                        "${get(position).spots?.totalNoOfSpots ?: ""}  Spots Left"
                    binding.indicator.progress = 0
                    binding.tvSpotCount.text =
                        "${get(position).spots?.totalNoOfSpots ?: ""} Spots"
                }
                /* if (get(absoluteAdapterPosition)?.dreamCandidateAmount?.equals("") == true) {
                     binding.tvBottomPrice.text =
                         "₹${get(absoluteAdapterPosition)?.rangeAmount?.get(0)?.amount ?: 0}"
                 } else {
                     binding.tvBottomPrice.text =
                         "₹${get(absoluteAdapterPosition)?.dreamCandidateAmount ?: 0}"
                 }*/
                Log.e(
                    TAG,
                    "onBindViewHolderDreamPrize: " + get(absoluteAdapterPosition).dreamCandidatePrizeAmount
                )

                if (get(absoluteAdapterPosition)?.prizeType?.equals("crosscutOff") == true) {
                    // For crosscutOff contests, prioritize crosscutOff prize over Dream Aspirant amount
                    val crosscutPrize = get(absoluteAdapterPosition)?.prizeRanges?.get(0)?.prizeAmount
                    if (crosscutPrize != null && crosscutPrize != 0) {
                        binding.tvBottomPrice.text = "₹$crosscutPrize"
                    } else {
                        // For non-Dream contests, don't show Dream Aspirant amounts even as fallback
                        binding.tvBottomPrice.text = "₹0"
                    }
                } else if (get(absoluteAdapterPosition)?.prizeType?.equals("custom") == true) {
                    // For custom contests, show regular prize amount, not Dream Aspirant amount
                    binding.tvBottomPrice.text =
                        "₹${get(absoluteAdapterPosition)?.prizeAmount ?: 0}"
                } else {
                    // For non-Dream contests, never show Dream Aspirant amounts in tvBottomPrice
                    // Only show regular prize amounts
                    binding.tvBottomPrice.text = "₹${get(absoluteAdapterPosition)?.prizeAmount ?: 0}"
                }

                // Handle Dream Aspirant prize display in the middle section
                val isDreamContest = get(absoluteAdapterPosition)?.prizeType?.equals("dreamcandidate") == true
                
                // Log contest details for debugging
                Log.d("DreamAspirantDebug", "=== CONTESTS LIST FRAGMENT DEBUG ===")
                Log.d("DreamAspirantDebug", "Contest: ${get(absoluteAdapterPosition)?.testTitle}")
                Log.d("DreamAspirantDebug", "Prize Type: ${get(absoluteAdapterPosition)?.prizeType}")
                Log.d("DreamAspirantDebug", "Is Dream Contest: $isDreamContest")
                Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount: ${get(absoluteAdapterPosition)?.dreamCandidatePrizeAmount}")
                Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount (int): ${get(absoluteAdapterPosition)?.dreamCandidatePrizeAmount?.toIntOrNull()}")
                
                val shouldShowDreamPrize = isDreamContest
                Log.d("DreamAspirantDebug", "Should show dream prize: $shouldShowDreamPrize")
                
                if (shouldShowDreamPrize) {
                    binding.tvDreamCandidatePrize.visibility = View.VISIBLE
                    binding.tvDreamCandidatePrize.text = "₹${get(absoluteAdapterPosition)?.dreamCandidatePrizeAmount ?: 0}"
                    Log.d("DreamAspirantDebug", "✅ SHOWING Dream Aspirant Prize: ₹${get(absoluteAdapterPosition)?.dreamCandidatePrizeAmount ?: 0}")
                } else {
                    binding.tvDreamCandidatePrize.visibility = View.GONE
                    Log.d("DreamAspirantDebug", "❌ HIDING Dream Aspirant Prize")
                }

            }
        }

        inner class ViewHolder(val binding: ItemContestsListBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {
                binding.root.setOnClickListener {

                    try {

                        val intent = Intent(
                            it.context,
                            TestInfoActivity::class.java
                        ).apply {
                            if (get(absoluteAdapterPosition)?.hasUserEntered ?: false) {
                                putExtra(BundleKey.TYPE.name, BundleKey.JOINED.name)
                            } else putExtra(BundleKey.TYPE.name, BundleKey.NOT_JOINED.name)

                            putExtra("list", get(absoluteAdapterPosition))
                        }
                        
                        it.context.startActivity(intent)
                    } catch (e: Exception) {
                        Log.e(TAG, "Errrorrr: " + e.message)
                    }

                }

                binding.tvInfo.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            InformationActivity::class.java
                        )
                            .putExtra(
                                "instruction",
                                get(absoluteAdapterPosition).Instructions
                            )
                            .putExtra(
                                "test_id",
                                get(absoluteAdapterPosition).testId ?: ""
                            )
                            .putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra("examId", get(absoluteAdapterPosition).examId ?: "")

                    )
                }

            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            myTestContestList()
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }


}