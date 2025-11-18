package com.dream.dream_ias.activity.notification

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ContentValues.TAG
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.login.LoginActivity
import com.dream.dream_ias.databinding.ActivityNotificationBinding
import com.dream.dream_ias.databinding.DialogInsufficientFundsBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel
import java.lang.Exception

class NotificationActivity : BaseActivity<ActivityNotificationBinding>() {

    private val viewModel: AuthViewModel by viewModels()

    override fun getLayout(): ActivityNotificationBinding {
        return ActivityNotificationBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            initView()
            listener()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun initView() {
        binding.toolbar.tvTittle.text = "Settings"
        Log.e(TAG, "initView: " + App.app.prefManager.alarmChoice)
    }

    private fun listener() {
        viewModel.deleteAccountResponse.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        CommonUtil.showSnackBar(
                            this, it.value.message.toString(), android.R.color.holo_green_dark
                        )
                        App.app.prefManager.clearPreferences()
                        App.app.prefManager.isTutorial = true
                        App.app.prefManager.isloggedIn = false
                        startActivity(
                            Intent(this, LoginActivity::class.java).setFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_CLEAR_TASK
                            )
                        )
                        finishAffinity()

                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            binding.root.context, it.value?.message, android.R.color.holo_red_light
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
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.llDeleteAccount.setOnClickListener {
            showInsufficientFundsDialog("Do you want to delete your account?")
        }

        binding.alarmSettingsTv.setOnClickListener {
            //Open alram options dialog
            showAalarmSettingsDialog()
        }
    }

    @SuppressLint("ResourceType")
    private fun showAalarmSettingsDialog() {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.alarm_settings)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
        val soundTv: TextView = dialog.findViewById(R.id.soundTv)
        val beepTv: TextView = dialog.findViewById(R.id.beepTv)
        val vibrationTv: TextView = dialog.findViewById(R.id.vibrationTv)
        val saveBtn: TextView = dialog.findViewById(R.id.saveBtn)
        val cancelBtn: TextView = dialog.findViewById(R.id.cancelBtn)

        val defaultBackgroundTint = ContextCompat.getColorStateList(this, android.R.color.white)
        val selectedBackgroundTint = ColorStateList.valueOf(Color.parseColor("#FFF5E8"))
        val savedChoice = App.app.prefManager.alarmChoice

        when (savedChoice) {
            soundTv.text.toString() -> {
                soundTv.backgroundTintList = selectedBackgroundTint
            }

            beepTv.text.toString() -> {
                beepTv.backgroundTintList = selectedBackgroundTint
            }

            vibrationTv.text.toString() -> {
                vibrationTv.backgroundTintList = selectedBackgroundTint
            }
        }

        var typeSave = ""

        fun resetBackgroundTint() {
            soundTv.backgroundTintList = defaultBackgroundTint
            beepTv.backgroundTintList = defaultBackgroundTint
            vibrationTv.backgroundTintList = defaultBackgroundTint
        }

        soundTv.setOnClickListener {
            typeSave = soundTv.text.toString()
            resetBackgroundTint()
            soundTv.backgroundTintList = selectedBackgroundTint
        }

        beepTv.setOnClickListener {
            typeSave = beepTv.text.toString()
            resetBackgroundTint()
            beepTv.backgroundTintList = selectedBackgroundTint
        }

        vibrationTv.setOnClickListener {
            typeSave = vibrationTv.text.toString()
            resetBackgroundTint()
            vibrationTv.backgroundTintList = selectedBackgroundTint
        }

        cancelBtn.setOnClickListener {
            dialog.dismiss()
        }
        saveBtn.setOnClickListener {
            //Save here the choice of the user
            App.app.prefManager.alarmChoice = typeSave
            dialog.dismiss()
        }

        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun showInsufficientFundsDialog(desc: String) {
        val dialog = Dialog(this)
        val dialogBinding = DialogInsufficientFundsBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.setCancelable(true)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.tvMessage.text = desc

        dialogBinding.btnAddMoney.text = "Okay"
        dialogBinding.btnAddMoney.setOnClickListener {
            viewModel.deleteAccount(App.app.prefManager.loginData?.jwtToken.toString())
            dialog.dismiss()
        }

        dialog.show()
    }


}