package com.dream.dream_ias.activity

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.wallet.WalletActivity
import com.dream.dream_ias.databinding.ActivityContestsListBinding
import com.dream.dream_ias.databinding.ActivityInformationBinding
import com.dream.dream_ias.fragments.ContestsListFragment
import com.dream.dream_ias.fragments.GuideFragment
import com.dream.dream_ias.fragments.InstructionFragment
import com.dream.dream_ias.fragments.MyContestsFragment
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.convertTimeStringToMillis
import com.dream.dream_ias.util.getCurrentMillisSinceStartOfDay
import com.dream.dream_ias.util.WalletManager
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.NumberFormat

class InformationActivity : BaseActivity<ActivityContestsListBinding>() {
    private var contestid: String = ""
    private var testid: String = ""
    private var time_value: String = ""
    private var examid: String = ""
    private var listSize: Int = 0
    private var timer: CountDownTimer? = null
    private var from: String = ""
    private var instructionData: String = ""
    private var contestName: String = ""
    private val viewModel: AuthViewModel by viewModels()


    override fun getLayout(): ActivityContestsListBinding {
        return ActivityContestsListBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {

            contestid = intent.getStringExtra("id") ?: ""
            testid = intent.getStringExtra("test_id") ?: ""
            examid = intent.getStringExtra("examId") ?: ""
//        time_value = intent.getStringExtra("time_value") ?: ""
            instructionData = intent.getStringExtra("instruction") ?: ""
            contestName = intent.getStringExtra("contestName") ?: ""
            println("========$time_value")
            /*var timer = convertTimeStringToMillis(time_value) - getCurrentMillisSinceStartOfDay()
        startTimer(timer)*/

            // Set the contest name in the header, fallback to "Information" if empty
            binding.tvTittle.text = if (contestName.isNotEmpty()) contestName else "Information"

            observer()
            binding.ivBack.setOnClickListener {
                finish()
            }
            binding.llEndOptions.setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        WalletActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
            }
            /*(${if (!App.app.prefManager.myContesntSize.isNullOrEmpty()) App.app.prefManager.myContesntSize else 0})*/
            binding.viewPager.adapter = ViewPagerAdapter()
            TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, _ ->
                tab.text = if (instructionData.isNotEmpty()) "Instructions" else "Guide"
            }.attach()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)
        }

    }

    private fun getAmountAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        
        // Use WalletManager to prevent duplicate calls
        if (WalletManager.isRefreshing()) {
            Log.d("InformationActivity", "Wallet refresh already in progress, skipping...")
            return
        }
        
        CoroutineScope(Dispatchers.Main).launch {
            viewModel._getAmount(token)
        }
    }

    private fun observer() {
        viewModel._getAmountLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        // Use WalletManager data for consistent display
                        val totalAmount = WalletManager.getCurrentWalletAmount() + WalletManager.getCurrentWinningAmount()
                        binding.tvWallet.text = "₹ $totalAmount"
                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            binding.root.context,
                            it.value?.message,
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
                    shortToast("Something Went Wrong")
                }
            }
        }
    }

    inner class ViewPagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount(): Int = 1

        override fun createFragment(position: Int): Fragment {
            return if (instructionData.isNotEmpty()) {
                when (position) {
                    1 -> GuideFragment().apply {
                        arguments = Bundle().apply {
                            putString("id", testid)
                        }
                    }

                    else -> InstructionFragment().apply {
                        arguments = Bundle().apply {
                            putString("contestId", instructionData)
                            putString("fromPage", "instruction")
                        }
                    }
                }
            } else {
                GuideFragment().apply {
                    arguments = Bundle().apply {
                        putString("id", testid)
                    }
                }
            }
        }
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
                        binding.tvTimeLeft.text = "00:00"
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        try {
            getAmountAPI()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)

        }
    }

}