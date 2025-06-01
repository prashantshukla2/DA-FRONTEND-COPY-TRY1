package com.dream.dream_ias.fragments

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.RegistrationActivity
import com.dream.dream_ias.activity.help.PrivacyPolicyActivity
import com.dream.dream_ias.activity.login.LoginActivity
import com.dream.dream_ias.databinding.FragmentPhoneBinding
import com.dream.dream_ias.fragments.practiceTests.CompletedPracticeFragment
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel

class PhoneNumberFragment : BaseRegistrationFragment<FragmentPhoneBinding>() {
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun onContinue() {
        activity.countryCode = binding.countryCodePicker.selectedCountryCode
        val phoneNumber = binding.etPhone.text.toString().trim()
        if (!CommonUtil.isValidMobile1(phoneNumber)) {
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
            Loaders.show(requireContext())
            val token = App.app.prefManager.loginData?.jwtToken.toString()
            viewModel.checkPhone(token, binding.etPhone.text.trim().toString()) {
                Loaders.hide()
                if (it) {
                    CommonUtil.showSnackBar(
                        requireContext(),
                        "Phone number already exists.",
                        android.R.color.holo_red_light
                    )
                } else {
                    activity.params["phoneNumber"] = binding.etPhone.text.toString().trim()
                    viewModel.sendOtp(binding.etPhone.text.trim().toString())
                }
            }
        }


    }

    override fun getLayout(): FragmentPhoneBinding {
        return FragmentPhoneBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            setPolicyString(
                ContextCompat.getString(
                    requireContext(),
                    R.string.i_agree_to_dream_ias_s_terms_amp_conditions
                )
            )

            binding.tvAlreadyHaveAnAccount.setOnClickListener {
                startActivity(Intent(requireActivity(), LoginActivity::class.java))
            }
            viewModel.sendOtpliveData.observe(this) {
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
            }
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

    fun setPolicyString(text: String) {
        val spannableString = SpannableString(text)
        // Define the clickable span for "Terms & Conditions"
        val termsClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(
                    Intent(
                        requireContext(),
                        PrivacyPolicyActivity::class.java
                    ).putExtra("from", "terms")
                )
            }
        }

        // Define the clickable span for "Privacy Policy"
        val privacyClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                // Launch Privacy Policy activity or open in a browser
                val intent = Intent(requireContext(), PrivacyPolicyActivity::class.java)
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