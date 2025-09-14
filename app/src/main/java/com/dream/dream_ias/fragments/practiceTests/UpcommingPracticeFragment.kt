package com.dream.dream_ias.fragments.practiceTests

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.testInfo.PracticeInstructionActivity
import com.dream.dream_ias.activity.testInfo.UnifiedTestActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.practiceTest.OngoingPracticeTestRes
import com.dream.dream_ias.databinding.FragmentUpcomingTestBinding
import com.dream.dream_ias.databinding.OngoingPracticeItemBinding
import com.dream.dream_ias.fragments.BaseFragment
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.convertTimeStringToMillis
import com.dream.dream_ias.util.getCurrentMillisSinceStartOfDay
import com.dream.dream_ias.util.isTodayDate
import com.dream.dream_ias.util.isTomorrowdaysDate
import com.dream.dream_ias.util.setFormatDateNew
import com.dream.dream_ias.viewModel.AuthViewModel
import com.dream.dream_ias.activity.HomeActivity
import com.dream.dream_ias.util.AlarmManagerHelper
import java.text.DecimalFormat
import java.text.NumberFormat

class UpcommingPracticeFragment : BaseFragment<FragmentUpcomingTestBinding>() {
    private var examId: String = ""
    private lateinit var adapter: UpcomingAdapter
    private var list = ArrayList<OngoingPracticeTestRes.Data.Result>()
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun getLayout(): FragmentUpcomingTestBinding {
        return FragmentUpcomingTestBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            examId = arguments?.getString("upcoming_examId").toString()
            println("========upcoming_examId$examId")
            ongoingList()
            observer()
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

    private fun ongoingList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.practiceTestListList(token, examId, "upcoming")
    }

