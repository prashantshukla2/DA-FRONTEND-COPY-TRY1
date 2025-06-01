package com.dream.dream_ias.activity.login

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.HomeActivity
import com.dream.dream_ias.databinding.ActivityOtpVerificationBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.lang.Exception
import java.util.concurrent.TimeUnit

class OtpVerificationActivity : BaseActivity<ActivityOtpVerificationBinding>() {

    private lateinit var code1: String
    private lateinit var verificationId: String
    private var phoneNumber: String? = ""
    private var countryCode: String? = ""
    private val TAG: String? = OtpVerificationActivity::class.java.name
    private val viewModel: AuthViewModel by viewModels()
    lateinit var mAuth: FirebaseAuth
    var smsBroadcastReceiver: SmsBroadcastReceiver? = null


    override fun getLayout(): ActivityOtpVerificationBinding {
        return ActivityOtpVerificationBinding.inflate(layoutInflater)
    }

    private val currentCode
        get() = binding.etOne.text.trim().toString() + binding.etTwo.text.trim()
            .toString() + binding.etThree.text.trim().toString() + binding.etFour.text.trim()
            .toString() + binding.etFive.text.trim().toString() + binding.etsix.text.trim()
            .toString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            initView()
            listener()
            observer()
            startTimer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun observer() {

        viewModel.userLogin.observe(this@OtpVerificationActivity) {
            when (it) {
                is Resource.Loading -> {
                    Log.d(TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    if (it.value?.status == Constants.SUCCESS) {
//                        shortToast(it.value.message)
//                        shortToast(it.value.message)
                        App.app.prefManager.loginData = it.value.data
                        App.app.prefManager.isloggedIn = true
                        startActivity(
                            Intent(
                                this@OtpVerificationActivity, HomeActivity::class.java
                            )
                        )
                        finish()
                    } else if (it.value?.status == Constants.STATUS_404) {
                        shortToast(it.value.message)
                    } else if (it.value?.status == Constants.STATUS_401) {
                        shortToast(it.value.message.toString())
                    } else if (it.value?.status == Constants.STATUS_FAILURE) {
                        shortToast(it.value.message.toString())
                    }
                }

                is Resource.Failure -> {
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    it.throwable?.getError(this)?.message.toString().show(
                        binding, com.dream.dream_ias.R.color.red
                    )
                }

                else -> {
                    shortToast("Something Went Wrong")
                }
            }
        }

        viewModel.sendOtpliveData.observe(this@OtpVerificationActivity) {
            when (it) {
                is Resource.Loading -> Loaders.show(this)
                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.code == Constants.SUCCESS) App.app.prefManager.getOtp =
                        it.value.data?.otp ?: ""
                    startTimer()
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> Loaders.hide()
            }
        }

    }

    private val otpReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val otp = intent.getStringExtra("otp")
            if (otp != null) {
                Log.e("smsretreiver", "$otp")
                binding.etOne.setText(otp)

                if (!otp.isNullOrEmpty()) {
                    binding.etOne.setText(otp[0].toString())
                }
                if (!otp.isNullOrEmpty()) {
                    binding.etTwo.setText(otp[1].toString())
                }
                if (!otp.isNullOrEmpty()) {
                    binding.etThree.setText(otp[2].toString())
                }
                if (!otp.isNullOrEmpty()) {
                    binding.etFour.setText(otp[3].toString())
                }
                if (!otp.isNullOrEmpty()) {
                    binding.etFive.setText(otp[4].toString())
                }
                if (!otp.isNullOrEmpty()) {
                    binding.etsix.setText(otp[5].toString())
                }
            }
        }

    }

    private fun initView() {
        binding.etOne.addTextChangedListener(textChangeListener)
        binding.etTwo.addTextChangedListener(textChangeListener)
        binding.etThree.addTextChangedListener(textChangeListener)
        binding.etFour.addTextChangedListener(textChangeListener)
        binding.etFive.addTextChangedListener(textChangeListener)
        binding.etsix.addTextChangedListener(textChangeListener)
        binding.etOne.setOnKeyListener(backKeyListener)
        binding.etTwo.setOnKeyListener(backKeyListener)
        binding.etThree.setOnKeyListener(backKeyListener)
        binding.etFour.setOnKeyListener(backKeyListener)
        binding.etFive.setOnKeyListener(backKeyListener)
        binding.etsix.setOnKeyListener(backKeyListener)

        phoneNumber = intent.getStringExtra("phoneNumber")?.trim()
        countryCode = intent.getStringExtra("countryCode")?.trim()

        binding.textView12.text = "+" + countryCode + "" + phoneNumber

        mAuth = FirebaseAuth.getInstance()
        smsBroadcastReceiver = SmsBroadcastReceiver()
        startSmsRetriever()
    }

    private fun startSmsRetriever() {


        // Get an instance of SmsRetrieverClient, used to start listening for a matching
// SMS message.
        val client = SmsRetriever.getClient(this)


// Starts SmsRetriever, which waits for ONE matching SMS message until timeout
// (5 minutes). The matching SMS message will be sent via a Broadcast Intent with
// action SmsRetriever#SMS_RETRIEVED_ACTION.
        val task = client.startSmsRetriever()


// Listen for success/failure of the start Task. If in a background thread, this
// can be made blocking using Tasks.await(task, [timeout]);
        task.addOnSuccessListener {
            // Successfully started retriever, expect broadcast intent
            // ...

            Log.e("smsretreiver", "started")
        }

        task.addOnFailureListener {
            // Failed to start retriever, inspect Exception for more details
            // ...
            Log.e("smsretreiver", "failed")

        }
    }

    private fun sendVerificationCode(number: String) {
        // Send OTP to the user's phone number
        val options = mAuth.let {
            PhoneAuthOptions.newBuilder(it).setPhoneNumber(number) // Phone number to verify
                .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                .setActivity(this) // Activity (for callback binding)
                .setCallbacks(mCallBack) // OnVerificationStateChangedCallbacks
                .build()
        }
        if (options != null) {
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }

    override fun onStart() {
        super.onStart()
        try {
            // Register for SMS retrieved broadcast
            val intentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                registerReceiver(smsBroadcastReceiver, intentFilter, RECEIVER_EXPORTED)
            } else {
                registerReceiver(smsBroadcastReceiver, intentFilter)
            }
            Log.e("smsretreiver", "reciverRegistered")

            // Register a local broadcast receiver for OTP updates
            LocalBroadcastManager.getInstance(this)
                .registerReceiver(otpReceiver, IntentFilter("OTP_RECEIVED"))
        } catch (e: Exception) {

        }

    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(smsBroadcastReceiver)
            LocalBroadcastManager.getInstance(this).unregisterReceiver(otpReceiver)
        } catch (e: Exception) {

        }

    }

