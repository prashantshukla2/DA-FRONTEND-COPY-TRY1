package com.dream.dream_ias.fragments

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import com.dream.dream_ias.activity.RegistrationActivity
import com.dream.dream_ias.activity.login.LoginActivity
import com.dream.dream_ias.databinding.FragmentEnterYourDetailBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import okhttp3.internal.cacheGet

class EnterDetailFragment : BaseRegistrationFragment<FragmentEnterYourDetailBinding>() {
    override fun onContinue() {
        val activity = requireActivity() as RegistrationActivity
       /* if (!CommonUtil.isValidEmail(binding.email.text.toString().trim())){
            CommonUtil.showSnackBar(binding.root.context,"Please Enter valid Email Address",android.R.color.holo_red_light)
        }else if (TextUtils.isEmpty(binding.firstName.text.toString().trim())){
            CommonUtil.showSnackBar(binding.root.context,"Please Enter First Name",android.R.color.holo_red_light)
        }else if (TextUtils.isEmpty(binding.lastName.text.toString().trim())){
            CommonUtil.showSnackBar(binding.root.context,"Please Enter Last Name",android.R.color.holo_red_light)
        }
        else{
            activity.params["email"] = binding.email.text.toString().trim()
            activity.params["firstName"] = binding.firstName.text.toString().trim()
            activity.params["lastName"] = binding.lastName.text.toString().trim()
            moveToNext()
        }*/

        if (TextUtils.isEmpty(binding.fullName.text.toString().trim())){
            CommonUtil.showSnackBar(binding.root.context,"Please Enter Full Name",android.R.color.holo_red_light)
        }/*else if (TextUtils.isEmpty(binding.lastName.text.toString().trim())){
            CommonUtil.showSnackBar(binding.root.context,"Please Enter Last Name",android.R.color.holo_red_light)
        }*/ else{
            activity.params["email"] = binding.email.text.toString().trim()
            activity.params["fullName"] = binding.fullName.text.toString().trim()
//            activity.params["lastName"] = binding.lastName.text.toString().trim()
            activity.params["deviceToken"] = App.app.prefManager.deviceToken
            moveToNext()
        }

    }

    override fun getLayout(): FragmentEnterYourDetailBinding {
        return FragmentEnterYourDetailBinding.inflate(layoutInflater)


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            initView()
            listener()
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

    private fun listener() {
        binding.tvSkip.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }
    }

    private fun initView() {

    }
}