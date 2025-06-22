package com.dream.dream_ias.activity.leaderBoard

import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.adapter.leaderBoard.LeaderBoardAdapter
import com.dream.dream_ias.apiResponse.leaderBoard.ContestMainLeaderBoardRes
import com.dream.dream_ias.databinding.ActivityLeaderBoardBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import java.lang.Exception

class LeaderBoardActivity : BaseActivity<ActivityLeaderBoardBinding>() {
    private var from: String = ""
    private var contestId = ""
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private var list = ArrayList<ContestMainLeaderBoardRes.Data>()
    override fun getLayout(): ActivityLeaderBoardBinding {
        return ActivityLeaderBoardBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            from = intent.getStringExtra("from") ?: ""
            contestId = intent.getStringExtra("contestId")?:""
            println("======lead$from")
            initView()
            listener()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)

        }

    }

    private fun initView() {
//        binding.itserfRankCl.wonAmountTv.text = list.
//        binding.toolbar.tvTittle.text = "Leaderboard"
        observer()

    }

    private fun leaderBoard() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.contestLeaderBoard(token, contestId)
    }

    private fun practiceleaderBoard() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.leaderBoardPractice(token, App.app.prefManager.practiceTestId)
    }

    private fun observer() {
        viewModel._contestLeaderBoardliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        val userId = App.app.prefManager.userDetail?._id?:""
                        list.clear()
                        it.value.data?.let { it1 -> list.addAll(it1) }
                        println("=======list${userId}")
                         list!!.sortBy{ dataItem -> dataItem.ranking }

                        list.find { it.userId == userId }?.let { user ->
                            binding.itserfRankCl.wonAmountTv.text = "Won ₹ "+user.prize?.toString() ?: "0"
                            binding.itserfRankCl.textView68.text = user.userData?.fullName?:""
                            binding.itserfRankCl.textView70.text = user.ranking.toString()?:""
                            binding.itserfRankCl.pointsTv.text = user.totalScore.toString()?:""
                            Glide.with(this).load(user.userData?.image ?: "")
                                .into(binding.itserfRankCl.imageView31)
                        }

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

                        val filteredList = it.value.data!!.filter { dataItem -> dataItem.userId != userId }
                            .sortedBy { dataItem -> dataItem.ranking }

                        val listToSend = filteredList/*when {
                            filteredList.size < 3 -> emptyList()
                            filteredList.size > 3 -> filteredList.subList(3, filteredList.size)
                            else -> filteredList
                        }*/

                        list.clear()
                        list.addAll(listToSend)

                        if (list.isNotEmpty()){
                            binding.rcy.layoutManager = LinearLayoutManager(this)
                            val adptr = LeaderBoardAdapter(this, list)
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
        viewModel._leaderBoardPracticeliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        val userId = App.app.prefManager.userDetail?._id?:""
                        list.clear()
                        it.value.data?.let { it1 -> list.addAll(it1) }
                        println("=======list${userId}")
                        list!!.sortBy{ dataItem -> dataItem.ranking }

                        list.find { it.userId == userId }?.let { user ->
                            binding.itserfRankCl.wonAmountTv.text = "Won ₹ "+user.prize?.toString() ?: "0"
                            binding.itserfRankCl.textView68.text = user.userData?.fullName?:""
                            binding.itserfRankCl.textView70.text = user.ranking.toString()?:""
                            binding.itserfRankCl.pointsTv.text = user.totalScore.toString()?:""
                            Glide.with(this).load(user.userData?.image ?: "")
                                .into(binding.itserfRankCl.imageView31)
                        }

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

                            Glide.with(this).load(list[1].userData?.image ?:"")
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

                        val filteredList = it.value.data!!.filter { dataItem -> dataItem.userId != userId }
                            .sortedBy { dataItem -> dataItem.ranking }

                        val listToSend = when {
                            filteredList.size < 3 -> emptyList()
                            filteredList.size > 3 -> filteredList.subList(3, filteredList.size)
                            else -> filteredList
                        }

                        list.clear()
                        list.addAll(listToSend)

                        if (list.isNotEmpty()){
                            binding.rcy.layoutManager = LinearLayoutManager(this)
                            val adptr = LeaderBoardAdapter(this, list)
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

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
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
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)

        }

    }
}