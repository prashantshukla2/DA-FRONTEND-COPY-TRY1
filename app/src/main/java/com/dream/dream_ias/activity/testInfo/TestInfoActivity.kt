package com.dream.dream_ias.activity.testInfo

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Dialog
import android.app.NotificationManager
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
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
import com.dream.dream_ias.util.updateProgress
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.tabs.TabLayoutMediator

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


            /////fetch Data
            binding.tvTitle.text = list!!.testTitle ?: ""
            binding.tvTittle.text = list!!.testTitle ?: ""
            // Total prize should display the summed total
            val totalAmount =
                list?.SumofAlltotalPrizeAmount ?: list?.prizeAmount?.toIntOrNull() ?: 0
            amount = totalAmount
            binding.tvTotalAmount.text = "₹ $totalAmount"
            /*if (list!!.rangeAmount?.get(0)?.amount != null) {
            for (amt in list!!.rangeAmount!!) {
                amount += amt.amount ?: 0
            }
            binding.tvTotalAmount.text = "₹ $amount"
        } else {
            amount = list!!.dreamCandidateAmount ?: 0
            binding.tvTotalAmount.text = "₹ ${list!!.dreamCandidateAmount ?: 0}"
        }*/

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
//        binding.tvbottomPrice.text = "Dream Aspirant ₹ ${list!!.dreamCandidateAmount ?: 0}"

            if (list?.prizeType?.equals("crosscutOff") == true) {
                if (list?.dreamCandidateAmount == 0) {
                    binding.tvbottomPrice.text =
                        "₹${list?.crosscutOff?.get(0)?.prizeAmount ?: 0}"
                } else {
                    binding.tvbottomPrice.text =
                        "₹${list?.dreamCandidatePrizeAmount ?: 0}"
                }
            } else if (list?.prizeType?.equals("dreamcandidate") == true) {
                if (list?.dreamCandidatePrizeAmount?.toInt() != 0) {
                    binding.tvbottomPrice.text =
                        "₹${list?.dreamCandidatePrizeAmount ?: 0}"
                } else {
                    binding.tvbottomPrice.text =
                        "₹${list?.prizeAmount ?: 0}"
                }
            } else {
                if (list?.dreamCandidateAmount == 0) {
                    binding.tvbottomPrice.text =
                        "₹${list?.rangeAmount?.get(0)?.amount ?: 0}"
                } else {
                    binding.tvbottomPrice.text =
                        "₹${list?.dreamCandidatePrizeAmount ?: 0}"
                }
            }


            binding.tvbottomQuestion.text = "${list!!.questions ?: 0} Questions"
            binding.tvbottomtime.text = list!!.duration ?: ""
            binding.btnOffer.text =
                "Join ₹${(list!!.entryFee?.entryFee ?: 0) - (list!!.entryFee?.discount ?: 0)}"
            binding.indicator.progress = updateProgress(
                list?.spots?.totalNoOfSpots ?: 0,
                list?.studentEntrySpotsNo ?: 0
            )
            binding.ivBack.setOnClickListener {
                finish()
            }
            binding.viewPager.adapter = ViewPagerAdapter()
            TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
                tab.text = when (position) {
                    0 -> "Winnings"
                    else -> "Leaderboard"
                }
            }.attach()


            val isJoined = intent.getStringExtra(BundleKey.TYPE.name) ?: ""
            println("=======$isJoined")
            setUpView(isJoined)
            binding.btnOffer.setOnClickListener {
                validatePermissionsResult()
                /* setUpView(BundleKey.JOINED.name)*/
            }
            validatePermissionsResult()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun joinContest() {
        println("======amoo${App.app.prefManager.wallect_amt}")
        if (App.app.prefManager.wallect_amt < ((list!!.entryFee?.entryFee
                ?: 0) - (list!!.entryFee?.discount ?: 0))
        ) {
            Toast.makeText(this, "Please Add Amount in Wallet", Toast.LENGTH_SHORT)
                .show()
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
                        Toast.makeText(this, it.value.message, Toast.LENGTH_SHORT).show()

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
                binding.clAlreadyJoined.visibility = View.VISIBLE
                binding.clJoin.visibility = View.GONE
                binding.tvPricePoolValue.text = "₹ $amount"
                binding.tvSpotsValue.text = "${list!!.spots?.totalNoOfSpots ?: 0}"
                binding.tvEntryValue.text =
                    "₹${(list!!.entryFee?.entryFee ?: 0) - (list!!.entryFee?.discount ?: 0)}"
            }

            BundleKey.JOINED.name -> {
                binding.clAlreadyJoined.visibility = View.GONE
                binding.btnOffer.isEnabled = false
                binding.btnOffer.text = "Joined"
                binding.btnOffer.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.textBlackSecondary
                    )
                )
                binding.clJoin.visibility = View.VISIBLE
            }

            BundleKey.NOT_JOINED.name -> {
                binding.clAlreadyJoined.visibility = View.GONE
                binding.clJoin.visibility = View.VISIBLE
            }
        }
    }

    inner class ViewPagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount(): Int {
            return 2
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> WinningsTestFragment().apply {
                    arguments = Bundle().apply {
                        putSerializable("list_winning", list)
                    }
                }

                else -> LeaderboardTestFragment().apply {
                    arguments = Bundle().apply {
                        putSerializable("contestId", list?._id)
                    }
                }
            }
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


}