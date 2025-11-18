package com.dream.dream_ias.activity.leaderBoard

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.adapter.leaderBoard.LeaderBoardAdapter
import com.dream.dream_ias.adapter.leaderBoard.PracticeLeaderBoardAdapter
import com.dream.dream_ias.apiResponse.leaderBoard.Leaderboard
import com.dream.dream_ias.databinding.ActivityLeaderBoardBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlin.math.abs

class LeaderBoardActivity : BaseActivity<ActivityLeaderBoardBinding>() {
    private var from: String = ""
    private var contestId = ""
    private var testId = ""
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private var list: ArrayList<Leaderboard>? = ArrayList()
    private var dreamlist: ArrayList<Leaderboard>? = ArrayList()
    private var absenteelist: ArrayList<Leaderboard>? = ArrayList()
    private var userId: String = ""
    lateinit var allMembersAdapter: LeaderBoardAdapter
    lateinit var absenteesAdapter: LeaderBoardAdapter

    // Re-add practiceList for practice leaderboard only
    private var practiceList =
        ArrayList<com.dream.dream_ias.apiResponse.leaderBoard.ContestMainLeaderBoardRes.Data>()


    override fun getLayout(): ActivityLeaderBoardBinding {
        return ActivityLeaderBoardBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            from = intent.getStringExtra("from") ?: ""
            contestId = intent.getStringExtra("contestId") ?: ""
            testId = intent.getStringExtra("testId") ?: ""
            val prizeType = intent.getStringExtra("prizeType") ?: ""
            binding.dreamAspirantSection.visibility = View.GONE
            binding.dreamAspirantRecycler.visibility = View.GONE
            binding.noDreamAspirantMsg.visibility = View.GONE
            initView(prizeType)
            listener()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun initView(prizeType: String) {
        binding.toolbar.tvTittle.text = "Leaderboard"
        observer(prizeType)
    }

    private fun leaderBoard() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        Log.d("LEADERBOARD_DEBUG", "Calling leaderboard API with:")
        Log.d("LEADERBOARD_DEBUG", "Token: ${token.take(20)}...")
        Log.d("LEADERBOARD_DEBUG", "ContestId: $contestId")
        Log.d("LEADERBOARD_DEBUG", "TestId: $testId")
        viewModel.contestLeaderBoard(token, contestId, testId)
    }

