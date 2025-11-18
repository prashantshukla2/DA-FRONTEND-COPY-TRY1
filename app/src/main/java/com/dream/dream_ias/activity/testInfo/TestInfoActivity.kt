package com.dream.dream_ias.activity.testInfo

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Dialog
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
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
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
import com.dream.dream_ias.databinding.DialogInsufficientFundsBinding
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
    private var overlayPermissionGranted = false
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun getLayout(): ActivityTestInfoBinding {
        return ActivityTestInfoBinding.inflate(layoutInflater)
    }

    private var testStartTime = 0L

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
            // Total prize display - use totalPrizeAmount for custom contests, prizeAmount for others
            val totalAmount = if (list?.prizeType?.equals("custom", ignoreCase = true) == true) {
                // For custom contests, use totalPrizeAmount (sum of all contests)
                list?.totalPrizeAmount ?: list?.prizeAmount?.toIntOrNull() ?: 0
            } else {
                // For dream/other contests, use prizeAmount
                list?.prizeAmount?.toIntOrNull() ?: 0
            }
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
            val isDreamAspirantContest =
                list?.prizeType?.equals("dreamcandidate", ignoreCase = true) == true

            // Bottom footer prize display - show first prize with trophy drawable for all contest types
            when {
                list?.prizeType?.equals("crosscutOff", ignoreCase = true) == true -> {
                    // CrosscutOff contest: Show crosscutOff first prize with trophy
                    binding.tvBottomPrice.text = "₹${list?.crosscutOff?.get(0)?.prizeAmount ?: 0}"
                    binding.tvBottomPrice.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.trophy,
                        0,
                        0,
                        0
                    )
                    binding.tvBottomPrice.compoundDrawablePadding = 4
                    // Set trophy color to blue (same as other footer elements)
                    binding.tvBottomPrice.compoundDrawableTintList =
                        ContextCompat.getColorStateList(this, R.color.dark_blue)
                }

                list?.prizeType?.equals("dreamcandidate", ignoreCase = true) == true -> {
                    // Dream Candidate contest: Show prizeAmount with trophy
                    binding.tvBottomPrice.text = "₹${list?.prizeAmount ?: 0}"
                    binding.tvBottomPrice.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.trophy,
                        0,
                        0,
                        0
                    )
                    binding.tvBottomPrice.compoundDrawablePadding = 4
                    // Set trophy color to blue (same as other footer elements)
                    binding.tvBottomPrice.compoundDrawableTintList =
                        ContextCompat.getColorStateList(this, R.color.dark_blue)
                }

                list?.prizeType?.equals("custom", ignoreCase = true) == true -> {
                    // Custom contest: Show first prize from prizeRanges with trophy (works for both joined/not joined)
                    val firstPrize = list?.prizeRanges?.firstOrNull()?.prizeAmount
                        ?: list?.rangeAmount?.get(0)?.amount
                        ?: 0
                    binding.tvBottomPrice.text = "₹$firstPrize"
                    binding.tvBottomPrice.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.trophy,
                        0,
                        0,
                        0
                    )
                    binding.tvBottomPrice.compoundDrawablePadding = 4
                    // Set trophy color to blue (same as other footer elements)
                    binding.tvBottomPrice.compoundDrawableTintList =
                        ContextCompat.getColorStateList(this, R.color.dark_blue)
                }

                else -> {
                    // Default: Show first prize from prizeRanges or rangeAmount with trophy
                    val firstPrize = list?.prizeRanges?.firstOrNull()?.prizeAmount
                        ?: list?.rangeAmount?.get(0)?.amount
                        ?: 0
                    binding.tvBottomPrice.text = "₹$firstPrize"
                    binding.tvBottomPrice.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.trophy,
                        0,
                        0,
                        0
                    )
                    binding.tvBottomPrice.compoundDrawablePadding = 4
                    // Set trophy color to blue (same as other footer elements)
                    binding.tvBottomPrice.compoundDrawableTintList =
                        ContextCompat.getColorStateList(this, R.color.dark_blue)
                }
            }

            // Dream Aspirant Prize and timer elements are not present in the current layout
            // The layout has been simplified to show only prize and info button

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
                binding.tvSpotLeft.text = "$filledSpots Spots Filled"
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
                val intent =
                    Intent(this, com.dream.dream_ias.activity.InformationActivity::class.java)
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
        println("======amoo${App.app.prefManager.wallect_amt}")
        if (App.app.prefManager.wallect_amt < ((list!!.entryFee?.entryFee
                ?: 0) - (list!!.entryFee?.discount ?: 0))
        ) {
            showInsufficientFundsDialog(
                "You dont have enough money\\nin your wallet.\\nPlease Add money to your wallet\\nto proceed.",
                true
            )
        } else if (System.currentTimeMillis() > (list!!.conteststartTime?.toLongOrNull() ?: 0L)) {
            showInsufficientFundsDialog("Test Already Started, Please join Other Test", false)
        } else {
            /*showInsufficientFundsDialog(
                "You dont have enough money\\nin your wallet.\\nPlease Add money to your wallet\\nto proceed.",
                true
            )*/
            val token = App.app.prefManager.loginData?.jwtToken.toString()
            val params = HashMap<String, Any>()
            params["contestId"] = list!!._id ?: ""
            params["examId"] = list!!.examId ?: ""
            params["questionId"] = list!!.quesPaperId ?: ""
            params["testId"] =
                (list!!.testId ?: "").toString()

            params["amount"] =
                if (list!!.entryFee?.noEntryFee == "yes") 0 else ((list!!.entryFee?.entryFee
                    ?: 0) - (list!!.entryFee?.discount ?: 0))
            Log.e(
                TAG,
                "onCreate:AmountOfData " + if (list!!.entryFee?.noEntryFee == "yes") "0" else ((list!!.entryFee?.entryFee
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
                        Toast.makeText(this, it.value.message, Toast.LENGTH_SHORT).show()

                        // println("Start time in milliseconds: ${list?.testStartTime}")

//                        val startTimeMillis = convertDateToMilliseconds(
//                            list?.startDate.toString(),
//                            list?.conteststartTime.toString()
//                        )

                        testStartTime = list?.conteststartTime?.toLongOrNull() ?: 0L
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
                binding.btnOffer.background =
                    ContextCompat.getDrawable(this, R.drawable.button_bg_orange)
                binding.btnOffer.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }

            BundleKey.JOINED.name -> {
                // Show the same content as NOT_JOINED but with modified button
                binding.clAlreadyJoined.visibility = View.GONE
                binding.clJoin.visibility = View.VISIBLE

                // Set button to show "Joined" with orange background and make it unclickable
                binding.btnOffer.isEnabled = false
                binding.btnOffer.text = "Joined"
                binding.btnOffer.background =
                    ContextCompat.getDrawable(this, R.drawable.button_bg_orange)
                binding.btnOffer.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }

            BundleKey.NOT_JOINED.name -> {
                binding.clAlreadyJoined.visibility = View.GONE
                binding.clJoin.visibility = View.VISIBLE

                // Reset button to default state for joining
                binding.btnOffer.isEnabled = true
                binding.btnOffer.background =
                    ContextCompat.getDrawable(this, R.drawable.button_bg_green)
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
                    if (it.value?.status == Constants.SUCCESS) {
                        // Update wallet display
                        val totalAmount =
                            WalletManager.getCurrentWalletAmount() + WalletManager.getCurrentWinningAmount()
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
            val totalAmount =
                WalletManager.getCurrentWalletAmount() + WalletManager.getCurrentWinningAmount()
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


    @SuppressLint("NewApi")
    private fun checkPermissions() {
        // Check and store permissions
        overlayPermissionGranted = Settings.canDrawOverlays(this)
        alarmPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true

        // Open custom dialog based on current state
        if (!overlayPermissionGranted || !alarmPermissionGranted) {
            getPermissionDialog()
        } else {
            joinContest()
        }
    }


    @SuppressLint("NewApi")
    private fun validatePermissionsResult() {
        overlayPermissionGranted = Settings.canDrawOverlays(this)
        alarmPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true

        if (overlayPermissionGranted && alarmPermissionGranted) {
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

        if (overlayPermissionGranted) {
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
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, REQUEST_CODE_OVERLAY)
            dialog.dismiss()
        }

        binding.btnPermission3.setOnClickListener {
            joinContest()
            dialog.dismiss()
        }

        dialog.show()
    }


    private fun showInsufficientFundsDialog(desc: String, isInsufficientBal: Boolean) {
        val dialog = Dialog(this)
        val dialogBinding = DialogInsufficientFundsBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.setCancelable(true)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.tvMessage.text = desc
        if (isInsufficientBal) {
            dialogBinding.btnAddMoney.setOnClickListener {
                // Navigate to WalletActivity
                val intent =
                    Intent(this, com.dream.dream_ias.activity.wallet.WalletActivity::class.java)
                startActivity(intent)
                dialog.dismiss()
            }
        } else {
            dialogBinding.btnAddMoney.text = "Okay"
            dialogBinding.btnAddMoney.setOnClickListener {
                dialog.dismiss()
            }
        }

        dialog.show()
    }


}