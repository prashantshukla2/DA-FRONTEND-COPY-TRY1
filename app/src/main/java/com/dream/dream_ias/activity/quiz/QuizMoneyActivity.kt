package com.dream.dream_ias.activity.quiz

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.HomeActivity
import com.dream.dream_ias.activity.results.ResultsActivity
import com.dream.dream_ias.activity.socket.SocketCallbacks
import com.dream.dream_ias.activity.socket.SocketConnection
import com.dream.dream_ias.activity.socket.SocketConstants
import com.dream.dream_ias.activity.socket.SocketConstants.CONTEST_ID
import com.dream.dream_ias.activity.socket.SocketConstants.EVENT_ROOM_JOIN
import com.dream.dream_ias.activity.socket.SocketConstants.QUESTION_ID
import com.dream.dream_ias.activity.socket.SocketConstants.ROOM_ID
import com.dream.dream_ias.activity.socket.SocketConstants.START_CONTEST_RESULTS
import com.dream.dream_ias.activity.socket.SocketConstants.TEST_ID
import com.dream.dream_ias.activity.socket.SocketConstants.USER_ID
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.AnswerModel
import com.dream.dream_ias.apiResponse.DetailsQuestionList
import com.dream.dream_ias.apiResponse.StartResult
import com.dream.dream_ias.databinding.ActivityQuizMoneyBinding
import com.dream.dream_ias.databinding.ItemQuestionQuizBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.gson.Gson
import io.socket.client.Socket
import org.json.JSONObject
import kotlin.math.roundToInt

class QuizMoneyActivity : BaseActivity<ActivityQuizMoneyBinding>(), SocketCallbacks {
    private var contestId: String = ""
    private var questionId: String = ""
    private var testId: String = ""
    private var userId: String = ""
    private var startTestId: String = ""
    private var mSocket: Socket? = null
    private val viewModel: AuthViewModel by viewModels()
    private var list = ArrayList<DetailsQuestionList.Data.Result.QuestionsData.TestQue>()
    var isRoomJoin = false
    var isContestStarted = false
    var isOFFON = false
    private var dialog: Dialog? = null
    var startTime = 0L
    var questionTimeLimit = 0
    var answerTime = 0
    private var answerDataList: MutableList<AnswerModel> = mutableListOf()

    override fun getLayout(): ActivityQuizMoneyBinding {
        return ActivityQuizMoneyBinding.inflate(layoutInflater)
    }

    companion object {
        var isWon = true
    }

    private var currentPosition: Int = 0
    private var timer: CountDownTimer? = null
    private lateinit var questionAdapter: QuestionsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // questionAdapter = QuestionsAdapter(::answerClicked)
        try {
            contestId = intent.getStringExtra("contestId") ?: ""
            userId = App.app.prefManager.loginData?._id ?: ""
            //testId = App.app.prefManager.testId
            testId = intent.getStringExtra("testId") ?: ""
            if (testId.isNotEmpty()) {
                App.app.prefManager.removeScheduledAlarmTestId(testId)
            }
            questionId = App.app.prefManager.questionId

            questionAdapter = QuestionsAdapter()
            binding.rvQuestions.adapter = questionAdapter
            binding.rvQuestions.isEnabled = false
            LinearSnapHelper().attachToRecyclerView(binding.rvQuestions)
            binding.rvQuestions.layoutManager =
                object : LinearLayoutManager(this, HORIZONTAL, false) {
                    override fun canScrollHorizontally(): Boolean {
                        return false
                    }

                    override fun canScrollVertically(): Boolean {
                        return false
                    }
                }


            binding.ivBack.setOnClickListener {
                finish()
            }
            binding.allNotiBtn.setOnCheckedChangeListener { buttonView, isChecked ->
                if (isChecked) {
                    isOFFON = true
                    questionAdapter.isSetChange(isOFFON)
                } else {
                    isOFFON = false
                    questionAdapter.isSetChange(isOFFON)
                }
            }
            back()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun detailsQuestionAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._detailsQuestion(token, contestId)
    }

