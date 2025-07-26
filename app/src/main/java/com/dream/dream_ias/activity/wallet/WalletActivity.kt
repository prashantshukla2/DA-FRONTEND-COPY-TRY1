package com.dream.dream_ias.activity.wallet

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.kycDocument.VerifyAccountActivity
import com.dream.dream_ias.adapter.WalletAdapter
import com.dream.dream_ias.databinding.ActivityWalletBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.google.android.material.tabs.TabLayoutMediator
import com.dream.dream_ias.adapter.WalletTabAdapter
import com.dream.dream_ias.fragments.WalletTabFragment

class WalletActivity : BaseActivity<ActivityWalletBinding>() {

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var tabAdapter: WalletTabAdapter
    private var wallet_amt: Int = 0
    private var winngsAmount = 0
    
    override fun getLayout(): ActivityWalletBinding {
        return ActivityWalletBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            initView()
            listener()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun getAmountAPI() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        CoroutineScope(Dispatchers.Main).launch {
            viewModel._getAmount(token)
        }
    }

    private fun initView() {
        setupTabs()
    }
    
    private fun setupTabs() {
        tabAdapter = WalletTabAdapter(this)
        binding.viewPager.adapter = tabAdapter
        
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Deposits"
                1 -> "Winnings"
                2 -> "Entry Fee"
                3 -> "Withdraw"
                else -> ""
            }
        }.attach()
    }

    @SuppressLint("SetTextI18n")
    private fun observer() {
        viewModel._getAmountLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> Loaders.show(this)
                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        val totalAmount = (it.value.data?.totalAmount?.getOrNull(0)?.amount?.toInt()
                            ?: 0) + (it.value.data?.totalAmount?.getOrNull(1)?.amount?.toInt() ?: 0)
                        binding.textView16.text = "₹ $totalAmount"

                        val totalAmountList = it.value.data?.totalAmount ?: emptyList()
                        App.app.prefManager.wallect_amt = totalAmount

                        binding.winningAmountTv.text = "₹ ${it.value.data.totalAmount[1].amount}"
                        binding.depositAmountTv.text = "₹ ${it.value.data.totalAmount[0].amount}"
                        wallet_amt =  it.value.data.totalAmount[0].amount?.toInt()?: 0
                        winngsAmount = it.value.data.totalAmount[1].amount?.toInt()?: 0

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

    override fun onResume() {
        super.onResume()
        try {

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
       /* binding.tvFilter.setOnClickListener {
            // For now, we can show a simple filter dialog or remove this functionality
            // since tabs now provide the filtering
            shortToast("Filter functionality can be added here if needed")
        }*/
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
        getAmountAPI()
    }
}