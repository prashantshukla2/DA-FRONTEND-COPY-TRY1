package com.dream.dream_ias.activity.testInfo

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Dialog
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.results.ResultsActivity
import com.dream.dream_ias.alarmutil.AlarmReceiverNew
import com.dream.dream_ias.apiResponse.TestContestListRes
import com.dream.dream_ias.databinding.ActivityTestInfoBinding
import com.dream.dream_ias.databinding.DialogPermissionBinding
import com.dream.dream_ias.fragments.testinfo.LeaderboardTestFragment
import com.dream.dream_ias.fragments.testinfo.WinningsTestFragment
import com.dream.dream_ias.util.AlarmManagerHelper
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.BundleKey
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.ToastUtils.showToast
import com.dream.dream_ias.util.updateProgress
import com.dream.dream_ias.util.WalletManager
import com.dream.dream_ias.viewModel.AuthViewModel
import com.dream.dream_ias.activity.wallet.WalletActivity
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TestInfoActivity : BaseActivity<ActivityTestInfoBinding>() {
    private var list: TestContestListRes.Data.Result? = null
    private var amount: Int = 0
    var startTimer = ""
    var time = ""
    var date = ""
    private val REQUEST_CODE_OVERLAY = 1001
    private var alarmPermissionGranted = false
    private var fullScreenIntentPermissionGranted = false
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun getLayout(): ActivityTestInfoBinding {
        return ActivityTestInfoBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            list = intent.getSerializableExtra("list") as TestContestListRes.Data.Result?
            Log.e(TAG, "onCreateData: " + list)

            // Call setupUI to handle all the UI setup
            setupUI()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun setupUI() {
        // Move all the UI setup logic here
        try {
            /////fetch Data
            binding.tvTitle.text = list!!.testTitle ?: ""
            binding.tvTittle.text = list!!.testTitle ?: ""
            // Total prize should display the summed total
            val totalAmount = list?.SumofAlltotalPrizeAmount ?: list?.prizeAmount?.toIntOrNull() ?: 0
            amount = totalAmount
            binding.tvTotalAmount.text = "₹ $totalAmount"

            list?.spots?.totalNoOfSpots?.let {
                binding.tvSpotCount.text = "${list!!.spots?.totalNoOfSpots ?: 0} Spots"
                var totalSport = list!!.spots?.totalNoOfSpots ?: 0
                var fillSport = list!!.studentEntrySpotsNo ?: 0
                var leftSport = totalSport - fillSport
                binding.tvSpotLeft.text = "$leftSport Spots Left"
                binding.indicator.visibility = View.VISIBLE
                binding.tvSpotLeft.visibility = View.VISIBLE
                binding.tvSpotCount.visibility = View.VISIBLE
            }

            // Check if this is a Dream Aspirant contest - ONLY for prizeType "dreamcandidate"
            val isDreamAspirantContest = list?. prizeType?.equals("dreamcandidate", ignoreCase = true) == true

            // Log contest details for debugging
            Log.d("DreamAspirantDebug", "=== TESTINFO ACTIVITY DEBUG ===")
            Log.d("DreamAspirantDebug", "Contest: ${list?.testTitle}")
            Log.d("DreamAspirantDebug", "Prize Type: ${list?.prizeType}")
            Log.d("DreamAspirantDebug", "Is Dream Aspirant Contest: $isDreamAspirantContest")
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount: ${list?.dreamCandidatePrizeAmount}")
            Log.d("DreamAspirantDebug", "Regular Prize Amount: ${list?.prizeAmount}")
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount (int): ${list?.dreamCandidatePrizeAmount?.toIntOrNull()}")
            
            if (list?.prizeType?.equals("crosscutOff") == true) {
                if (isDreamAspirantContest && list?.dreamCandidatePrizeAmount?.toIntOrNull() != 0) {
                    binding.tvBottomPrice.text =
                        "₹${list?.dreamCandidatePrizeAmount ?: 0}"
                } else {
                    binding.tvBottomPrice.text =
                        "₹${list?.cutoffMarks?.get(0)?.prizeAmount ?: 0}"
                }
            } else if (list?.prizeType?.equals("dreamcandidate") == true) {
                // Dream Contest: Use prizeAmount (Regular Prize Amount) which shows 11 in logs
                val prizeAmount = list?.prizeAmount?.toIntOrNull() ?: 0
                binding.tvBottomPrice.text = "₹$prizeAmount"
                Log.d("DreamAspirantDebug", "Footer Amount - prizeAmount: $prizeAmount")
            } else {
                if (isDreamAspirantContest && list?.dreamCandidatePrizeAmount?.toIntOrNull() != 0) {
                    binding.tvBottomPrice.text =
                        "₹${list?.dreamCandidatePrizeAmount ?: 0}"
                } else {
                    // Try rangeAmount first, then prizeRanges as fallback
                    val rangeAmount = list?.rangeAmount?.get(0)?.amount ?: 0
                    val prizeRangeAmount = list?.prizeRanges?.get(0)?.prizeAmount ?: 0
                    val finalAmount = if (rangeAmount > 0) rangeAmount else prizeRangeAmount
                    binding.tvBottomPrice.text = "₹$finalAmount"
                    Log.d("DreamAspirantDebug", "Default Footer - rangeAmount: $rangeAmount, prizeRangeAmount: $prizeRangeAmount, final: $finalAmount")
                }
            }

            // Handle Dream Aspirant Prize in llInfo section
            // Show Dream Aspirant Prize only when it's a Dream Aspirant contest
            val shouldShowDreamPrize = isDreamAspirantContest
            Log.d("DreamAspirantDebug", "Should show dream prize: $shouldShowDreamPrize")

            if (shouldShowDreamPrize) {
                // Show Dream Aspirant Prize using prizeAmount (Regular Prize Amount) which shows 11 in logs
                val prizeAmount = list?.prizeAmount?.toIntOrNull() ?: 0
                binding.tvDreamAspirantPrize.visibility = View.VISIBLE
                binding.tvDreamAspirantPrize.text = "₹$prizeAmount"
                Log.d("DreamAspirantDebug", "✅ SHOWING Dream Aspirant Prize: ₹$prizeAmount")
            } else {
                binding.tvDreamAspirantPrize.visibility = View.GONE
                Log.d("DreamAspirantDebug", "❌ HIDING Dream Aspirant Prize")
            }

            // Test duration removed - replaced with info button
            binding.btnOffer.text =
                "Join ₹${(list!!.entryFee?.entryFee ?: 0) - (list!!.entryFee?.discount ?: 0)}"
            binding.indicator.progress = updateProgress(
                list?.spots?.totalNoOfSpots ?: 0,
                list?.studentEntrySpotsNo ?: 0
            )

            // Populate spots information
            val totalSpots = list?.spots?.totalNoOfSpots ?: 0
            val filledSpots = list?.studentEntrySpotsNo ?: 0
            val leftSpots = totalSpots - filledSpots

            if (totalSpots > 0) {
                binding.indicator.visibility = View.VISIBLE
                binding.tvSpotLeft.visibility = View.VISIBLE
                binding.tvSpotCount.visibility = View.VISIBLE
                binding.tvSpotLeft.text = "$leftSpots Spots Left"
                binding.tvSpotCount.text = "$totalSpots Spots"
            } else {
                binding.indicator.visibility = View.GONE
                binding.tvSpotLeft.visibility = View.GONE
                binding.tvSpotCount.visibility = View.GONE
            }

            binding.ivBack.setOnClickListener {
                finish()
            }

            binding.viewPager.adapter = ViewPagerAdapter()
            TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
                tab.text = when (position) {
                    0 -> "Prizes"
                    else -> "Participants"
                }
            }.attach()

            val isJoined = intent.getStringExtra(BundleKey.TYPE.name) ?: ""
            println("=======$isJoined")
            setUpView(isJoined)

            // Only set click listener for not joined contests
            if (isJoined != BundleKey.JOINED.name && isJoined != BundleKey.CONTEST_JOINED.name) {
                binding.btnOffer.setOnClickListener {
                    checkPermissions()
                }
            }

            // Set up wallet display and click listeners
            setupWalletDisplay()
            setupWalletObserver()

            // Set up info button click listener
            binding.tvInfo.setOnClickListener {
                // Navigate to InformationActivity with contest details
                val intent = Intent(this, com.dream.dream_ias.activity.InformationActivity::class.java)
                intent.putExtra("instruction", list?.Instructions ?: "")
                intent.putExtra("test_id", list?.testId ?: "")
                intent.putExtra("examId", list?.examId ?: "")
                intent.putExtra("contestName", list?.testTitle ?: "")
                startActivity(intent)
            }

            observer()

        } catch (e: Exception) {
            Log.e("CatchException", "setupUI: ${e.message}")
        }
    }

    private fun joinContest() {
        // Check if contest has already started
        if (isContestStarted()) {
            showTestTimeCompletedDialog()
            return
        }

        println("======amoo${App.app.prefManager.wallect_amt}")
        if (App.app.prefManager.wallect_amt < ((list!!.entryFee?.entryFee
                ?: 0) - (list!!.entryFee?.discount ?: 0))
        ) {
            showInsufficientFundsDialog()
        } else {
            val token = App.app.prefManager.loginData?.jwtToken.toString()
            val params = HashMap<String, String>()
            params["contestId"] = list!!._id ?: ""
            params["examId"] = list!!.examId ?: ""
            params["questionId"] = list!!.quesPaperId ?: ""
            params["testId"] =
                (list!!.testId ?: "").toString()

            params["amount"] =
                if (list!!.entryFee?.noEntryFee == "no") "0" else ((list!!.entryFee?.entryFee
                    ?: 0) - (list!!.entryFee?.discount ?: 0)).toString()
            Log.e(
                TAG,
                "onCreate:AmountOfData " + if (list!!.entryFee?.noEntryFee == "no") "0" else ((list!!.entryFee?.entryFee
                    ?: 0) - (list!!.entryFee?.discount ?: 0)).toString()
            )
            startTimer = list!!.testStartTime.toString() ?: ""
            viewModel._getContestEntry(token, params)
        }
    }

    /*private fun addPlan() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.addPlanHome(token, planId, name, examId, amount, duration, validity)
    }*/
    private fun observer() {
        viewModel._getContestEntryLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        Toast.makeText(this, it.value?.message, Toast.LENGTH_SHORT).show()

                        // println("Start time in milliseconds: ${list?.testStartTime}")

//                        val startTimeMillis = convertDateToMilliseconds(
//                            list?.startDate.toString(),
//                            list?.conteststartTime.toString()
//                        )

                        val startTimeMillis =
                            CommonUtil.epochSecondsToMillis(list?.conteststartTime?.toString())
                        AlarmManagerHelper.setCustomAlarm(
                            this,
                            startTimeMillis,
                            list?.testTitle.toString(),
                            list?._id.toString(),
                            list?.testId ?: ""
                        )


                        println("Start time in milliseconds: $startTimeMillis")
                        
                        // Contest joined successfully - just go back
                        onBackPressed()
                        finish()

                    } else {

                        val startTimeMillis =
                            CommonUtil.epochSecondsToMillis(list?.conteststartTime?.toString())
                        AlarmManagerHelper.setCustomAlarm(
                            this,
                            startTimeMillis,
                            list?.testTitle.toString(),
                            list?._id.toString(),
                            list?.testId ?: ""
                        )

                        println("Start time in milliseconds: $startTimeMillis")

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

                    val startTimeMillis =
                        CommonUtil.epochSecondsToMillis(list?.conteststartTime?.toString())
                    AlarmManagerHelper.setCustomAlarm(
                        this,
                        startTimeMillis,
                        list?.testTitle.toString(),
                        list?._id.toString(),
                        list?.testId ?: ""
                    )

                    println("Start time in milliseconds: $startTimeMillis")
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        R.color.red
                    )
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

    private fun setUpView(joinStatus: String) {
        when (joinStatus) {
            BundleKey.CONTEST_JOINED.name -> {
                // Show the same content as NOT_JOINED but with modified button
                binding.clAlreadyJoined.visibility = View.GONE
                binding.clJoin.visibility = View.VISIBLE
                
                // Set button to show "Joined" with orange background and make it unclickable
                binding.btnOffer.isEnabled = false
                binding.btnOffer.text = "Joined"
                binding.btnOffer.background = ContextCompat.getDrawable(this, R.drawable.button_bg_orange)
                binding.btnOffer.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }

            BundleKey.JOINED.name -> {
                // Show the same content as NOT_JOINED but with modified button
                binding.clAlreadyJoined.visibility = View.GONE
                binding.clJoin.visibility = View.VISIBLE
                
                // Set button to show "Joined" with orange background and make it unclickable
                binding.btnOffer.isEnabled = false
                binding.btnOffer.text = "Joined"
                binding.btnOffer.background = ContextCompat.getDrawable(this, R.drawable.button_bg_orange)
                binding.btnOffer.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }

            BundleKey.NOT_JOINED.name -> {
                binding.clAlreadyJoined.visibility = View.GONE
                binding.clJoin.visibility = View.VISIBLE
                
                // Reset button to default state for joining
                binding.btnOffer.isEnabled = true
                binding.btnOffer.background = ContextCompat.getDrawable(this, R.drawable.button_bg_green)
                binding.btnOffer.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }
        }
    }
    
    private fun setupWalletObserver() {
        viewModel._getAmountLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    // Don't show loader for wallet updates
                }
                is Resource.Success -> {
                    if (it.value?.status == 200) {
                        // Update wallet display
                        val totalAmount = WalletManager.getCurrentWalletAmount() + WalletManager.getCurrentWinningAmount()
                        binding.tvWallet.text = "₹ $totalAmount"
                    }
                }
                is Resource.Failure -> {
                    Log.e("WalletObserver", "Failed to update wallet: ${it.throwable?.message}")
                }
                else -> {
                    Log.e("WalletObserver", "Something went wrong with wallet update")
                }
            }
        }
    }

    inner class ViewPagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount(): Int {
            return 2
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> WinningsTestFragment().apply {  // Prizes tab
                    arguments = Bundle().apply {
                        putSerializable("list_winning", list)
                    }
                }

                else -> LeaderboardTestFragment().apply {  // Participants tab
                    arguments = Bundle().apply {
                        putSerializable("contestId", list?._id)
                    }
                }
            }
        }
    }

    private fun setupWalletDisplay() {
        try {
            // Get wallet amount from WalletManager
            val totalAmount = WalletManager.getCurrentWalletAmount() + WalletManager.getCurrentWinningAmount()
            binding.tvWallet.text = "₹ $totalAmount"

            // Set up wallet click listener
            binding.llWallet.setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        WalletActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
            }
            
            // Set up add wallet button click listener
            binding.btnAddWallet.setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        WalletActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
            }
            
            // Refresh wallet data
            getAmountAPI()
            
        } catch (e: Exception) {
            Log.e("CatchException", "setupWalletDisplay: ${e.message}")
        }
    }
    
    private fun getAmountAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        
        // Use WalletManager to prevent duplicate calls
        if (WalletManager.isRefreshing()) {
            Log.d("TestInfoActivity", "Wallet refresh already in progress, skipping...")
            return
        }
        
        CoroutineScope(Dispatchers.Main).launch {
            viewModel._getAmount(token)
        }
    }


    private fun checkPermissions() {
        alarmPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true

        fullScreenIntentPermissionGranted = checkAndRequestFullScreenIntent(this)

        Log.e("permissionss", "$alarmPermissionGranted $fullScreenIntentPermissionGranted")

        // Open custom dialog based on current state
        if (!alarmPermissionGranted && !fullScreenIntentPermissionGranted) {
            getPermissionDialog()
        } else {
            joinContest()
        }
    }

    private fun checkAndRequestFullScreenIntent(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val canUseFSI = notificationManager.canUseFullScreenIntent() // returns true/false
            Log.e("permissionss", "$canUseFSI")
            if (!canUseFSI) {
                false
            } else {
                // Permission is already granted, proceed to trigger alarm
                true
            }
        } else {
            // For devices older than Android 14, permission is always granted
            true
        }
    }


    private fun validatePermissionsResult() {
        alarmPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true

        fullScreenIntentPermissionGranted = checkAndRequestFullScreenIntent(this)

        Log.e("permissionss", "$alarmPermissionGranted $fullScreenIntentPermissionGranted")

        if (alarmPermissionGranted && fullScreenIntentPermissionGranted) {
            joinContest()
        } else {
            Toast.makeText(this, "Please allow all permissions to continue.", Toast.LENGTH_SHORT)
                .show()
            getPermissionDialog() // reopen if still missing
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_OVERLAY) {
            // Re-check permissions after returning
            validatePermissionsResult()
        }
    }


    @SuppressLint("NewApi")
    private fun getPermissionDialog() {
        val binding = DialogPermissionBinding.inflate(layoutInflater)
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(false)
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        // Show only missing permissions
        if (alarmPermissionGranted) {
            binding.btnPermission1.visibility = View.GONE
        }
        if (fullScreenIntentPermissionGranted) {
            binding.btnPermission2.visibility = View.GONE
        }

        // Click listeners
        binding.btnPermission1.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent) // no result returned; use onResume()
            }
            dialog.dismiss()
        }

        binding.btnPermission2.setOnClickListener {
            /*val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, REQUEST_CODE_OVERLAY)*/
            // Explain to user why this permission is needed, then
            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
            intent.data = Uri.parse("package:" + packageName)
            startActivity(intent)
            dialog.dismiss()
        }

        binding.btnPermission3.setOnClickListener {
            joinContest()
            dialog.dismiss()
        }

        dialog.show()
    }


    private fun showInsufficientFundsDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_test_time_completed)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)

        // Update the dialog content for insufficient funds message
        val tvLiveStream = dialog.findViewById<TextView>(R.id.tvLiveStream)
        val tvLiveStream1 = dialog.findViewById<TextView>(R.id.tvLiveStream1)
        val textView17 = dialog.findViewById<TextView>(R.id.textView17)
        val contestNameTv = dialog.findViewById<TextView>(R.id.contestNameTv)
        val crossImg = dialog.findViewById<ImageView>(R.id.imageView22)
        
        // Calculate required amount
        val entryFee = list?.entryFee?.entryFee ?: 0
        val discount = list?.entryFee?.discount ?: 0
        val requiredAmount = entryFee - discount
        val currentAmount = App.app.prefManager.wallect_amt
        
        // Update text content
        textView17.text = "Insufficient Funds!"
        textView17.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
        contestNameTv.text = list?.testTitle ?: "Contest"
        tvLiveStream.text = "You need ₹$requiredAmount to join this contest.\nYour current balance is ₹$currentAmount."

        // Set up close button
        crossImg.setOnClickListener {
            dialog.dismiss()
        }
        
        // Add click listener to the main dialog area to navigate to wallet
        dialog.findViewById<View>(R.id.tvLiveStream).setOnClickListener {
            // Navigate to WalletActivity
            val intent = Intent(this, com.dream.dream_ias.activity.wallet.WalletActivity::class.java)
            startActivity(intent)
            dialog.dismiss()
        }
        
        val window = dialog.window
        if (window != null) {
            window.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
        
        dialog.show()
    }

    private fun isContestStarted(): Boolean {
        val contestStartTime = list?.conteststartTime
        if (contestStartTime.isNullOrEmpty()) {
            Log.e(TAG, "Contest start time is null or empty")
            return false // Allow joining if we can't determine start time
        }
        
        val currentMillis = System.currentTimeMillis()
        val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
        
        Log.d(TAG, "Contest time check - Current: $currentMillis, Start: $startMillis")
        Log.d(TAG, "Contest has started: ${currentMillis >= startMillis}")
        
        return currentMillis >= startMillis
    }

    private fun showTestTimeCompletedDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_test_time_completed)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)
        
        // Update the dialog content for test time completed message
        val tvLiveStream = dialog.findViewById<TextView>(R.id.tvLiveStream)
        val textView17 = dialog.findViewById<TextView>(R.id.textView17)
        val contestNameTv = dialog.findViewById<TextView>(R.id.contestNameTv)
        val crossImg = dialog.findViewById<ImageView>(R.id.imageView22)
        
        // Update text content
        textView17.text = "Test Time Completed!"
        textView17.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
        contestNameTv.text = list?.testTitle ?: "Contest"
        tvLiveStream.text = "You cannot join this contest as the test has already started."

        // Set up close button
        crossImg.setOnClickListener {
            dialog.dismiss()
        }
        
        val window = dialog.window
        if (window != null) {
            window.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
        
        dialog.show()
    }


}