    private fun observer() {
        viewModel._practiceTestliveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }
                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        list.clear()
                        list.addAll(it.value.data?.result!!)
                        adapter = UpcomingAdapter()
                        binding.rvList.adapter = adapter
                        adapter.set(list)
                        if (list.isEmpty()) {
                            binding.lottieEmpty.visibility = View.VISIBLE
                            binding.rvList.visibility = View.INVISIBLE
                        } else {
                            binding.lottieEmpty.visibility = View.GONE
                            binding.rvList.visibility = View.VISIBLE
                        }


                    } else {
                        binding.lottieEmpty.visibility = View.VISIBLE
                        binding.rvList.visibility = View.INVISIBLE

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
                    binding.rvList.visibility = View.INVISIBLE
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }
                is Resource.Error -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.rvList.visibility = View.INVISIBLE
                    CommonUtil.showSnackBar(
                        requireContext(),
                        it.throwable?.getError(requireContext())?.message.toString(),
                        R.color.red
                    )
                }
                else -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.rvList.visibility = View.INVISIBLE
                }
            }
        }
    }

    class UpcomingAdapter : BaseAdapter<OngoingPracticeTestRes.Data.Result>() {
        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)

            val time = convertTimeStringToMillis(
                get(holder.absoluteAdapterPosition).testData?.teststartTime ?: ""
            ) - getCurrentMillisSinceStartOfDay()
            if (isTodayDate(get(holder.absoluteAdapterPosition).testData?.startDate ?: "")) {
                (holder as OngoingViewHolder).apply {
                    binding.tvTimeLeft.visibility = View.VISIBLE
                    startTimer(time)
                }
            } else if (isTomorrowdaysDate(get(holder.absoluteAdapterPosition).testData?.startDate ?: "")) {
                // For tomorrow's date, show countdown
                (holder as OngoingViewHolder).apply {
                    binding.tvTimeLeft.visibility = View.VISIBLE
                    binding.tvTimeLeft.text = "Tomorrow"
                }
            } else {
                // For future dates, show date
                (holder as OngoingViewHolder).apply {
                    binding.tvTimeLeft.visibility = View.VISIBLE
                    val dateText = setFormatDateNew(get(holder.absoluteAdapterPosition).testData?.startDate ?: "")
                    binding.tvTimeLeft.text = dateText
                }
            }

            val anim =
                AnimationUtils.loadAnimation(holder.itemView.context, android.R.anim.fade_in)
            holder.itemView.startAnimation(anim)
        }

        override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
            super.onViewDetachedFromWindow(holder)
            holder.itemView.clearAnimation()
            (holder as OngoingViewHolder).cancelTimer()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return OngoingViewHolder(
                OngoingPracticeItemBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as OngoingViewHolder).apply {
                binding.tvTitle.text = get(absoluteAdapterPosition).testData?.testTitle ?: ""
                binding.tvBottomTitle.text =
                    get(absoluteAdapterPosition).testData?.testsubTitle ?: ""
                binding.tvtotalMarks.text =
                    "${get(absoluteAdapterPosition).testData?.totalMarks ?: 0} Marks"
                binding.tvBottomQuestion.text =
                    "${get(absoluteAdapterPosition).testData?.questions ?: ""} Question"
                binding.tvBottomTime.text =
                    get(absoluteAdapterPosition).testData?.duration ?: ""
                binding.tvBottomNegativeMark.text =
                    "${get(absoluteAdapterPosition).negativeMarking?.marking ?: 0} Marks "
                
                // Set alarm toggle state based on stored preference
                val testId = get(absoluteAdapterPosition).testData?._id ?: ""
                binding.switchAlarm.isChecked = App.app.prefManager.isPracticeTestAlarmEnabled(testId)
                
                // Control attempt button visibility based on 3-minute timing
                val startTimeString = get(absoluteAdapterPosition).testData?.teststartTime ?: ""
                val startDateString = get(absoluteAdapterPosition).testData?.startDate ?: ""
                
                try {
                    val startTimeMillis = CommonUtil.convertDateeeeeToMilliseconds(startDateString, startTimeString)
                    val currentTimeMillis = System.currentTimeMillis()
                    
                    if (startTimeMillis > 0) {
                        // Button should be visible 3 minutes (180000ms) before test starts
                        val buttonVisibleTime = startTimeMillis - 180000 // 3 minutes before
                        
                        if (currentTimeMillis >= buttonVisibleTime) {
                            // Button should be visible
                            binding.btnContinue.visibility = View.VISIBLE
                        } else {
                            // Button should be hidden, start timer to show it
                            binding.btnContinue.visibility = View.GONE
                            val timeUntilButton = buttonVisibleTime - currentTimeMillis
                            if (timeUntilButton > 0) {
                                startButtonVisibilityTimer(timeUntilButton, binding)
                            }
                        }
                    } else {
                        // Fallback: show button if time calculation fails
                        binding.btnContinue.visibility = View.VISIBLE
                    }
                } catch (e: Exception) {
                    // Fallback: show button if there's an error
                    binding.btnContinue.visibility = View.VISIBLE
                }
                
                // Premium overlay logic - commented out for now
                /*
                if (!App.app.prefManager.isPracticeSubS) {
                    binding.flPremium.background =
                        ContextCompat.getDrawable(binding.root.context, R.drawable.blur_drawable)
                    binding.tvPremium.visibility = View.VISIBLE
                } else {
                    binding.flPremium.setBackgroundResource(0)
                    binding.tvPremium.visibility = View.INVISIBLE
                }
                */
            }
        }

        inner class OngoingViewHolder(val binding: OngoingPracticeItemBinding) :
            RecyclerView.ViewHolder(binding.root) {
            private var timer: CountDownTimer? = null

            init {
                // Premium button click handler - commented out for now
                /*
                binding.tvPremium.setOnClickListener {
                    // Navigate to subscription page
                    val activity = binding.root.context as? HomeActivity
                    activity?.let {
                        it.binding.viewPagerHome.setCurrentItem(2, false)
                        it.binding.bottomNavigation.selectedItemId = R.id.menuNewSub
                        it.binding.fabSubscription.visibility = View.GONE
                    }
                }
                */
                
                // Alarm toggle click listener
                binding.switchAlarm.setOnCheckedChangeListener { _, isChecked ->
                    val testId = get(absoluteAdapterPosition)?._id ?: ""
                    val testTitle = get(absoluteAdapterPosition).testData?.testTitle ?: ""
                    val startTimeString = get(absoluteAdapterPosition).testData?.teststartTime ?: ""
                    val startDateString = get(absoluteAdapterPosition).testData?.startDate ?: ""
                    
                    if (isChecked) {
                        // Set alarm 20 seconds before test starts
                        try {
                            // Combine startDate and teststartTime to get absolute timestamp
                            val startTimeMillis = CommonUtil.convertDateeeeeToMilliseconds(startDateString, startTimeString)
                            
                            if (startTimeMillis > 0) {
                                val alarmTime = startTimeMillis - 20000 // 20 seconds before
                                
                                if (alarmTime > System.currentTimeMillis()) {
                                    AlarmManagerHelper.setPracticeTestAlarm(
                                        binding.root.context,
                                        startTimeMillis,
                                        testTitle,
                                        testId
                                    )
                                    App.app.prefManager.setPracticeTestAlarmState(testId, true)
                                    CommonUtil.showSnackBar(
                                        binding.root.context,
                                        "Alarm set for $testTitle",
                                        android.R.color.holo_green_light
                                    )
                                } else {
                                    // Test has already started or will start too soon
                                    binding.switchAlarm.isChecked = false
                                    CommonUtil.showSnackBar(
                                        binding.root.context,
                                        "Cannot set alarm for tests that have already started",
                                        android.R.color.holo_red_light
                                    )
                                }
                            } else {
                                binding.switchAlarm.isChecked = false
                                CommonUtil.showSnackBar(
                                    binding.root.context,
                                    "Invalid test time format",
                                    android.R.color.holo_red_light
                                )
                            }
                        } catch (e: Exception) {
                            binding.switchAlarm.isChecked = false
                            CommonUtil.showSnackBar(
                                binding.root.context,
                                "Failed to set alarm: ${e.message}",
                                android.R.color.holo_red_light
                            )
                        }
                    } else {
                        // Cancel alarm
                        AlarmManagerHelper.cancelCustomAlarm(binding.root.context, testId)
                        App.app.prefManager.setPracticeTestAlarmState(testId, false)
                        CommonUtil.showSnackBar(
                            binding.root.context,
                            "Alarm cancelled for $testTitle",
                            android.R.color.holo_orange_light
                        )
                    }
                }
                
                binding.btnContinue.setOnClickListener {
                    val testId = get(absoluteAdapterPosition)?._id ?: ""
                    val intent = Intent(it.context, UnifiedTestActivity::class.java)
                    intent.putExtra("testId", testId)
                    intent.putExtra("isPracticeTest", true)
                    intent.putExtra("fromPractice", true)
                    it.context.startActivity(intent)
                }
            }

            fun startButtonVisibilityTimer(timeUntilButton: Long, binding: OngoingPracticeItemBinding) {
                val buttonTimer = object : CountDownTimer(timeUntilButton, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        // Timer is running, button remains hidden
                    }

                    override fun onFinish() {
                        try {
                            binding.btnContinue.post {
                                binding.btnContinue.visibility = View.VISIBLE
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                buttonTimer.start()
            }

            fun startTimer(time: Long) {
                timer?.cancel()
                timer = object : CountDownTimer(time, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val f: NumberFormat = DecimalFormat("00")
                        val hours = millisUntilFinished / 3600000
                        val min = millisUntilFinished / 60000 % 60
                        val sec = millisUntilFinished / 1000 % 60
                        if (hours > 0) {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.hour_min_sec,
                                    f.format(hours),
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        } else {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.min_sec,
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        }
                    }

                    override fun onFinish() {
                        try {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = "Live"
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
            ongoingList()
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

}