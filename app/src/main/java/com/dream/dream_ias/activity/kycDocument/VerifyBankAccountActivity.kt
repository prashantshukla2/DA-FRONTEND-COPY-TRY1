package com.dream.dream_ias.activity.kycDocument

import android.content.ContentValues
import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.dream.dream_ias.BuildConfig
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.databinding.ActivityVerifyBankAccountBinding
import com.dream.dream_ias.network.RazorApi
import com.dream.dream_ias.network.RazorPayRestClient
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.MyApplication
import com.dream.dream_ias.util.PrefManager
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.ToastUtils
import com.dream.dream_ias.util.show
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Exception
import java.util.UUID

class VerifyBankAccountActivity : BaseActivity<ActivityVerifyBankAccountBinding>() {
    var authHeader: String = ""
    var userName: String = ""
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    var transformedData: HashMap<String, Any?> = HashMap()
    private var token: String = ""

    override fun getLayout(): ActivityVerifyBankAccountBinding {
        return ActivityVerifyBankAccountBinding.inflate(layoutInflater)
    }

    private var bankData: BankAccountData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            token = App.app.prefManager.loginData?.jwtToken.toString()
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
            initView()
            listener()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun observer() {
        viewModel.verifyBank.observe(this@VerifyBankAccountActivity) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(ContentValues.TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    if (it.value?.response_code == "100") {
                        Log.e(
                            ContentValues.TAG,
                            "observerDataPanVerification: " + it.value.toString()
                        )
                        Log.e(ContentValues.TAG, "observerDataPanVerification: " + it.value?.result)

                        transformedData["accountHolderName"] =
                            it.value?.result?.beneficiary_name ?: ""
                        transformedData["account_number"] =
                            binding.editText?.text?.trim().toString()
                        transformedData["ifsc"] = it.value?.result?.ifscDetails?.ifsc
                        var dataMap: HashMap<String, Any> = HashMap()
                        dataMap["contact_id"] =
                            App.app.prefManager.loginData?.razorpay_contact_id ?: ""
                        dataMap["account_type"] = "bank_account"
                        dataMap["account_holder_name"] = bankData?.name_to_match ?: ""
                        dataMap["ifsc"] = bankData?.ifsc ?: ""
                        dataMap["account_number"] = bankData?.account_number ?: ""
                        viewModel.createRazorpayXAccount(
                            App.app.prefManager.loginData?.jwtToken.toString(),
                            dataMap
                        )
                    } else {
                        Loaders.hide()
                        Toast.makeText(
                            this,
                            it.value?.response_message.toString(),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                is Resource.Error -> {
                    Log.d(ContentValues.TAG, "observer: Error")
                    Loaders.hide()
                    /*it.throwable?.getError(this)?.message.toString().show(
                        binding,
                        com.dream.dream_ias.R.color.red
                    )*/
                    "Bank server down, please try again later or contact support".show(
                        binding,
                        com.dream.dream_ias.R.color.red
                    )
                }

                is Resource.Failure -> {
                    Log.d(ContentValues.TAG, "observer: Failure")
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    Log.d(ContentValues.TAG, "observer: else")
                }
            }
        }

        viewModel.updateUserDetail.observe(this@VerifyBankAccountActivity) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        App.app.prefManager.userDetail = it.value?.data
                        CommonUtil.showSnackBar(
                            this,
                            it.value.message.toString(),
                            android.R.color.holo_green_dark
                        )

                    }
                    onBackPressed()
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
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

        viewModel.createRazorpayXAccount.observe(this@VerifyBankAccountActivity) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.ok == true) {
                        val params = HashMap<String, Any>()
                        params["paymentDetails"] = transformedData // Pass as an object
                        params["fund_account_id"] = it.value.fund?.id ?: ""
                        params["isbankVerify"] = true
                        viewModel.updateUserDetail(token, params)
                    }
                    onBackPressed()
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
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

    private fun initView() {
        binding.toolbar.tvTittle.text = "Verify Bank Account"
        val apiKey = BuildConfig.RZP_LIVE
        // val apiSecret = "YOUR_API_SECRET"
        val credentials = "$apiKey"
        authHeader = "Basic " + Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
        userName = App.app.prefManager.userDetail?.fullName ?: ""
        Log.e(TAG, "initView: " + userName)
        binding.nameEt.setText(userName)
        binding.nameEt.isEnabled = false
        binding.nameEt.isClickable = false
        binding.nameEt.isFocusable = false
    }

    private fun listener() {
        /* binding.btnContinue.setOnClickListener {
             val payoutRequest = RazorPayValidationRes(
                 account_number = binding.editText.text.trim().toString(),
                 fund_account = FundAccount(
                     account_type = "bank_account",
                     bank_account = BankAccount(
                         name = "Test",
                         ifsc = binding.editDate.text.trim().toString(),
                         account_number = binding.editText.text.trim().toString()
                     ),
                     contact = Contact(
                         name = "Account Holder Name",
                         email = "email@example.com",
                         contact = "phone_number"
                     )
                 ),
                 amount = 0,  // Amount in paise
                 currency = "INR",
                 mode = "IMPS",
                 purpose = "payout"
             )
             val call = RazorPayRestClient.instance.razorPayValidation(authHeader, payoutRequest)
             call.enqu(object : Callback<RazorPayPostModel> {
                 override fun onResponse(call: Call<RazorPayPostModel>, response: Response<RazorPayPostModel>) {
                     if (response.isSuccessful) {
                         val payoutResponse = response.body()
                         Log.d("MainActivity", "Payout successful: $payoutResponse")
                     } else {
                         Log.e("MainActivity", "Payout failed: ${response.errorBody()?.string()}")
                     }
                 }

                 override fun onFailure(call: Call<RazorPayPostModel>, t: Throwable) {
                     Log.e("MainActivity", "Error: ${t.message}")
                 }
             })
         }*/
        binding.btnContinue.setOnClickListener {
            finish()
        }

        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnContinue.setOnClickListener {
            val name = binding.nameEt.text.toString()
            if (name.isNullOrEmpty()) {
                Toast.makeText(this, "Please enter name...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val accountNumber = binding.editText.text.toString()
            if (accountNumber.isNullOrEmpty()) {
                Toast.makeText(this, "Please enter account number...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val reEnterAccountNum = binding.editPan.text.toString()
            if (reEnterAccountNum.isNullOrEmpty() || reEnterAccountNum != accountNumber) {
                Toast.makeText(this, "Please enter same account number...", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            val ifsc = binding.editDate.text.toString()
            if (ifsc.isNullOrEmpty()) {
                Toast.makeText(this, "Please enter ifsc code...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val taskId = UUID.randomUUID().toString()
            bankData = BankAccountData(
                account_number = reEnterAccountNum,
                ifsc = ifsc,
                consent = "Y",
                name_to_match = name,
                consent_text = "I hear by declare my consent agreement for fetching my information via ZOOP API"
            )
            bankData?.let {
                val request = BanAccountVerificationRequest(
                    mode = "sync",
                    data = it,
                    task_id = taskId
                )

                viewModel.verifyBankAccount(request)
            } ?: run {
                Toast.makeText(
                    this@VerifyBankAccountActivity, "Some Error Occurred, Please try again later",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}


data class BanAccountVerificationRequest(
    val mode: String,
    val data: BankAccountData,
    val task_id: String
)

data class BankAccountData(
    val account_number: String,
    val ifsc: String,
    val consent: String,
    val name_to_match: String,
    val consent_text: String
)