    @SuppressLint("SuspiciousIndentation")
    private fun observer() {
        viewModel._contestResultsSetliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
//                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {

                    } else {
                        /*Loaders.hide()
                        CommonUtil.showSnackBar(
                            this, it.value?.message.toString(), android.R.color.holo_red_light
                        )*/
                    }
                }

                is Resource.Failure -> {
                    /*Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)*/
                }

                is Resource.Error -> {
                    /*Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )*/
                }

                else -> {
                    /*Loaders.hide()
                    CommonUtil.showSnackBar(
                        this, "Something Went Wrong", android.R.color.holo_red_light
                    )*/
                }
            }
        }

        viewModel._detailsQuestionLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    if (it.value?.status == Constants.SUCCESS) {
                        list.clear()
                        if (it.value.data?.result?.get(0)?.questionsData != null) {
                            val start = CommonUtil.convertDateeeeeToMilliseconds(
                                it.value?.data?.result?.get(0)?.testData?.startDate ?: "",
                                it.value.data?.result?.get(0)?.testData?.teststartTime ?: ""
                            )
                            startTime = start // Don't add 2 minutes to start time
                            list.addAll(it.value.data?.result?.get(0)?.questionsData?.testQues!!)
                            questionAdapter.set(list)
//                            binding.tvProgressEnd.text =
//                                list.size.toString()
                            questionTimeLimit = list.get(0).timeforContest?.toInt() ?: 0
                            binding.tvtotalQuestion.text = list.size.toString()
                            // binding.progressIndicatorQuestion.max = list.size
                            var time = list.size * list.get(0).timeforContest?.toInt()!! ?: 1
                            var totalTime = startTime + time * 1000 // Don't add extra 2 minutes here
                            startTimer()

                            //changeProgress()
                            App.app.prefManager.pdfSolution =
                                it.value.data?.result?.get(0)?.questionsData?.solution?.pdf ?: ""
                            App.app.prefManager.linkVideoSolution =
                                it.value.data?.result?.get(0)?.questionsData?.solution?.link ?: ""
                        } else {
                            shortToast("Question Data not Found")
                        }


                    } else {
                        CommonUtil.showSnackBar(
                            this,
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
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        R.color.red
                    )
                }

                else -> {
                    CommonUtil.showSnackBar(
                        this,
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }
    }

    fun getCurrentQuestionIndex(totalQuestions: Int, quizStartTime: Long): Int {
        val elapsedTime = (System.currentTimeMillis() - quizStartTime) / 1000
        val currentIndex = (elapsedTime / questionTimeLimit).toInt()

        return if (currentIndex < totalQuestions) currentIndex else totalQuestions - 1
    }

    fun getRemainingTime(quizStartTime: Long): String {
        val elapsedTime =
            (System.currentTimeMillis() - quizStartTime) / 1000 // Convert milliseconds to seconds
        val remainingTime =
            questionTimeLimit - (elapsedTime % questionTimeLimit).toInt() // Remaining time in current question

        val minutes = remainingTime / 60
        val seconds = remainingTime % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun reviewingYourResult() {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_reviewing_your_result)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
        Handler(Looper.getMainLooper()).postDelayed({
            dialog.dismiss()
            //startActivity(ResultsActivity.getIntent(this, false, isWon ))
            startActivity(
                Intent(this, ResultsActivity::class.java).putExtra("testId", testId)
                    .putExtra("from", "tests")
            )
//            isWon = !isWon
            finish()
        }, 500)
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun answerSubmittedPopup() {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_task_submitted)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
        val token = App.app.prefManager.loginData?.jwtToken.toString()
//        viewModel._contestResultsSetList(token, contestId)
        Handler(Looper.getMainLooper()).postDelayed({
            dialog.dismiss()
            reviewingYourResult()
        }, 2000)
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun answerClicked(questionPosition: Int, optionPosition: Int) {
        if (questionPosition == (questionAdapter.itemCount - 1)) answerSubmittedPopup()
    }

    private fun startTimer() {
        val currentMillis = System.currentTimeMillis()
//        var time = (list.get(currentPosition).timeforContest.toString() + "000").toLong()
        var time = (list.get(currentPosition).epochEndTime ?: currentMillis).minus(currentMillis)

        // val totalTime = list.get(0).timeforContest?.toInt()?:1*list.size
        // currentPosition = getCurrentQuestionIndex(list.size , startTime)
        // current timer vari
        timer?.cancel()
        timer = object : CountDownTimer(time, 1000L) {
            override fun onTick(timeLeft: Long) {
                try {
                    val progress = ((timeLeft / time.toFloat()) * 100).roundToInt()
                    Log.d("TIMER_QUIZ", "onTick: $progress")
                    binding.progress.progress = progress
                    // binding.tvTimeRemaining.text = "${timeLeft / 1000}s"
                    binding.tvTitle.text = "${timeLeft / 1000}s"
                    binding.tvStartQuestion.text = "${((currentPosition + 1))} /"
                    answerTime = timeLeft.div(1000).toInt()
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }

            override fun onFinish() {
                timer?.cancel()
                timer = null
                try {
                    //answerSubmittedPopup()
                    if (currentPosition == ((list.size).minus(1))) answerSubmittedPopup()
                    else {
                        currentPosition++
                        binding.rvQuestions.scrollToPosition(currentPosition)
                        // binding.tvProgressStart.text = ((currentPosition + 1).toString())
                        binding.tvStartQuestion.text = "${((currentPosition + 1))} /"
                        startTimer()
                        //changeProgress()
                    }
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }
        }
        timer?.start()
    }


    inner class QuestionsAdapter() :
        BaseAdapter<DetailsQuestionList.Data.Result.QuestionsData.TestQue>() {
        var isOffff: Boolean = false
//        fun getCurrentQuestionIndex(questions: List<DetailsQuestionList.Data.Result.QuestionsData>): Int {
//            val currentTime = System.currentTimeMillis() // Get device time
//            for (index in questions.indices) {
//                val question = questions[index]
//                val questionEndTime = question.startTime + (question.duration * 1000) // Convert seconds to milliseconds
//                if (currentTime in question.startTime..questionEndTime) {
//                    return index // Found the active question
//                }
//            }
//            return questions.size - 1 // If time is over, show last question
//        }

        fun isSetChange(isOFF: Boolean) {
            this.isOffff = isOFF
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return QuestionViewHolder(
                ItemQuestionQuizBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }

        @SuppressLint("SetTextI18n")
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as QuestionViewHolder).apply {
                get(position).let {
                    // adapter.set(it.questionsData?.testQues!!)
                    Log.d("PositionCheckingNow", "onBindViewHolder: ${it.selectedPosition}")
                    if (list[position] != null) {
                        when (get(position).selectedPosition) {
                            1 -> {
                                binding.linearLayout3.performClick()
                            }

                            2 -> {
                                binding.main2.performClick()
                            }

                            3 -> {
                                binding.main3.performClick()
                            }

                            4 -> {
                                binding.main4.performClick()
                            }

                        }

                        if (isOffff) {
                            val htmlAsString =
                                get(absoluteAdapterPosition).questionInHin?.question ?: ""
//                            val htmlAsSpanned = Html.fromHtml(htmlAsString)

                            // Load a URL into the WebView
//                            binding.tvQuestion.loadUrl("https://www.example.com")

                            binding.tvQuestion.loadData(
                                htmlAsString,
                                "text/html",
                                "UTF-8"
                            ) /*= htmlAsSpanned*/
                            binding.tvQuestionStart.text = "${position + 1}"
                            binding.tvQuestionNumber.text = "Question ${position + 1}"
                            binding.tvOption1.text =
                                get(absoluteAdapterPosition).questionInHin?.option1
                                    ?: ""
                            binding.tvOption2.text =
                                get(absoluteAdapterPosition).questionInHin?.option2
                                    ?: ""
                            binding.tvOption3.text =
                                get(absoluteAdapterPosition).questionInHin?.option3
                                    ?: ""
                            binding.tvOption4.text =
                                get(absoluteAdapterPosition).questionInHin?.option4
                                    ?: ""
                        } else {
                            val htmlAsString =
                                get(absoluteAdapterPosition).questionInEng?.question ?: ""
                            val htmlAsSpanned = Html.fromHtml(htmlAsString)
//                            binding.tvQuestion.text = htmlAsSpanned
                            binding.tvQuestion.loadData(
                                htmlAsString,
                                "text/html",
                                "UTF-8"
                            )
                            binding.tvQuestionStart.text = "${position + 1}"
                            binding.tvQuestionNumber.text = "Question ${position + 1}"
                            binding.tvOption1.text =
                                get(absoluteAdapterPosition).questionInEng?.option1
                                    ?: ""
                            binding.tvOption2.text =
                                get(absoluteAdapterPosition).questionInEng?.option2
                                    ?: ""
                            binding.tvOption3.text =
                                get(absoluteAdapterPosition).questionInEng?.option3
                                    ?: ""
                            binding.tvOption4.text =
                                get(absoluteAdapterPosition).questionInEng?.option4
                                    ?: ""
                        }
                    } else {
                        shortToast("Question Data not Found")
                    }

                }
            }
        }

        inner class QuestionViewHolder(val binding: ItemQuestionQuizBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {
                setIsRecyclable(false)
                binding.linearLayout3.setOnClickListener {
                    /*binding.ra2.isEnabled = false
                    binding.ra3.isEnabled = false
                    binding.ra4.isEnabled = false*/
                    get(absoluteAdapterPosition).selectedPosition = 1
                    binding.linearLayout3.isSelected = true
                    binding.main2.isEnabled = false
                    binding.main3.isEnabled = false
                    binding.main4.isEnabled = false
                    answered()
                }
                binding.main2.setOnClickListener {
                    /*binding.ra1.isEnabled = false
                    binding.ra3.isEnabled = false
                    binding.ra4.isEnabled = false*/
                    get(absoluteAdapterPosition).selectedPosition = 2
                    binding.main2.isSelected = true
                    binding.linearLayout3.isEnabled = false
                    binding.main3.isEnabled = false
                    binding.main4.isEnabled = false
                    answered()
                }
                binding.main3.setOnClickListener {
                    /*binding.ra2.isEnabled = false
                    binding.ra1.isEnabled = false
                    binding.ra4.isEnabled = false*/
                    get(absoluteAdapterPosition).selectedPosition = 3
                    binding.main3.isSelected = true
                    binding.linearLayout3.isEnabled = false
                    binding.main2.isEnabled = false
                    binding.main4.isEnabled = false
                    answered()
                }
                binding.main4.setOnClickListener {
                    /*binding.ra2.isEnabled = false
                    binding.ra3.isEnabled = false
                    binding.ra1.isEnabled = false*/
                    get(absoluteAdapterPosition).selectedPosition = 4
                    binding.main4.isSelected = true
                    binding.linearLayout3.isEnabled = false
                    binding.main2.isEnabled = false
                    binding.main3.isEnabled = false
                    answered()
                }

            }

            fun answered() {
                if (!isRoomJoin) {
                    joinRoom()
                    return
                }
                if (isOffff) {
                    val selectionAns =
                        if (binding.linearLayout3.isSelected) "a" else if (binding.main2.isSelected) "b" else if (binding.main3.isSelected) "c" else "d"
                    val isCorrect = when (list[absoluteAdapterPosition].correctOption) {
                        "option1" -> selectionAns == "a"
                        "option2" -> selectionAns == "b"
                        "option3" -> selectionAns == "c"
                        "option4" -> selectionAns == "d"
                        else -> false
                    }
                    val selectedText = when (selectionAns) {
                        "a" -> list[absoluteAdapterPosition].questionInHin?.option1 ?: ""
                        "b" -> list[absoluteAdapterPosition].questionInHin?.option2 ?: ""
                        "c" -> list[absoluteAdapterPosition].questionInHin?.option3 ?: ""
                        "d" -> list[absoluteAdapterPosition].questionInHin?.option4 ?: ""
                        else -> ""
                    }
                    val currentMillis = System.currentTimeMillis()
                    val timeMillis =
                        (list.get(absoluteAdapterPosition).epochEndTime ?: currentMillis).minus(
                            currentMillis
                        )
                    val totalTime = (list.get(absoluteAdapterPosition).timeforContest?.toLongOrNull() ?: 0).times(1000)
                    val hashMap = JSONObject()
                    hashMap.put("userId", userId)
                    hashMap.put("startTestId", startTestId)
                    hashMap.put("questionNo", absoluteAdapterPosition + 1)
                    hashMap.put("ans", selectionAns)
                    hashMap.put("question", list[absoluteAdapterPosition].questionInHin?.question)
                    hashMap.put("marks", list[absoluteAdapterPosition].marks ?: 0)
                    hashMap.put("iscorrect", isCorrect)
                    hashMap.put("queAns", selectedText)
                    hashMap.put("answerSelectedAt", questionTimeLimit - answerTime)

                    answerDataList.add(
                        AnswerModel(
                            userId,
                            startTestId,
                            absoluteAdapterPosition + 1,
                            selectionAns,
                            list[absoluteAdapterPosition].questionInHin?.question,
                            list[absoluteAdapterPosition].marks ?: 0,
                            isCorrect,
                            selectedText,
                            timeMillis,
                            totalTime
                        )
                    )

                    /*  Log.d(
                          "socket", "AnswerEventHindi: ${hashMap}`"
                      )*/
                    Log.d("socket", "AnswerEventEnglish: ${Gson().toJson(answerDataList)}`")

                    mSocket?.emit(SocketConstants.EVENT_MESSAGE, answerDataList)
                } else {
                    val selectionAns =
                        if (binding.linearLayout3.isSelected) "a" else if (binding.main2.isSelected) "b" else if (binding.main3.isSelected) "c" else "d"
                    val isCorrect = when (list[absoluteAdapterPosition].correctOption) {
                        "option1" -> selectionAns == "a"
                        "option2" -> selectionAns == "b"
                        "option3" -> selectionAns == "c"
                        "option4" -> selectionAns == "d"
                        else -> false
                    }
                    val selectedText = when (selectionAns) {
                        "a" -> list[absoluteAdapterPosition].questionInEng?.option1 ?: ""
                        "b" -> list[absoluteAdapterPosition].questionInEng?.option2 ?: ""
                        "c" -> list[absoluteAdapterPosition].questionInEng?.option3 ?: ""
                        "d" -> list[absoluteAdapterPosition].questionInEng?.option4 ?: ""
                        else -> ""
                    }
                    val currentMillis = System.currentTimeMillis()
                    val timeMillis =
                        (list.get(absoluteAdapterPosition).epochEndTime ?: currentMillis).minus(
                            currentMillis
                        )
                    val totalTime = (list.get(absoluteAdapterPosition).timeforContest?.toLongOrNull() ?: 0).times(1000)
                    val hashMap = JSONObject()
                    hashMap.put("userId", userId)
                    hashMap.put("startTestId", startTestId)
                    hashMap.put("questionNo", absoluteAdapterPosition + 1)
                    hashMap.put("ans", selectionAns)
                    hashMap.put("question", list[absoluteAdapterPosition].questionInEng?.question)
                    hashMap.put("marks", list[absoluteAdapterPosition].marks ?: 0)
                    hashMap.put("iscorrect", isCorrect)
                    hashMap.put("queAns", selectedText)
                    hashMap.put("answerSelectedAt", questionTimeLimit - answerTime)
//                    Log.d("socket", "AnswerEventEnglish: ${hashMap}`")

                    answerDataList.add(
                        AnswerModel(
                            userId,
                            startTestId,
                            absoluteAdapterPosition + 1,
                            selectionAns,
                            list[absoluteAdapterPosition].questionInHin?.question,
                            list[absoluteAdapterPosition].marks ?: 0,
                            isCorrect,
                            selectedText,
                            timeMillis,
                            totalTime
                        )
                    )
                    Log.d("socket", "AnswerEventEnglish: ${Gson().toJson(answerDataList)}`")

                    mSocket?.emit(SocketConstants.EVENT_MESSAGE, answerDataList)
                }

            }

        }

    }

    override fun onConnect(vararg args: Any?) {
        if (!isRoomJoin ){
            joinRoom()
            return
        }
        Log.d("TAG", "onConnect:  .......")
    }

    override fun onDisconnect(vararg args: Any?) {
        isRoomJoin = false
        Log.d("TAG", "onDisconnect: ..........")
    }

    override fun onConnectError(vararg args: Any?) {
        isRoomJoin = false
        Log.e("TAG", "onConnectError:" + args[0].toString())
    }

    override fun onRoomJoin(vararg args: Any?) {
        Log.d("TAG", "onRoomJoin: .............. ${args[0].toString()}")
        isRoomJoin = true
        if (!isContestStarted) {
            isContestStarted = true
            val `object` = JSONObject()
            `object`.put(ROOM_ID, contestId)
            `object`.put(CONTEST_ID, contestId)
            `object`.put(USER_ID, userId)
            `object`.put(QUESTION_ID, questionId)
            `object`.put(TEST_ID, testId)
            Log.d("socket", "RessultsSocket: $`object`")
            mSocket?.emit(START_CONTEST_RESULTS, `object`)
        }
    }

    override fun onMessage(vararg args: Any?) {
        Log.e("TAG", "onMessage: ........." + args[0].toString())
    }

    override fun onRoomLeave(vararg args: Any?) {
        isRoomJoin = false
        Log.d("TAG", "onRoomLeave: ........." + args[0].toString())
    }


    override fun onStartResults(vararg args: Any?) {
        Log.d("SOCKET_QUESTIONS", "onStartResults: ${args[0].toString()}")
        val json = args[0].toString()
        if (json.isNotEmpty()) {
            val resultData = Gson().fromJson<StartResult>(json, StartResult::class.java)
            startTestId = resultData.data?._id ?: ""


        }
    }

    private fun connectSocket() {
        try {
            mSocket = SocketConnection.connectSocket(this)
            if (mSocket?.connected() != true) {
                mSocket?.connect()
                joinRoom()
                detailsQuestionAPI()
                observer()
            }
        } catch (e: Exception) {
            Log.e("TAG", "connectSocket: ${e.printStackTrace()}")
            e.printStackTrace()
        }
    }

    private fun joinRoom() {
        val `object` = JSONObject()
        `object`.put(ROOM_ID, contestId)
        `object`.put(CONTEST_ID, contestId)
        `object`.put(USER_ID, userId)
        `object`.put(QUESTION_ID, questionId)
        `object`.put(TEST_ID, testId)
//                `object`.put(EVENT_MESSAGE, "question")
        Log.d("socket", "connectSocket: $`object`")
        mSocket?.emit(EVENT_ROOM_JOIN, `object`)
    }

    override fun onResume() {
        super.onResume()
        try {
            connectSocket()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }

    }

    private fun back() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                quizCancelPopup()
            }
        })
    }

    private fun quizCancelPopup() {
        if (dialog == null) {
            dialog = Dialog(this)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.quiz_cancel_popup)
            dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.setCanceledOnTouchOutside(false)
            dialog?.show()
            var yes = dialog?.findViewById<TextView>(R.id.tvYes)
            var no = dialog?.findViewById<TextView>(R.id.tvNo)
            yes?.setOnClickListener {
                dialog?.dismiss()
                startActivity(
                    Intent(
                        this,
                        HomeActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
                finish()
            }
            no?.setOnClickListener {
                dialog?.dismiss()
            }
            val window = dialog?.window
            if (window != null) {
                window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        val token = App.app.prefManager.loginData?.jwtToken.toString()
//        viewModel._contestResultsSetList(token, contestId)
        SocketConnection.disconnectSocket()
        finish()
    }
}