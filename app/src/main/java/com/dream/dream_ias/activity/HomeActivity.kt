package com.dream.dream_ias.activity

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.dreamIas.DreamIasActivity
import com.dream.dream_ias.activity.faq.FAQActivity
import com.dream.dream_ias.activity.help.HelpSupportActivity
import com.dream.dream_ias.activity.help.PrivacyPolicyActivity
import com.dream.dream_ias.activity.kycDocument.VerifyAccountActivity
import com.dream.dream_ias.activity.login.LoginActivity
import com.dream.dream_ias.activity.notification.NotificationActivity
import com.dream.dream_ias.activity.subscription.SubscriptionActivity
import com.dream.dream_ias.activity.wallet.WalletActivity
import com.dream.dream_ias.adapter.DrawerAdapter
import com.dream.dream_ias.alarmutil.AlarmReceiverNew
import com.dream.dream_ias.databinding.ActivityHomeBinding
import com.dream.dream_ias.fragments.HomeFragment
import com.dream.dream_ias.fragments.ProfileFragment
import com.dream.dream_ias.fragments.myTests.MyTestsFragment
import com.dream.dream_ias.fragments.practiceTests.PracticeTestFragment
import com.dream.dream_ias.fragments.subScription.SubScriptionFragment
import com.dream.dream_ias.model.DrawerModel
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.WalletManager.currentWalletAmount
import com.dream.dream_ias.util.WalletManager.currentWinningAmount
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.razorpay.PaymentResultListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * HomeActivity as the name depicts, Screen for Main Content of the application.
 *
 * This screen has following components,
 *
 * Drawer -> To Show Options on right and uses a recycler view
 *
 * Toolbar -> Made in RelativeLayout
 *
 * BottomNavigationView -> For Bottom Tabs
 *
 * ViewPager -> For respective screen
 *
 * @see closeDrawer
 * */
