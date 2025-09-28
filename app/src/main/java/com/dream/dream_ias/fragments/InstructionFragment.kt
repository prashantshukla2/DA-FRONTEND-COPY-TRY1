package com.dream.dream_ias.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.viewModels
import com.dream.dream_ias.activity.testInfo.InstructionActivity
import com.dream.dream_ias.apiResponse.DetailsQuestionList
import com.dream.dream_ias.databinding.FragmentInstructionBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel


class InstructionFragment : BaseFragment<FragmentInstructionBinding>() {
    private val viewModel: AuthViewModel by viewModels()
    private var list = ArrayList<DetailsQuestionList.Data.Result>()
    private lateinit var adapter: InstructionActivity.InstructionsAdapter
    private var contestId: String = ""
    private var fromPage: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            contestId = arguments?.getString("contestId").toString()
            fromPage = arguments?.getString("fromPage") ?: ""
            observer()
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

    override fun getLayout(): FragmentInstructionBinding {
        return FragmentInstructionBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


    }

    private fun detailsQuestionAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        if (fromPage.equals("instruction")) {
            val listData = getResultList()
            adapter = InstructionActivity.InstructionsAdapter()
            binding.rvInstuction.adapter = adapter
            adapter.set(listData)
        } else {
            viewModel._detailsQuestion(token, contestId)
        }
    }

    private fun getResultList(): ArrayList<DetailsQuestionList.Data.Result> {
        var list: ArrayList<DetailsQuestionList.Data.Result> = ArrayList()
        var data = DetailsQuestionList.Data.Result(
            null, // Guide
            contestId, // Instructions - contestId actually contains the instruction text from InformationActivity
            null, // __v
            null, // _id
            null, // addedId
            null, // contestCount
            null, // contestNo
            null, // createdAt
            null, // crosscutOff
            null, // cutofMarks
            null, // dreamCandidate
            null, // dreamCandidateAmount
            null, // dreamCandidatePrizeAmount
            null, // entryFee
            null, // examId
            null, // isActive
            null, // isDeleted
            null, // liveStreaming
            null, // liveStreamingLink
            null, // liveStreamingTime
            null, // maxRank
            null, // minRank
            null, // prizeAmount
            null, // prizeType
            null, // quesPaperId
            null, // questionsData
            null, // rangeAmount
            null, // repeatContestDaily
            null, // sameAstest
            null, // spots
            null, // testId
            null, // testTitle
            null, // updatedAt
            null, // testData
            null  // finalTime
            )
        list.add(data)
        return list
    }

    private fun observer() {
        viewModel._detailsQuestionLiveData.observe(this) {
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
                        if (list.isNotEmpty()) {
                            adapter = InstructionActivity.InstructionsAdapter()
                            binding.rvInstuction.adapter = adapter
                            adapter.set(list)

                            //App.app.prefManager.contesntTime = ((time - time1).toString())
                            App.app.prefManager.liveStreamLink = list[0].liveStreamingLink ?: ""
                            App.app.prefManager.contestName = list[0].testTitle ?: ""
                        } else {
                            CommonUtil.showSnackBar(
                                requireContext(),
                                "Data Not Found",
                                android.R.color.holo_red_light
                            )
                        }
                    } else {
                        CommonUtil.showSnackBar(
                            requireContext(),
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
                        requireContext(),
                        it.throwable?.getError(requireContext())?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        requireContext(),
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
//        if (!App.app.prefManager.contestId.isNullOrEmpty()) {
        try {
            detailsQuestionAPI()
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
//        }


    }


}