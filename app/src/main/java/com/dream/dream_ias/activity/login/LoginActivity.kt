package com.dream.dream_ias.activity.login

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.ViewModelProvider
//import com.dream.dream_ias.AppSignatureHelper
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.HomeActivity
import com.dream.dream_ias.activity.RegistrationActivity
import com.dream.dream_ias.activity.help.PrivacyPolicyActivity
import com.dream.dream_ias.databinding.ActivityLoginBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import java.lang.Exception

class LoginActivity : BaseActivity<ActivityLoginBinding>() {

    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    lateinit var mAuth: FirebaseAuth
    private val TAG: String? = LoginActivity::class.java.name
    private var deviceToken: String? = ""
    private var phoneNumber: String? = ""
    private var countryCode: String? = ""
    override fun getLayout(): ActivityLoginBinding {
        return ActivityLoginBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("TAG", "Fetching FCM registration token failed", task.exception)
                    return@OnCompleteListener
                }

                // Get new FCM registration token
                deviceToken = task.result
                Log.d(ContentValues.TAG, "DeviceToken==>>: ${deviceToken} ")
                getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE).edit {
                    App.app.prefManager.deviceToken = deviceToken!!
                    apply()
                }
                App.app.prefManager.deviceToken = deviceToken!!
            })
            setPolicyString(
                ContextCompat.getString(
                    this,
                    R.string.i_agree_to_dream_ias_s_terms_amp_conditions
                )
            )
//              var demo = AppSignatureHelper(this)
//            demo.appSignatures
            initView()
            listener()
            observer()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)
        }

    }

    private fun observer() {
//        viewModel.userLogin.observe(this@LoginActivity){
//            when(it){
//                is Resource.Loading -> {
//                    Log.d(TAG, "observer: Loading")
//                }
//                is Resource.Success -> {
//                    if (it.value?.status == Constants.SUCCESS){
//                        shortToast(it.value?.message.toString())
//                        App.app.prefManager.loginData = it.value?.data
//                        App.app.prefManager.isloggedIn = true
//                        App.app.prefManager.isTutorial = true
//                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
//                        finish()
//                    } else {
//                        shortToast(it.value?.message.toString())
//                    }
//                }
//                is Resource.Failure ->{
//                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
//                }
//                else ->{
//                    shortToast("Something Went Wrong")
//                }
//            }
//        }
        viewModel.sendOtpliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.code == Constants.SUCCESS) {
                        App.app.prefManager.getOtp = it.value.data?.otp ?: ""
                        startActivity(
                            Intent(this, OtpVerificationActivity::class.java)
                                .putExtra("phoneNumber", phoneNumber)
                                .putExtra("countryCode", countryCode)
                        )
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
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                }
            }
        }
    }

    private fun initView() {

        mAuth = FirebaseAuth.getInstance()

    }

    private fun listener() {
        binding.textView11.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
//            finish()
        }
        binding.btnContinue.setOnClickListener {
            var type = "send"
//            if (type=="send"){
//                Toast.makeText(this, "Authentication error! \n error code #2003", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }

            phoneNumber = binding.phoneNumber.text.toString().trim()
            countryCode = binding.countryCodePicker.selectedCountryCode.toString()
            if (!CommonUtil.isValidMobile1(phoneNumber!!)) {
                CommonUtil.showSnackBar(
                    binding.root.context,
                    "Please Enter Valid Phone Number",
                    android.R.color.holo_red_light
                )
            } else if (!binding.checkBox.isChecked) {
                CommonUtil.showSnackBar(
                    binding.root.context,
                    "Please Select Privacy Policy and Terms and Conditions!!",
                    android.R.color.holo_red_light
                )
            } else {
                /* startActivity(
                     Intent(this, OtpVerificationActivity::class.java)
                         .putExtra("phoneNumber", phoneNumber)
                         .putExtra("countryCode", countryCode)
                 )*/
                val token = App.app.prefManager.loginData?.jwtToken.toString()

                viewModel.checkPhone(token, binding.phoneNumber.text.trim().toString()) {
                    Loaders.hide()
                    if (!it) {
                        CommonUtil.showSnackBar(
                            this,
                            "You're not registered with us. Please complete your registration to proceed.",
                            android.R.color.holo_red_light
                        )
                    } else {
                        val numberNew:String? = null
                        viewModel.sendOtp( binding.phoneNumber.text.trim().toString())
                    }
                }
//                startActivity(
//                    Intent(this, OtpVerificationActivity::class.java)
//                        .putExtra("phoneNumber", phoneNumber)
//                        .putExtra("countryCode", countryCode)
//                )
            }

//            val params = HashMap<String, String>()
//            params["phoneNumber"] = binding.phoneNumber.text.toString().trim()
//            CoroutineScope(Dispatchers.Main).launch {
//                viewModel.login(params)
//            }
        }
        binding.textView9.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java).putExtra("from", "terms"))
        }
        binding.textView10.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }

    }

    override fun onStart() {
        super.onStart()
        if (App.app.prefManager.isloggedIn) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }


    fun setPolicyString(text: String) {
        val spannableString = SpannableString(text)
        // Define the clickable span for "Terms & Conditions"
        val termsClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(
                    Intent(
                        this@LoginActivity,
                        PrivacyPolicyActivity::class.java
                    ).putExtra("from", "terms")
                )
            }
        }

        // Define the clickable span for "Privacy Policy"
        val privacyClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                // Launch Privacy Policy activity or open in a browser
                val intent = Intent(this@LoginActivity, PrivacyPolicyActivity::class.java)
                startActivity(intent)
            }
        }

        // Apply the clickable spans
        val termsStart = text.indexOf("Terms & Conditions")
        val privacyStart = text.indexOf("Privacy Policy")

        spannableString.setSpan(
            termsClick,
            termsStart,
            termsStart + "Terms & Conditions".length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            privacyClick,
            privacyStart,
            privacyStart + "Privacy Policy".length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.textView9.text = spannableString
        binding.textView9.movementMethod = LinkMovementMethod.getInstance()
    }

}