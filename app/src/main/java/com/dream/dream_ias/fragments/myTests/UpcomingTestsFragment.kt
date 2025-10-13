package com.dream.dream_ias.fragments.myTests

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.InformationActivity
import com.dream.dream_ias.activity.testInfo.InstructionActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.MyTestMainFragListRes
import com.dream.dream_ias.databinding.FragmentUpcomingTestBinding
import com.dream.dream_ias.databinding.ItemUpcomingTestBinding
import com.dream.dream_ias.fragments.BaseFragment
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import java.text.DecimalFormat
import java.text.NumberFormat

class UpcomingTestsFragment : BaseFragment<FragmentUpcomingTestBinding>() {
    private var upcoming_examId: String = ""
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private lateinit var adapter: UpcomingAdapter
    override fun getLayout(): FragmentUpcomingTestBinding {
        return FragmentUpcomingTestBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            upcoming_examId = arguments?.getString("test_upcoming_exam_id") ?: ""
            println("=====upcoming$upcoming_examId")
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }

    }

    private fun myContestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._getMyContest(token, "upcoming", upcoming_examId,null)
    }

    private fun observer() {
        viewModel._getMyContestLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }
                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        adapter = UpcomingAdapter()
                        binding.rvList.adapter = adapter
                        adapter.set(it.value.data?.result!!)
                        if (it.value.data?.result!!.isEmpty()){
                            binding.lottieEmpty.visibility=View.VISIBLE
                            binding.rvList.visibility= View.GONE
                        }else{
                            binding.lottieEmpty.visibility=View.GONE
                            binding.rvList.visibility= View.VISIBLE
                        }
                    } else {
                        binding.lottieEmpty.visibility=View.VISIBLE
                        binding.rvList.visibility= View.GONE
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }
                is Resource.Failure -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility=View.VISIBLE
                    binding.rvList.visibility= View.GONE
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }
                else -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility=View.VISIBLE
                    binding.rvList.visibility= View.GONE
                    CommonUtil.showSnackBar(
                        requireContext(),
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }


    }

    class UpcomingAdapter : BaseAdapter<MyTestMainFragListRes.Data.Result>() {

        @RequiresApi(Build.VERSION_CODES.O)
        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)
            try {
                val position = holder.absoluteAdapterPosition
                if (position >= 0 && position < itemCount) {
                    val item = get(position)
                    if (item.testData != null) {
                        /*val time = convertTimeStringToMillis(
                            item.testData?.conteststartTime ?: ""
                        ) - getCurrentMillisSinceStartOfDay()*/
                        val time = CommonUtil.epochSecondsToMillis(
                            get(holder.absoluteAdapterPosition).testData?.contestStartEpoch ?: ""
                        ) - System.currentTimeMillis()
                        println("-------timr$time")

                        if (time > 0) {
                            (holder as UpcomingAdapter.OngoingViewHolder).startTimer(
                                time
                            )
                        }

                        /*if (isTodayDate(item.testData?.startDate ?: "")) {
                            (holder as UpcomingAdapter.OngoingViewHolder).startTimer(
                                time
                            )
                        } else if (isTomorrowdaysDate(item.testData?.startDate ?: "")) {
                            (holder as UpcomingAdapter.OngoingViewHolder).apply {
                                binding.tvTimeLeft.text = "Tomorrow"
                            }
                        } else {
                            (holder as UpcomingAdapter.OngoingViewHolder).apply {
                                binding.tvTimeLeft.text =
                                    setFormatDateNew(item.testData?.startDate ?: "")
                            }
                        }*/
                    }
                }
            } catch (e: Exception) {
                Log.e("UpcomingAdapter", "Error in onViewAttachedToWindow: ${e.message}")
            }
        }

        override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
            super.onViewDetachedFromWindow(holder)
            holder.itemView.clearAnimation()
            (holder as UpcomingAdapter.OngoingViewHolder).cancelTimer()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return OngoingViewHolder(
                ItemUpcomingTestBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            try {
                (holder as UpcomingAdapter.OngoingViewHolder).apply {
                    val item = get(position)
                    binding.tvTitle.text = item.testData?.testTitle ?: ""
                    binding.tvTime.text = CommonUtil.formatEpochSeconds(item.testData?.conteststartTime, "hh:mm a")
                    binding.tvContestCount.text =
                        "${item.contestData?.contestCount ?: 0} Contests"

                    // Use sumofallprize for mega prize display
                    val megaPrizeAmount = item.sumofallprize ?: 0
                    binding.textView80.text = "MEGA ₹ ${formatAmount(megaPrizeAmount)}"
                    
                    // Set MCQ count dynamically from backend
                    binding.tvBottomQuestion.text = "${item.testData?.questions ?: 0} MCQs"
                }
            } catch (e: Exception) {
                Log.e("UpcomingAdapter", "Error in onBindViewHolder: ${e.message}")
            }
        }

        // Helper function to format amount
        private fun formatAmount(amount: Int): String {
            return when {
                amount >= 100000 -> "${amount / 100000}.${(amount % 100000) / 10000} Lakhs"
                amount >= 1000 -> "${amount / 1000}K"
                else -> amount.toString()
            }
        }

        inner class OngoingViewHolder(val binding: ItemUpcomingTestBinding) :
            RecyclerView.ViewHolder(binding.root) {
            private var timer: CountDownTimer? = null
            init {
                binding.tvInformation.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            InformationActivity::class.java
                        )
                            .putExtra(
                                "instruction",
                                get(absoluteAdapterPosition).testData?.instructions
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

            fun startTimer(time: Long) {
                timer?.cancel()
                timer = object : CountDownTimer(time, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        try {
                            val f: NumberFormat = DecimalFormat("00")
                            val hours = millisUntilFinished / 3600000
                            val min = millisUntilFinished / 60000 % 60
                            val sec = millisUntilFinished / 1000 % 60
                            
                            if (binding.root.parent != null) { // Check if view is still attached
                                if (hours > 0) {
                                    binding.tvTimeLeft.post {
                                        try {
                                            binding.tvTimeLeft.text = binding.root.context.getString(
                                                R.string.hour_min_sec,
                                                f.format(hours),
                                                f.format(min),
                                                f.format(sec)
                                            )
                                        } catch (e: Exception) {
                                            // View might be detached
                                        }
                                    }
                                } else {
                                    binding.tvTimeLeft.post {
                                        try {
                                            binding.tvTimeLeft.text = binding.root.context.getString(
                                                R.string.min_sec,
                                                f.format(min),
                                                f.format(sec)
                                            )
                                        } catch (e: Exception) {
                                            // View might be detached
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            // Timer error, cancel it
                            cancel()
                        }
                    }

                    override fun onFinish() {
                        try {
                            if (binding.root.parent != null) { // Check if view is still attached
                                binding.tvTimeLeft.post {
                                    try {
                                        binding.tvTimeLeft.text = "Live"
                                    } catch (e: Exception) {
                                        // View might be detached
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }.start()
            }

            fun cancelTimer() {
                timer?.cancel()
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