    private fun practiceleaderBoard() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.leaderBoardPractice(token, App.app.prefManager.practiceTestId)
    }

    private fun observer(prizeType: String) {
        viewModel._contestLeaderBoardliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    Log.d("LEADERBOARD_DEBUG", "API Response Status: ${it.value?.status}")
                    Log.d("LEADERBOARD_DEBUG", "API Response Message: ${it.value?.message}")
                    if (it.value?.status == Constants.SUCCESS) {
                        val data = it.value.data
                        Log.d("LEADERBOARD_DEBUG", "Response received: ${it.value}")
                        Log.d("LEADERBOARD_DEBUG", "Data: $data")
                        Log.d("LEADERBOARD_DEBUG", "Leaderboard size: ${data?.leaderboard?.size}")
                        Log.d(
                            "LEADERBOARD_DEBUG",
                            "Dream candidates size: ${data?.dreamCandidates?.size}"
                        )
                        Log.d("LEADERBOARD_DEBUG", "Absentees size: ${data?.absentees?.size}")

                        list?.clear()
                        dreamlist?.clear()
                        absenteelist?.clear()
                        data?.leaderboard?.let { l ->
                            list?.addAll(l)
                            Log.d("LEADERBOARD_DEBUG", "Added ${l.size} items to leaderboard list")
                        }
                        data?.dreamCandidates?.let { d ->
                            dreamlist?.addAll(d)
                            Log.d(
                                "LEADERBOARD_DEBUG",
                                "Added ${d.size} items to dream candidates list"
                            )
                        }
                        data?.absentees?.let { a ->
                            absenteelist?.addAll(a)
                            Log.d("LEADERBOARD_DEBUG", "Added ${a.size} items to absentees list")
                        }

                        // Update toolbar title with contest name
                        val contestName = data?.leaderboard?.firstOrNull()?.contestName
                        if (!contestName.isNullOrEmpty()) {
                            binding.toolbar.tvTittle.text = "Leaderboard - $contestName"
                            Log.d(
                                "LEADERBOARD_DEBUG",
                                "Updated toolbar title with contest name: $contestName"
                            )
                        } else {
                            binding.toolbar.tvTittle.text = "Leaderboard"
                            Log.d("LEADERBOARD_DEBUG", "No contest name found, using default title")
                        }

                        val userId = App.app.prefManager.userDetail?._id ?: ""
                        data?.leaderboard?.find { it.userId == userId }?.let { user ->
                            binding.itserfRankCl.wonAmountTv.text =
                                "Won ₹ " + user.prize?.toString() ?: "0"
                            binding.itserfRankCl.textView68.text =
                                user.userData?.get(0)?.fullName ?: ""
                            binding.itserfRankCl.textView70.text = user.ranking.toString() ?: ""
                            binding.itserfRankCl.pointsTv.text = user.totalScore.toString() ?: ""
                            Glide.with(this).load(user.userData?.get(0)?.image ?: "")
                                .into(binding.itserfRankCl.imageView31)
                        }
                        // Now update adapters/UI as needed
                        if (prizeType == "dreamcandidate") {
                            binding.dreamAspirantSection.visibility = View.VISIBLE
                            if (dreamlist?.isNotEmpty() == true) {
                                binding.dreamAspirantRecycler.visibility = View.VISIBLE
                                binding.noDreamAspirantMsg.visibility = View.GONE
                                binding.dreamAspirantRecycler.layoutManager =
                                    LinearLayoutManager(this)
                                val dreamAdapter =
                                    LeaderBoardAdapter(this, dreamlist!!, false)
                                binding.dreamAspirantRecycler.adapter = dreamAdapter
                                dreamAdapter.notifyDataSetChanged()
                            } else {
                                binding.dreamAspirantRecycler.visibility = View.GONE
                                binding.noDreamAspirantMsg.visibility = View.VISIBLE
                            }
                        } else {
                            binding.dreamAspirantSection.visibility = View.GONE
                        }
                        // Show all participants in the leaderboard, don't filter out current user
                        val filteredList = list?.sortedBy { dataItem -> dataItem.ranking }
                        Log.d("LEADERBOARD_DEBUG", "Filtered list size: ${filteredList?.size}")
                        Log.d("LEADERBOARD_DEBUG", "Current user ID: $userId")
                        Log.d("LEADERBOARD_DEBUG", "Original list size: ${list?.size}")

                        allMembersAdapter =
                            LeaderBoardAdapter(this, ArrayList(filteredList ?: emptyList()), false)
                        binding.rcy.layoutManager = LinearLayoutManager(this)
                        binding.rcy.adapter = allMembersAdapter
                        if (filteredList.isNullOrEmpty()) {
                            Log.d("LEADERBOARD_DEBUG", "No leaderboard data to display")
                            // Show empty state
                            binding.rcy.visibility = View.GONE
                            // You might want to show a "No data" message here
                        } else {
                            Log.d(
                                "LEADERBOARD_DEBUG",
                                "Displaying ${filteredList.size} leaderboard items"
                            )
                            binding.rcy.visibility = View.VISIBLE
                            Log.d(
                                "LEADERBOARD_DEBUG",
                                "Adapter set with ${filteredList.size} items"
                            )
                            setLeaderboardList(true)
                        }
                    } else {
                        Loaders.hide()
                        Log.d(
                            "LEADERBOARD_DEBUG",
                            "API Response Status is not SUCCESS: ${it.value?.status}"
                        )
                        Log.d("LEADERBOARD_DEBUG", "API Response Message: ${it.value?.message}")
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

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }
        viewModel._leaderBoardPracticeliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        val userId = App.app.prefManager.userDetail?._id ?: ""
                        practiceList.clear()
                        it.value.data?.let { it1 -> practiceList.addAll(it1) }
                        println("=======list${userId}")
                        practiceList!!.sortBy { dataItem -> dataItem.ranking }

                        practiceList.find { it.userId == userId }?.let { user ->
                            binding.itserfRankCl.wonAmountTv.text =
                                "Won ₹ " + user.prize?.toString() ?: "0"
                            binding.itserfRankCl.textView68.text = user.userData?.fullName ?: ""
                            binding.itserfRankCl.textView70.text = user.ranking.toString() ?: ""
                            binding.itserfRankCl.pointsTv.text = user.totalScore.toString() ?: ""
                            Glide.with(this).load(user.userData?.image ?: "")
                                .into(binding.itserfRankCl.imageView31)
                        }
                        /*
                        if (list.size == 4) {
                            Glide.with(this).load(list[0].userData?.image ?: "")
                                .into(binding.ivMain)
                            Glide.with(this).load(list[1].userData?.image ?: "")
                                .into(binding.ivSliver)
                            Glide.with(this).load(list[2].userData?.image ?: "")
                                .into(binding.ivthird)
                            binding.textView67.text =
                                "${list[0].userData?.fullName ?: ""} ${list[0].userData?.lastName ?: ""}"
                            binding.textView65.text =
                                "${list[1].userData?.fullName ?: ""} ${list[1].userData?.lastName ?: ""}"
                            binding.textView674.text =
                                "${list[2].userData?.fullName ?: ""} ${list[2].userData?.lastName ?: ""}"

                            binding.textView616.text = "${list[0].totalScore ?: 0} Score • ₹"+list[0].prize?:""
                            binding.textView66.text = "${list[1].totalScore ?: 0} Score • ₹"+list[1].prize?:""
                            binding.textView6164.text = "${list[2].totalScore ?: 0} Score • ₹"+list[2].prize?:""

                            binding.ivSliver.visibility = View.VISIBLE
                            binding.textView65.visibility = View.VISIBLE
                            binding.textView66.visibility = View.VISIBLE

                            binding.ivthird.visibility = View.VISIBLE
                            binding.textView674.visibility = View.VISIBLE
                            binding.textView6164.visibility = View.VISIBLE

                        } else if (list.size == 1) {
                            Glide.with(this).load(list[0].userData?.image ?: "")
                                .into(binding.ivMain)
                            binding.textView67.text =
                                "${list[0].userData?.fullName ?: ""} ${list[0].userData?.lastName ?: ""}"
                            binding.textView616.text = "${list[0].totalScore ?: 0} Score • ₹"+list[0].prize?:""

                            binding.ivSliver.visibility = View.INVISIBLE
                            binding.textView65.visibility = View.INVISIBLE
                            binding.textView66.visibility = View.INVISIBLE

                            binding.ivthird.visibility = View.INVISIBLE
                            binding.textView674.visibility = View.INVISIBLE
                            binding.textView6164.visibility = View.INVISIBLE
                        } else if (list.size == 2) {
                            Glide.with(this).load(list[0].userData?.image ?: "")
                                .into(binding.ivMain)
                            binding.textView67.text =
                                "${list[0].userData?.fullName ?: ""} ${list[0].userData?.lastName ?: ""}"
                            binding.textView616.text = "${list[0].totalScore ?: 0} Score • ₹"+list[0].prize?:""

                            Glide.with(this).load(list[1].userData?.image ?: "")
                                .into(binding.ivSliver)
                            binding.textView65.text =
                                "${list[1].userData?.fullName ?: ""} ${list[1].userData?.lastName ?: ""}"
                            binding.textView66.text = "${list[1].totalScore ?: 1} Score • ₹"+list[1].prize?:""

                            binding.ivSliver.visibility = View.VISIBLE
                            binding.textView65.visibility = View.VISIBLE
                            binding.textView66.visibility = View.VISIBLE

                            binding.ivthird.visibility = View.INVISIBLE
                            binding.textView674.visibility = View.INVISIBLE
                            binding.textView6164.visibility = View.INVISIBLE

                        } else if (list.size == 3) {
                            binding.ivSliver.visibility = View.VISIBLE
                            binding.textView65.visibility = View.VISIBLE
                            binding.textView66.visibility = View.VISIBLE

                            binding.ivthird.visibility = View.VISIBLE
                            binding.textView674.visibility = View.VISIBLE
                            binding.textView6164.visibility = View.VISIBLE

                            Glide.with(this).load(list[0].userData?.image ?: "")
                                .into(binding.ivMain)
                            Glide.with(this).load(list[1].userData?.image ?: "")
                                .into(binding.ivSliver)
                            Glide.with(this).load(list[2].userData?.image ?: "")
                                .into(binding.ivthird)
                            binding.textView67.text =
                                "${list[0].userData?.fullName ?: ""} ${list[0].userData?.lastName ?: ""}"
                            binding.textView65.text =
                                "${list[1].userData?.fullName ?: ""} ${list[1].userData?.lastName ?: ""}"
                            binding.textView674.text =
                                "${list[2].userData?.fullName ?: ""} ${list[2].userData?.lastName ?: ""}"

                            binding.textView616.text = "${list[0].totalScore ?: 0} Score • ₹"+list[0].prize?:""
                            binding.textView66.text = "${list[1].totalScore ?: 0} Score • ₹"+list[1].prize?:""
                            binding.textView6164.text = "${list[2].totalScore ?: 0} Score • ₹"+list[2].prize?:""
                        }
                        */
                        val filteredList =
                            it.value.data!!.filter { dataItem -> dataItem.userId != userId }
                                .sortedBy { dataItem -> dataItem.ranking }

                        val listToSend = when {
                            filteredList.size < 3 -> emptyList()
                            filteredList.size > 3 -> filteredList.subList(3, filteredList.size)
                            else -> filteredList
                        }

                        practiceList.clear()
                        practiceList.addAll(listToSend)

                        if (practiceList.isNotEmpty()) {
                            binding.rcy.layoutManager = LinearLayoutManager(this)
                            val adptr = PracticeLeaderBoardAdapter(this, practiceList)
                            binding.rcy.adapter = adptr
                            adptr?.notifyDataSetChanged()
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

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }
    }

    private fun setLeaderboardList(isAllMembersSelected: Boolean) {
        if (isAllMembersSelected) {
            // Show all participants in the leaderboard, don't filter out current user
            val filteredList = list?.sortedBy { dataItem -> dataItem.ranking }
            Log.d("LEADERBOARD_DEBUG", "setLeaderboardList - All members selected")
            Log.d("LEADERBOARD_DEBUG", "Filtered list for adapter: ${filteredList?.size} items")
            allMembersAdapter.updateList(ArrayList(filteredList), false)
            binding.allMemberTv.setTextColor(getColor(R.color.text_green))
            binding.absenteesTv.setTextColor(Color.parseColor("#B3B3B3"))

            // Show All Members tab content
            binding.rcy.visibility = View.VISIBLE
            binding.rcyAbsentees.visibility = View.GONE

            Log.d("LEADERBOARD_DEBUG", "Adapter updated with ${filteredList?.size ?: 0} items")
        } else {
            Log.d("LEADERBOARD_DEBUG", "setLeaderboardList - Absentees selected")
            Log.d("LEADERBOARD_DEBUG", "Absentees list: ${absenteelist?.size} items")
            allMembersAdapter.updateList(ArrayList(absenteelist), true)
            binding.absenteesTv.setTextColor(getColor(R.color.text_green))
            binding.allMemberTv.setTextColor(Color.parseColor("#B3B3B3"))

            // Show Absent Members tab content
            binding.rcy.visibility = View.VISIBLE
            binding.rcyAbsentees.visibility = View.GONE

            Log.d("LEADERBOARD_DEBUG", "Adapter updated with ${absenteelist?.size ?: 0} items")
        }
    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.allMemberTv.setOnClickListener {
            setLeaderboardList(true)
        }

        binding.absenteesTv.setOnClickListener {
            setLeaderboardList(false)
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            if (from == "practice") {
                practiceleaderBoard()
            } else {
                leaderBoard()
            }
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }

    }
}