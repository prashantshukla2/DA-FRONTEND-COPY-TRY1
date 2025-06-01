package com.dream.dream_ias.activity.viewAnalysis

import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.adapter.viewAnalysis.ViewAnalysisAdapter
import com.dream.dream_ias.apiResponse.NewContestResults
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes
import com.dream.dream_ias.databinding.ActivityViewAnalysisBinding
import com.dream.dream_ias.util.CommonUtil

class ViewAnalysisActivity : BaseActivity<ActivityViewAnalysisBinding>() {
    private var list = ArrayList<NewContestResults.ContestResult.Answer>()
    private var list1 = ArrayList<ResultsPracticeRes.Data.Result.Answer>()
    private var from: String = ""
    override fun getLayout(): ActivityViewAnalysisBinding {
        return ActivityViewAnalysisBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            from = intent.getStringExtra("from") ?: ""
            println("===========Viieee$from")
            if (from == "tests") {
                list =
                    intent.getSerializableExtra("ans_list") as ArrayList<NewContestResults.ContestResult.Answer>
                println("==========ansList$list")
            } else {
                list1 =
                    intent.getSerializableExtra("ans_list") as ArrayList<ResultsPracticeRes.Data.Result.Answer>
                println("==========ansList$list1")
            }
            initView()
            listener()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun initView() {
        binding.toolbar.tvTittle.text = "ViewAnalysis"
        CommonUtil.clearLightStatusBar(this)
        CommonUtil.themeSet(this, window)
        binding.rcy.layoutManager = LinearLayoutManager(this)
        val adptr = ViewAnalysisAdapter(this, list, from, list1)
        binding.rcy.adapter = adptr
        adptr?.notifyDataSetChanged()

    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}