//    // BroadcastReceiver to handle OTP updates
//    private val otpReceiver = object : BroadcastReceiver() {
//        override fun onReceive(context: Context, intent: Intent) {
//            val otp = intent.getStringExtra("otp")
//            if (otp != null) {
//                Log.e("smsretreiver", "$otp")
//                binding.firstPinView.setText(otp)
//            }
//        }
//    }

    private val mCallBack = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onCodeSent(
            s: String, forceResendingToken: PhoneAuthProvider.ForceResendingToken
        ) {
            super.onCodeSent(s, forceResendingToken)
            // When we receive the OTP, store it in the verificationId variable
            verificationId = s
        }

        override fun onVerificationCompleted(phoneAuthCredential: PhoneAuthCredential) {
            code1 = phoneAuthCredential.smsCode.toString()
            Log.d("countrycodemintu", code1.toString())
            if (code1 != null) {
//                binding.firstPinView.setText(code1)
                verifyCode(code1)
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            // Display an error message with Firebase exception
            Toast.makeText(this@OtpVerificationActivity, e.message, Toast.LENGTH_LONG).show()
        }
    }

    private fun verifyCode(code: String) {
//         Verify the code using PhoneAuthCredential
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        mAuth.signInWithCredential(credential).addOnCompleteListener(this@OtpVerificationActivity,
            OnCompleteListener<AuthResult> { task ->
                if (task.isSuccessful) {
                    // If the code is correct and the task is successful,
                    // send the user to the new activity.

                } else {
                    // If the code is not correct, display an error message.
                    Toast.makeText(
                        this@OtpVerificationActivity, task.exception?.message, Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private var backClicked = false
    private val backKeyListener = View.OnKeyListener { v, keyCode, event ->
        if (keyCode == KeyEvent.KEYCODE_DEL) {
            Log.d("TAG", "back clicked")
            backClicked = true
            true
        } else backClicked = false
        false
    }

    private val textChangeListener = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

        }

        override fun afterTextChanged(s: Editable?) {
            if (!backClicked) {
                when (currentCode.length) {
                    0 -> binding.etOne.requestFocus()
                    1 -> binding.etTwo.requestFocus()
                    2 -> binding.etThree.requestFocus()
                    3 -> binding.etFour.requestFocus()
                    4 -> binding.etFive.requestFocus()
                    5 -> binding.etsix.requestFocus()
                }
            } else {
                Log.d("TAG", "afterTextChanged: ${currentCode.length}")
                when (currentCode.length) {
                    0 -> binding.etOne.requestFocus()
                    1 -> binding.etOne.requestFocus()
                    2 -> binding.etTwo.requestFocus()
                    3 -> binding.etThree.requestFocus()
                    4 -> binding.etFour.requestFocus()
                    5 -> binding.etFive.requestFocus()
                }
            }
        }
    }

    private fun listener() {
        binding.btnContinue.setOnClickListener {
            if (App.app.prefManager.getOtp == currentCode) {
                val params = HashMap<String, String>()
                params["phoneNumber"] = phoneNumber.toString()
                params["deviceToken"] = App.app.prefManager.deviceToken
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel.login(params)
                }
            } else {
                CommonUtil.showSnackBar(
                    this, "Please enter valid Otp!!", android.R.color.holo_red_light
                )
            }

        }
        binding.imageView4.setOnClickListener {
            finish()
        }
    }

    private var timer: CountDownTimer? = null

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingSeconds = millisUntilFinished / 1000
                val secText =
                    if (remainingSeconds < 10) "0$remainingSeconds" else remainingSeconds.toString()
                binding.tvResend.text = "You can resend code in $secText s"
            }

            override fun onFinish() {
                binding.tvResend.text = "Resend Code"
                binding.tvResend.setOnClickListener {
                    viewModel.sendOtp(phoneNumber ?: "")
                }
            }
        }
        timer?.start()
    }

}