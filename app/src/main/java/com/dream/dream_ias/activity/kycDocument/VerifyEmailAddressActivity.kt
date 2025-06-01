package com.dream.dream_ias.activity.kycDocument

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.wallet.FilterWalletBottomSheet
import com.dream.dream_ias.databinding.ActivityVerifyEmailAddressBinding
import com.dream.dream_ias.databinding.ConfirmAccountBottomsheetBinding
import com.dream.dream_ias.util.CommonUtil
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.lang.Exception

class VerifyEmailAddressActivity : BaseActivity<ActivityVerifyEmailAddressBinding>() {
    lateinit var bottomSheetDialog: BottomSheetDialog
    lateinit var confrim_bottom_Sheet: ConfirmAccountBottomsheetBinding
    override fun getLayout(): ActivityVerifyEmailAddressBinding {
        return ActivityVerifyEmailAddressBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            initView()
            listener()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)

        }
    }

    private fun initView() {
        binding.toolbar.tvTittle.text = "Email Address"
    }

    private fun listener() {
        binding.btnContinue.setOnClickListener {
            finish()
        }
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.textView38.setOnClickListener {
            ConfirmYourAccount().apply {
                show(
                    this@VerifyEmailAddressActivity.supportFragmentManager,
                    FilterWalletBottomSheet.TAG
                )
            }
        }

    }

}