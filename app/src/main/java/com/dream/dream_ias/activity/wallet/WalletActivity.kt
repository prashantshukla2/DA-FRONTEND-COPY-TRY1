package com.dream.dream_ias.activity.wallet

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.kycDocument.VerifyAccountActivity
import com.dream.dream_ias.adapter.WalletAdapter
import com.dream.dream_ias.databinding.ActivityWalletBinding
import com.dream.dream_ias.fragments.wallet.WalletTransactionsFragment
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.WalletManager
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WalletActivity : BaseActivity<ActivityWalletBinding>() {

    private val viewModel: AuthViewModel by viewModels()
    private var wallet_amt: Int = 0
    private var winngsAmount = 0
    override fun getLayout(): ActivityWalletBinding {
        return ActivityWalletBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
//            initView()
            listener()
            observer()
            
            // Fetch wallet data when activity starts
//            getAmountAPI()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun getAmountAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        
        // Use WalletManager to prevent duplicate calls
        if (WalletManager.isRefreshing()) {
            Log.d("WalletActivity", "Wallet refresh already in progress, skipping...")
            return
        }
        
        CoroutineScope(Dispatchers.Main).launch {
            viewModel._getAmount(token)
        }
    }

    private fun initView() {
        // Set up wallet update callback
        WalletManager.setWalletUpdateCallback {
            updateWalletUI()
        }
        
        // Set up ViewPager2 and TabLayout
        setupViewPager()
    }
    
    private fun setupViewPager() {
        binding.viewPager.adapter = WalletViewPagerAdapter()
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Deposits"
                1 -> "Winnings"
                2 -> "Entry Fee"
                3 -> "Withdraws"
                4 -> "Deductions"
                else -> ""
            }
        }.attach()
    }
    
    private fun updateWalletUI() {
        val totalAmount = WalletManager.getCurrentWalletAmount() + WalletManager.getCurrentWinningAmount()
        val depositAmount = WalletManager.getCurrentWalletAmount()
        val winningAmount = WalletManager.getCurrentWinningAmount()
        
        Log.d("WalletActivity", "updateWalletUI - Total: $totalAmount, Deposit: $depositAmount, Winning: $winningAmount")
        
        binding.textView16.text = "₹ $totalAmount"
        binding.winningAmountTv.text = "₹ $winningAmount"
        binding.depositAmountTv.text = "₹ $depositAmount"
        wallet_amt = depositAmount
        winngsAmount = winningAmount
        
        Log.d("WalletActivity", "UI updated - Total: ${binding.textView16.text}, Deposit: ${binding.depositAmountTv.text}, Winning: ${binding.winningAmountTv.text}")
    }

    @SuppressLint("SetTextI18n")
    private fun observer() {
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
                        
                        // Update WalletManager with the response data
                        WalletManager.updateWalletData(it.value)
                        // UI will be updated via WalletManager callback
                        Log.d("WalletActivity", "Wallet data updated successfully")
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
    
    
    inner class WalletViewPagerAdapter : androidx.viewpager2.adapter.FragmentStateAdapter(this) {
        override fun getItemCount(): Int = 5
        
        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> WalletTransactionsFragment.newInstance("deposit")
                1 -> WalletTransactionsFragment.newInstance("winning")
                2 -> WalletTransactionsFragment.newInstance("entryFees")
                3 -> WalletTransactionsFragment.newInstance("withdrawal")
                4 -> WalletTransactionsFragment.newInstance("deduction")
                else -> WalletTransactionsFragment.newInstance("all")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            initView()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun listener() {
        binding.constraintLayout3.setOnClickListener {
//            wallet_amt = (binding.textView16.text as String).replace("₹", "").trim()
//                .toIntOrNull() ?: 0
            startActivity(
                Intent(this, TopUpActivity::class.java).putExtra(
                    "wallet_amt",
                    wallet_amt
                )
            )
        }
        binding.constraintLayout4.setOnClickListener {
            //wallet_amt = (binding.winningAmountTv.text as String).replace("₹", "").trim().toIntOrNull() ?: 0
            if (App.app.prefManager.userDetail?.isPanVerify == true && App.app.prefManager.userDetail?.isbankVerify == true) {
                startActivity(
                    Intent(this, TopUpActivity::class.java).putExtra("from", "withDraw")
                        .putExtra("wallet_amt", winngsAmount)
                )
            } else {
                showAlertDialog()
//                startActivity(
//                    Intent(this, TopUpActivity::class.java).putExtra("from", "withDraw")
//                        .putExtra("wallet_amt", winngsAmount)
//                )
            }

        }

        binding.imageView5.setOnClickListener {
            finish()
        }
        // Filter functionality replaced with tabs - no longer needed
    }

    private fun showAlertDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Kyc not complete")
        builder.setMessage("to make your payment withdrawl you must needs to complete your kyc .")
        // Positive Button
        builder.setPositiveButton("OK") { dialog, which ->
            // Handle OK button click
            startActivity(Intent(this, VerifyAccountActivity::class.java))
            dialog.dismiss()
        }

        // Negative Button
        builder.setNegativeButton("Cancel") { dialog, which ->
            // Handle Cancel button click
            dialog.dismiss()
        }

        // Show the dialog
        val dialog = builder.create()
        dialog.show()
    }

    override fun onResumeFragments() {
        super.onResumeFragments()
        
        // Only refresh if not already refreshing and data is stale
        if (!WalletManager.isRefreshing()) {
            getAmountAPI()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Clear callback to prevent memory leaks
        WalletManager.clearCallback()
    }
}