class HomeActivity : BaseActivity<ActivityHomeBinding>(), DrawerAdapter.Click,
    PaymentResultListener {
    private lateinit var dialog: Dialog
    private var drwlist = ArrayList<DrawerModel>()
    private val viewModel: AuthViewModel by viewModels()
    private val TAG: String? = HomeActivity::class.java.name
    private var isSubscribed: Boolean = false
    var doubleBackToExitPressedOnce = false
    private lateinit var appUpdateManager: AppUpdateManager
    private val UPDATE_REQUEST_CODE = 123

    override fun getLayout(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }

    val DENIED = "denied"
    val EXPLAINED = "explained"
    private val REQUESTED_PERMISSIONS = arrayOf(
        Manifest.permission.POST_NOTIFICATIONS
    )

    companion object {
        var planId: String = ""
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            /*window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )*/
            lifecycleScope.launch {
                delay(10_000) // 10 seconds delay in milliseconds
                requestPermissionLauncher.launch(REQUESTED_PERMISSIONS)
            }
//            var demo = AppSignatureHelper(this)
//            demo.appSignatures
            back()

            /*App.app.prefManager.removeAllScheduledAlarmTestIds()
            AlarmManagerHelper.setCustomAlarm(
                this,
                System.currentTimeMillis().plus(60000L),
                "testing",
                "",
                "1232"
            )*/


            checkForAppUpdate()
            drwlist.add(DrawerModel(R.drawable.mywallet_icon, "My Wallet"))
            drwlist.add(DrawerModel(R.drawable.mysub_icon, "My Subscription"))
            drwlist.add(DrawerModel(R.drawable.kyc_icon, "KYC Document"))
            drwlist.add(DrawerModel(R.drawable.noti_setting_icon, "Settings"))
            drwlist.add(DrawerModel(R.drawable.help_icon, "Help & Support"))
            drwlist.add(DrawerModel(R.drawable.faq_icon, "FAQs"))
            drwlist.add(DrawerModel(R.drawable.privacy_icon, "Privacy Policy"))
            drwlist.add(DrawerModel(R.drawable.term_icon, "Terms & Conditions"))
            drwlist.add(DrawerModel(R.drawable.about_icon, "About Us"))
            binding.nav.rcyProfile.layoutManager = LinearLayoutManager(this)
            val adptr = DrawerAdapter(this, drwlist, this)
            binding.nav.rcyProfile.adapter = adptr
            binding.ivProfile.setOnClickListener {
                binding.mainDrw.openDrawer(GravityCompat.START)
            }
            binding.nav.cardView19.setOnClickListener {
                startActivity(Intent(this, DreamIasActivity::class.java))
            }

            binding.ivNotification.setOnClickListener {
                startActivity(Intent(this, NotificationActivity::class.java))
            }
            binding.ivWallet.setOnClickListener {
                startActivity(Intent(this, WalletActivity::class.java))
            }

            binding.viewPagerHome.adapter = ViewPagerAdapter()/*
        binding.viewPagerHome.offscreenPageLimit = 1*/
            binding.viewPagerHome.isUserInputEnabled = false
            binding.bottomNavigation.setOnItemSelectedListener {
                when (it.itemId) {
                    R.id.menuHome -> binding.viewPagerHome.setCurrentItem(0, false)
                    R.id.menuMyContests -> binding.viewPagerHome.setCurrentItem(1, false)
                    R.id.menuNewSub -> {
                        binding.viewPagerHome.setCurrentItem(2, false)
                    }

                    R.id.menuMyTests -> {
                        if (!App.app.prefManager.isPracticeSubS) {
                            if (!isSubscribed) {
                                /*subscriptionPopup()*/
                            }

                        }

                        binding.viewPagerHome.setCurrentItem(3, false)
                    }

                    else -> binding.viewPagerHome.setCurrentItem(4, false)
                }
                binding.fabSubscription.isSelected = it.itemId == R.id.menuNewSub
                if (it.itemId == R.id.menuNewSub) {
                    binding.fabSubscription.visibility = View.GONE
                } else {
                    binding.fabSubscription.visibility = View.VISIBLE
                }
                return@setOnItemSelectedListener true
            }

            binding.fabSubscription.setOnClickListener {
                binding.bottomNavigation.selectedItemId = R.id.menuNewSub
            }
            binding.ivWallet.setOnClickListener {
                startActivity(Intent(this, WalletActivity::class.java))
            }
            binding.ivNotification.setOnClickListener {
                startActivity(Intent(this, NotificationActivity::class.java))
            }
            binding.viewPagerHome.registerOnPageChangeCallback(object :
                ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)

                    // Update header title based on current fragment
                    updateHeaderTitle(position)

                    if (position == 4) {
                        binding.ivWallet.visibility = View.INVISIBLE
                        binding.ivNotification.visibility = View.INVISIBLE
                    } else {
                        binding.ivWallet.visibility = View.VISIBLE
                        binding.ivNotification.visibility = View.VISIBLE
                    }
                }
            })

            binding.nav.tvLogout.setOnClickListener {
                val token = App.app.prefManager.loginData?.jwtToken.toString()
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel._getLogOut(token)
                }

            }
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
        App.app.prefManager.logAllScheduledAlarmTestIds().toString()
    }


    private fun checkForAppUpdate() {
        appUpdateManager = AppUpdateManagerFactory.create(this)

        val appUpdateInfoTask: Task<AppUpdateInfo> =
            appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            val currentVersion = getCurrentAppVersion()
            val availableVersion = appUpdateInfo.availableVersionCode()

            // Display toast with update information
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {

                Toast.makeText(
                    this,
                    "Update Available! Current Version: $currentVersion, New Version: $availableVersion",
                    Toast.LENGTH_LONG
                ).show()
                Log.e(
                    "AppUpdate",
                    "Update check failed" + "Update Available! Current Version: $currentVersion, New Version: $availableVersion"
                )

                // Start forced update
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE,
                    this,
                    UPDATE_REQUEST_CODE
                )

            } else {
                Log.e(
                    "AppUpdate",
                    "Update check failed" + "No UpdateAvailebe Currentversionis${currentVersion}"
                )


                // If no update available, allow app to continue
                // initializeApp()
            }
        }.addOnFailureListener {
            Log.e("AppUpdate", "Update check failed" + it)
        }
    }

    private fun getCurrentAppVersion(): String {
        return try {
            val packageInfo: PackageInfo = packageManager.getPackageInfo(packageName, 0)
            packageInfo.versionName ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }


    private fun observer() {
        viewModel.userDetail.observe(this@HomeActivity) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        App.app.prefManager.userDetail = it.value?.data
                        isSubscribed = it.value.data.Subscription
                        App.app.prefManager.isAllSubS = it.value.data.Subscription
                        println("=======isSubscribed$isSubscribed")
                        binding.nav.name.text =
                            it.value?.data?.fullName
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

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    shortToast("Something Went Wrong")
                }
            }
        }
        viewModel._getLogOutLiveData.observe(this@HomeActivity) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        CommonUtil.showSnackBar(
                            this,
                            it.value.message.toString(),
                            android.R.color.holo_green_dark
                        )
                        App.app.prefManager.clearPreferences()
                        App.app.prefManager.isTutorial = true
                        App.app.prefManager.isloggedIn = false
                        startActivity(
                            Intent(this@HomeActivity, LoginActivity::class.java).setFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_CLEAR_TASK
                            )
                        )
                        finishAffinity()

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

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    shortToast("Something Went Wrong")
                }
            }
        }
        viewModel._addPlanliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        binding.viewPagerHome.setCurrentItem(3, false)
                        binding.bottomNavigation.selectedItemId = R.id.menuMyTests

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

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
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
        viewModel._getAmountLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("WalletActivity", "Loading wallet data...")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    Log.d("WalletActivity", "Wallet API success: ${it.value?.status}")
                    if (it.value?.status == 200) {
                        // Log the raw response data for debugging
                        Log.d("WalletActivity", "Raw API response: ${it.value?.data}")
                        Log.d("WalletActivity", "TotalAmount: ${it.value?.data?.totalAmount}")
                        Log.d("WalletActivity", "WinningAmount: ${it.value?.data?.winningAmount}")
                        Log.d("WalletActivity", "DepositAmount: ${it.value?.data?.depositAmount}")

                        it.value.data?.let {
                            val walletData = it

                            // Get deposit amount from totalAmount[0] (addedAmount) or use depositAmount field
                            val depositAmount =
                                walletData.totalAmount?.getOrNull(0)?.amount?.toInt()
                                    ?: walletData.depositAmount?.toInt() ?: 0

                            // Get winning amount from totalAmount[1] (WinningAmount) or use winningAmount field
                            val winningAmount =
                                walletData.totalAmount?.getOrNull(1)?.amount?.toInt()
                                    ?: walletData.winningAmount?.toInt() ?: 0

                            // Calculate total balance as sum of deposit and winnings
                            val totalBalance = depositAmount + winningAmount

                            // Update current amounts
                            currentWalletAmount = depositAmount
                            currentWinningAmount = winningAmount

                            // Update shared preferences with total balance
                            App.app.prefManager.wallect_amt = totalBalance
                        }

                    } else {
                        Log.e("WalletActivity", "Wallet API returned error: ${it.value?.message}")
                        CommonUtil.showSnackBar(
                            binding.root.context,
                            it.value?.message ?: "Failed to load wallet data",
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    Log.e("WalletActivity", "Wallet API failure: ${it.throwable?.message}")
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    Log.e("WalletActivity", "Wallet API unknown state")
                    shortToast("Something Went Wrong")
                }
            }
        }
    }

    private fun subscriptionPopup() {
        dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.buy_subscription_popup)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)
        dialog.show()
        val yes = dialog.findViewById<AppCompatButton>(R.id.btnContinue)
        yes.setOnClickListener {
            dialog.dismiss()
            binding.viewPagerHome.setCurrentItem(2, false)
            binding.bottomNavigation.selectedItemId = R.id.menuNewSub
            binding.fabSubscription.visibility = View.GONE
        }
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )

    }

    inner class ViewPagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount(): Int {
            return 5
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> HomeFragment()
                1 -> MyTestsFragment()
                2 -> SubScriptionFragment()
                3 -> PracticeTestFragment()
                4 -> ProfileFragment()
                else -> Fragment()
            }
        }
    }

    private fun updateHeaderTitle(position: Int) {
        val title = when (position) {
            0 -> "Dream Aspirant"
            1 -> "My Tests"
            2 -> "Subscription"
            3 -> "Practice"
            4 -> "Profile"
            else -> "Dream Aspirant"
        }
        binding.tvHeaderTitle.text = title
    }

    override fun onClickSideItem(position: Int) {
        when (position) {
            0 -> {
                startActivity(Intent(this, WalletActivity::class.java))

            }

            1 -> {
                startActivity(Intent(this, SubscriptionActivity::class.java))

            }

            2 -> {
                startActivity(Intent(this, VerifyAccountActivity::class.java))

            }

            3 -> {
                startActivity(Intent(this, NotificationActivity::class.java))

            }

            4 -> {
                startActivity(Intent(this, HelpSupportActivity::class.java))

            }

            5 -> {
                startActivity(Intent(this, FAQActivity::class.java))

            }

            6 -> {
                startActivity(Intent(this, PrivacyPolicyActivity::class.java))


            }

            7 -> {
                startActivity(
                    Intent(this, PrivacyPolicyActivity::class.java).putExtra(
                        "from", "terms"
                    )
                )

            }

            8 -> {
                startActivity(
                    Intent(this, PrivacyPolicyActivity::class.java).putExtra(
                        "from", "about"
                    )
                )
                // startActivity(Intent(this, AboutUsActivity::class.java))
            }
        }
    }

    private fun closeDrawer() {
        if (binding.mainDrw.isDrawerOpen(GravityCompat.START)) {
            binding.mainDrw.closeDrawer(GravityCompat.START)
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            closeDrawer()
            val token = App.app.prefManager.loginData?.jwtToken.toString()
            CoroutineScope(Dispatchers.Main).launch {
                viewModel.userDetail(token)
            }
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun back() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (binding.bottomNavigation.selectedItemId) {
                    R.id.menuHome -> finishAffinity()
                    else -> {
                        /*if (::dialog.isInitialized &&  dialog.isShowing) dialog.dismiss()*/
                        binding.bottomNavigation.selectedItemId = R.id.menuHome
                    }

                }
            }
        })
    }

    private fun addPlan() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.addPlanHome(
            token,
            App.app.prefManager.planId,
            App.app.prefManager.name,
            App.app.prefManager.examId,
            App.app.prefManager.amount,
            App.app.prefManager.duration,
            App.app.prefManager.validity
        )
    }

    override fun onPaymentSuccess(p0: String?) {
        CommonUtil.showSnackBar(
            this,
            "Payment successful",
            android.R.color.holo_green_dark
        )
        addPlan()
    }

    override fun onPaymentError(p0: Int, p1: String?) {

    }


    @RequiresApi(Build.VERSION_CODES.M)
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result: Map<String, Boolean> ->
            val deniedList: List<String> = result.filter {
                !it.value
            }.map {
                it.key
            }

            when {
                deniedList.isNotEmpty() -> {
                    val map = deniedList.groupBy { permission ->
                        if (shouldShowRequestPermissionRationale(permission)) DENIED else EXPLAINED
                    }
                    try {
                        map[DENIED]?.let {
                            if (it.size > 0) {
                                Log.e("Denied ", " " + it.get(0))
                            } else {
                                Log.e("Denied ", "not index found ")
                            }
                        }
                        if (map[EXPLAINED]?.size!! > 0) {
                            /*showSettingPermissionPage()*/
                        }
                    } catch (e: Exception) {
                        /*showSettingPermissionPage()*/
                    }
                }

                else -> {

                }
            }
        }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == UPDATE_REQUEST_CODE) {
            when (resultCode) {
                Activity.RESULT_OK -> {
                    Toast.makeText(this, "App is updating...", Toast.LENGTH_SHORT).show()
                }

                Activity.RESULT_CANCELED -> {
                    Toast.makeText(this, "Update canceled by user", Toast.LENGTH_SHORT).show()
                }

                ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

}