package com.dream.dream_ias.fragments

import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.dream.dream_ias.activity.RegistrationActivity
import com.dream.dream_ias.databinding.FragmentConfirmAccountBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class VerifyFragment : BaseRegistrationFragment<FragmentConfirmAccountBinding>() {

    private var phoneVerified: Boolean = false
    private lateinit var code1: String
    private lateinit var verificationId: String
    lateinit var mAuth: FirebaseAuth
    private var countDownTimer: CountDownTimer? = null

     private val viewModel: AuthViewModel by lazy {
         ViewModelProvider(this)[AuthViewModel::class.java]
     }
    private val TAG = "VerifyFragment"
    override fun onContinue() {
        try {
            if (App.app.prefManager.getOtp == currentCode) {
                moveToNext()
            } else {
                CommonUtil.showSnackBar(
                    requireContext(),
                    "Please enter valid Otp!!",
                    android.R.color.holo_red_light
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val currentCode
        get() = binding.etOne.text.trim().toString() + binding.etTwo.text.trim()
            .toString() + binding.etThree.text.trim().toString() + binding.etFour.text.trim()
            .toString() + binding.etFive.text.trim().toString() + binding.etsix.text.trim()
            .toString()

    override fun getLayout(): FragmentConfirmAccountBinding {
        return FragmentConfirmAccountBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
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

            initView()
            startTimer()
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }


    private fun initView() {
        mAuth = FirebaseAuth.getInstance()
        //startTimer()

        viewModel.sendOtpliveData.observe(requireActivity()) {
            when (it) {
                is Resource.Loading -> Loaders.show(requireContext())
                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.code == Constants.SUCCESS)
                        App.app.prefManager.getOtp = it.value.data?.otp ?: ""
                    startTimer()
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        requireContext(),
                        it.throwable?.getError(requireContext())?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> Loaders.hide()
            }
        }

        /*  viewModel.sendOtpliveData.observe(this) {
              when (it) {
                  is Resource.Loading -> {
                      Loaders.show(requireContext())
                      Log.d("TAG", "observer: Loading")
                  }
                  is Resource.Success -> {
                      Loaders.hide()
                      if (it.value?.code == Constants.SUCCESS) {
                          App.app.prefManager.getOtp = it.value.data?.otp ?: ""
                          moveToNext()
                      } else {
                          Loaders.hide()

                      }
                  }
                  is Resource.Failure -> {
                      Loaders.hide()
                      ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                  }
                  is Resource.Error -> {
                      Loaders.hide()
                      CommonUtil.showSnackBar(
                          requireContext(),
                          it.throwable?.getError(requireContext())?.message.toString(),
                          android.R.color.holo_red_light
                      )
                  }
                  else -> {
                      Loaders.hide()
                  }
              }
          }*/

        binding.phonenumber.text =
            "+" + activity.countryCode + activity.params.get("phoneNumber").toString()


//        sendVerificationCode(activity.params.get("phoneNumber").toString())
    }

    private fun sendVerificationCode(number: String) {
        // Send OTP to the user's phone number
        val options = mAuth.let {
            PhoneAuthOptions.newBuilder(it)
                .setPhoneNumber(number) // Phone number to verify
                .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                .setActivity(requireActivity()) // Activity (for callback binding)
                .setCallbacks(mCallBack) // OnVerificationStateChangedCallbacks
                .build()
        }
        if (options != null) {
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }

    private val mCallBack = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onCodeSent(
            s: String,
            forceResendingToken: PhoneAuthProvider.ForceResendingToken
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
            Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
        }
    }

    private fun verifyCode(code: String) {
//         Verify the code using PhoneAuthCredential
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        mAuth.signInWithCredential(credential)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    // If the code is correct and the task is successful,
                    // send the user to the new activity.
                    phoneVerified = true

                } else {
                    phoneVerified = false
                    // If the code is not correct, display an error message.
                    Toast.makeText(requireActivity(), task.exception?.message, Toast.LENGTH_LONG)
                        .show()
                }
            }
    }


    private var backClicked = false
    private val backKeyListener = View.OnKeyListener { v, keyCode, event ->
        if (keyCode == KeyEvent.KEYCODE_DEL) {
            Log.d(TAG, "back clicked")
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
                Log.d(TAG, "afterTextChanged: ${currentCode.length}")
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

    /*fun startTimer() {
        if (countDownTimer != null) {
            countDownTimer?.cancel()
            countDownTimer = null
        }
        countDownTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000 % 60
                val secondsString = if (seconds < 10) "0$seconds" else "$seconds"
                binding.tvTimer.text = "00:${secondsString}s"
                binding.tvResend.visibility = View.GONE

            }

            override fun onFinish() {
                binding.tvTimer.text = "00"
                binding.tvTimer.visibility = View.GONE
                binding.tvResend.visibility = View.VISIBLE
            }
        }
        countDownTimer?.start()
    }*/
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
              /*  ToastUtils.showToast(requireContext(),"api hit")*/
               /* binding.tvResend.setOnClickListener {
                    viewModel.sendOtp(phoneNumber ?: "")
                }*/

          /*      activity.params["phoneNumber"] = binding.etPhone.text.toString().trim()
                viewModel.sendOtp(binding.etPhone.text.trim().toString())*/
               val phonenum =activity.params.get("phoneNumber").toString()
                viewModel.sendOtp(phonenum ?:"")
            }
        }
        timer?.start()
    }
}

