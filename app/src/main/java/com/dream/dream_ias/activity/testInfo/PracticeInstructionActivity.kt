package com.dream.dream_ias.activity.testInfo

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.quiz.QuizActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.practiceTest.DetailPracticeTestRes
import com.dream.dream_ias.databinding.ActivityPracticeIntructionBinding
import com.dream.dream_ias.databinding.ItemInstructionsBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlin.math.roundToInt

class PracticeInstructionActivity : BaseActivity<ActivityPracticeIntructionBinding>() {
    private lateinit var adapter: InstructionsAdapter
    private var id: String = ""
    private var list = ArrayList<DetailPracticeTestRes.Data.Result>()
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private var timer: CountDownTimer? = null
    private var endTest: String = ""

    override fun getLayout(): ActivityPracticeIntructionBinding {
        return ActivityPracticeIntructionBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            id = intent.getStringExtra("id") ?: ""
            endTest = intent.getStringExtra("endTest") ?: ""
            val fromAlarm = intent.getStringExtra("from") == "alarm"
            println("========Prac$id, fromAlarm: $fromAlarm")
            initView()
            listener()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)

        }

    }

    private fun initView() {
        observer()

    }

    private fun practiceDetais() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.practiceDetails(token, id)
    }

    private fun observer() {
        viewModel._practiceDetailsliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        list.clear()
                        list.addAll(it.value.data?.result!!)
                        id = list[0]._id ?: ""
                        binding.tvTittle.text = list[0].testData?.testTitle ?: ""
                        binding.tvTitle.text = list[0].testData?.testTitle ?: ""
                        binding.tvSubTitle.text =
                            "Play the game and get all general knowledge about ${list[0].testData?.testTitle ?: ""}"
                        binding.tvQuestion.text =
                            "${(list[0].testData?.questions ?: 0)} Question"
                        binding.tvMarks.text = "${(list[0].testData?.totalMarks ?: 0)} Marks"
                        binding.tvNegativeMarks.text =
                            "Negative ${(list[0].negativeMarking?.marking ?: 0)} Marks"
                        binding.tvTime.text = "${(list[0].testData?.duration ?: 0)}"
                        binding.tvPrize.text = "0 Prize"
                        adapter = InstructionsAdapter()
                        binding.rvInstuction.adapter = adapter
                        adapter.set(list)
                        
                        // Check if coming from alarm
                        val fromAlarm = intent.getStringExtra("from") == "alarm"
                        
                        // Get test start time and calculate when button should be visible (3 minutes before)
                        val startTimeString = it.value.data?.result?.get(0)?.testData?.teststartTime ?: ""
                        val startDateString = it.value.data?.result?.get(0)?.testData?.startDate ?: ""
                        
                        try {
                            // Calculate absolute start time
                            val startTimeMillis = CommonUtil.convertDateeeeeToMilliseconds(startDateString, startTimeString)
                            val currentTimeMillis = System.currentTimeMillis()
                            
                            if (startTimeMillis > 0) {
                                // Button should be visible 3 minutes (180000ms) before test starts
                                val buttonVisibleTime = startTimeMillis - 180000 // 3 minutes before
                                
                                if (fromAlarm) {
                                    // If coming from alarm (triggered 20 seconds before), button should already be visible
                                    // since alarm is triggered after the 3-minute mark
                                    binding.btnContinue.visibility = View.VISIBLE
                                } else if (currentTimeMillis >= buttonVisibleTime) {
                                    // Test has started or button should be visible
                                    binding.btnContinue.visibility = View.VISIBLE
                                    
                                    // If test hasn't started yet, start a timer to show button at the right time
                                    if (currentTimeMillis < startTimeMillis) {
                                        val timeUntilButton = buttonVisibleTime - currentTimeMillis
                                        if (timeUntilButton > 0) {
                                            startTimer(timeUntilButton)
                                        }
                                    }
                                } else {
                                    // Button should not be visible yet, start timer
                                    val timeUntilButton = buttonVisibleTime - currentTimeMillis
                                    startTimer(timeUntilButton)
                                }
                            } else {
                                // Fallback: show button immediately if time calculation fails
                                binding.btnContinue.visibility = View.VISIBLE
                            }
                        } catch (e: Exception) {
                            // Fallback: show button immediately if there's an error
                            binding.btnContinue.visibility = View.VISIBLE
                        }

                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            this,
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()

                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    /* "Something Went Wrong".show(binding, R.color.red)*/
//                    CommonUtil.showSnackBar(
//                        this,
//                        "Something Went Wrong",
//                        android.R.color.holo_red_light
//                    )
                }
            }
        }
    }

    private fun listener() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        binding.btnContinue.setOnClickListener {
            Log.e(TAG, "listener: testId"+id )
            startActivity(Intent(this, QuizActivity::class.java)
                .putExtra("id", id)
                .putExtra("endTest", endTest)
            )
        }
    }

    class InstructionsAdapter : BaseAdapter<DetailPracticeTestRes.Data.Result>() {

        inner class InstructionViewHolder(val binding: ItemInstructionsBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {

            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return InstructionViewHolder(
                ItemInstructionsBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as InstructionViewHolder).apply {
                val htmlAsString =
                    get(absoluteAdapterPosition).testData?.instructions ?: ""
                val htmlAsSpanned = Html.fromHtml(htmlAsString)
                binding.tvInstruction.text =
                    htmlAsSpanned
            }
        }

    }

    override fun onResume() {
        super.onResume()
        try {
            practiceDetais()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)

        }
    }

    private fun startTimer(teststartTime: Long) {
        //val time = (list.get(currentPosition).timeforContest.toString() + "000").toLong()
        try {
            /*var time1 = 0
            for (iyy in list[0].testQues!!) {
                time1 += (iyy.timeforContest?.toInt()!!)
            }*/
            println("===========$teststartTime")
//            val time = (teststartTime.toString() + "000").toLong()
            timer?.cancel()
            timer = object : CountDownTimer(teststartTime, 1000L) {

                override fun onTick(timeLeft: Long) {
                    binding.btnContinue.visibility = View.GONE
                    val progress = ((timeLeft / teststartTime.toFloat()) * 100).roundToInt()
                    Log.d("TIMER_QUIZ", "onTick: $progress")

                }

                override fun onFinish() {
                    timer?.cancel()
                    timer = null
                    binding.btnContinue.visibility = View.VISIBLE
                    
                    // Start end test timer if needed
                    var time2 = convertTimeStringToMillis(
                        endTest ?: ""
                    ) - getCurrentMillisSinceStartOfDay()
                    if (time2 > 0) {
                        startTestOngoingTimer(time2)
                    }
                }
            }
            timer?.start()
        } catch (e: Exception) {

        }
    }

    private fun startTestOngoingTimer(testEndTime: Long) {
        //val time = (list.get(currentPosition).timeforContest.toString() + "000").toLong()
        try {
            /*var time1 = 0
            for (iyy in list[0].testQues!!) {
                time1 += (iyy.timeforContest?.toInt()!!)
            }*/
            println("===========$testEndTime")
//            val time = (teststartTime.toString() + "000").toLong()
            timer?.cancel()
            timer = object : CountDownTimer(testEndTime, 1000L) {

                override fun onTick(timeLeft: Long) {
                    binding.btnContinue.visibility = View.VISIBLE

                }

                override fun onFinish() {
                    timer?.cancel()
                    timer = null
                    binding.btnContinue.visibility = View.GONE

                }
            }
            timer?.start()
        } catch (e: Exception) {

        }
    }

}