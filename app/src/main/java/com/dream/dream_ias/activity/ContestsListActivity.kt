package com.dream.dream_ias.activity

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.wallet.WalletActivity
import com.dream.dream_ias.databinding.ActivityContestsListBinding
import com.dream.dream_ias.fragments.MyContestsFragment
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.WalletManager
import com.dream.dream_ias.viewModel.AuthViewModel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.NumberFormat

class ContestsListActivity : BaseActivity<ActivityContestsListBinding>() {
    private var contestid: String = ""
    private var time_value: String = ""
    private var examid: String = ""
    private var listSize: Int = 0
    private var timer: CountDownTimer? = null
    private var from: String = ""
    private val viewModel: AuthViewModel by viewModels()
    private var tabPos = 0
    var title = ""

    override fun getLayout(): ActivityContestsListBinding {
        return ActivityContestsListBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            from = intent.getStringExtra("from") ?: ""
            println("=======$from")
            if (from == "my_test") {
                contestid = intent.getStringExtra("my_test_testId") ?: ""
                examid = intent.getStringExtra("my_test_exam_id") ?: ""
                time_value = intent.getStringExtra("time_value") ?: ""
                println("========$time_value")
                // time_value is already in milliseconds (e.g., 1761312600000)
                val contestStartMillis = time_value.toLongOrNull() ?: 0L
                val timer = contestStartMillis - System.currentTimeMillis()
                // Timer should show countdown to test start time, not start + buffer
                // The 2-minute buffer only affects card visibility and start button, not timer display
                
                // Convert timestamps to readable format for debugging
                val startTimeReadable = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(contestStartMillis))
                val nowReadable = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(System.currentTimeMillis()))
                val bufferEndTime = contestStartMillis + (2 * 60 * 1000)
                val bufferEndReadable = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(bufferEndTime))
                
                
                startTimer(timer)

            } else {
                contestid = intent.getStringExtra("id") ?: ""
                examid = intent.getStringExtra("examId") ?: ""
                time_value = intent.getStringExtra("time_value") ?: ""
                tabPos = (intent.getStringExtra("tabPos")?.toInt() ?: 0)
                println("========$time_value")
                // time_value is already in milliseconds (e.g., 1761312600000)
                val contestStartMillis = time_value.toLongOrNull() ?: 0L
                val timer = contestStartMillis - System.currentTimeMillis()
                // Timer should show countdown to test start time, not start + buffer
                // The 2-minute buffer only affects card visibility and start button, not timer display
                
                // Convert timestamps to readable format for debugging
                val startTimeReadable = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(contestStartMillis))
                val nowReadable = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(System.currentTimeMillis()))
                val bufferEndTime = contestStartMillis + (2 * 60 * 1000)
                val bufferEndReadable = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(bufferEndTime))
                
                
                startTimer(timer)

            }

            // listSize = intent.getIntExtra("list_size", 0)
            binding.tvTittle.text =intent.getStringExtra("title")

            println("========timer$timer")
            println("=========$contestid")
            println("=========listSize$listSize")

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

            binding.btnAddWallet.setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        WalletActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
            }
            /*(${if (!App.app.prefManager.myContesntSize.isNullOrEmpty()) App.app.prefManager.myContesntSize else 0})*/
            binding.viewPager.adapter = ViewPagerAdapter()
            // Hide tab layout since we only have one tab now
            binding.tabLayout.visibility = android.view.View.GONE
            binding.viewPager.setCurrentItem(0, false)
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)
        }

    }

    private fun getAmountAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        
        // Use WalletManager to prevent duplicate calls
        if (WalletManager.isRefreshing()) {
            Log.d("ContestsListActivity", "Wallet refresh already in progress, skipping...")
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
                    if (it.value?.status == 200) {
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
        override fun getItemCount(): Int {
            return 1
        }

        override fun createFragment(position: Int): Fragment {
            return MyContestsFragment().apply {
                arguments = Bundle().apply {
                    putString("examId", examid)
                    putString("contestId", contestid)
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
                
                
                val timerText = if (hours > 0) {
                    binding.root.context.getString(
                        R.string.hour_min_sec,
                        f.format(hours),
                        f.format(min),
                        f.format(sec)
                    )
                } else {
                    binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                }
                
                // Update ContestsListActivity timer
                binding.tvTimeLeft.post {
                    binding.tvTimeLeft.text = timerText
                }
                
                // Update MyContestsFragment timer if it exists
                updateMyContestsFragmentTimer(timerText)
            }

            override fun onFinish() {
                try {
                    // Test has started, show "Live" immediately
                    showLiveStatus()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }.start()
    }
    
    private fun updateMyContestsFragmentTimer(timerText: String) {
        try {
            // Find the MyContestsFragment and update its timer
            val fragment = supportFragmentManager.fragments.firstOrNull { 
                it is MyContestsFragment 
            } as? MyContestsFragment
            
            fragment?.updateTimerDisplay(timerText)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun updateFragmentTimer() {
        try {
            // Get the current timer text from the activity
            val currentTimerText = binding.tvTimeLeft.text.toString()
            
            // Update the fragment timer with the current state
            updateMyContestsFragmentTimer(currentTimerText)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun showLiveStatus() {
        // Show "Live" and keep it showing
        binding.tvTimeLeft.post {
            binding.tvTimeLeft.text = "Live"
            binding.tvTimeLeft.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        }
        
        // Update MyContestsFragment timer to show "Live"
        updateMyContestsFragmentTimer("Live")
    }
    

    override fun onResume() {
        super.onResume()
        try {
            // Only refresh if not already refreshing
            if (!WalletManager.isRefreshing()) {
                getAmountAPI()
            }
            
            // Update fragment timer when activity resumes
            updateFragmentTimer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)
        }
    }
    
}