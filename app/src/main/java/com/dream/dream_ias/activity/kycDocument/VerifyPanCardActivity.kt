package com.dream.dream_ias.activity.kycDocument

import android.content.ContentValues.TAG
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import com.amazonaws.auth.policy.Resource
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.databinding.ActivityVerifyPanCardBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.show
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.gson.Gson
import java.lang.Exception
import java.text.SimpleDateFormat
import java.util.*

class VerifyPanCardActivity : BaseActivity<ActivityVerifyPanCardBinding>() {

    private val viewModel: AuthViewModel by viewModels()

    override fun getLayout(): ActivityVerifyPanCardBinding {
        return ActivityVerifyPanCardBinding.inflate(layoutInflater)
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

    private fun observer() {
        viewModel.verifyPan.observe(this@VerifyPanCardActivity) {
            when (it) {
                is com.dream.dream_ias.util.Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(TAG, "observer: Loading")
                }

                is com.dream.dream_ias.util.Resource.Success -> {
                    Log.e(TAG, "observerDataPanVerification: " + it.value.toString())
                    Log.e(TAG, "observerDataPanVerification: " + it.value?.result)
                    if (it.value?.response_code == "100") {
                        if (it.value?.result?.name_match_score == "100.00") {

                            val token = App.app.prefManager.loginData?.jwtToken.toString()
                            val gson = Gson()

                            val transformedData = mapOf(
                                "request_id" to it.value?.request_id,
                                "task_id" to it.value?.task_id,
                                "group_id" to it.value?.group_id,
                                "success" to it.value?.success,
                                "response_code" to it.value?.response_code,
                                "response_message" to it.value?.response_message,
                                "metadata" to mapOf(
                                    "billable" to it.value?.metadata?.billable
                                ),
                                "result" to mapOf(
                                    "pan_number" to it.value?.result?.pan_number,
                                    "pan_status" to it.value?.result?.pan_status,
                                    "user_full_name" to it.value?.result?.user_full_name,
                                    "name_match_score" to it.value?.result?.name_match_score,
                                    "pan_type" to it.value?.result?.pan_type
                                ),
                                "request_timestamp" to it.value?.request_timestamp,
                                "response_timestamp" to it.value?.response_timestamp
                            )

                            val params = HashMap<String, Any>()
                            params["kycData"] = transformedData
                            params["isPanVerify"] = true

                            viewModel.updateUserDetail(token, params)
                        } else {
                            Loaders.hide()
                            Toast.makeText(
                                this,
                                "Please enter valid name according to the pan card",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Loaders.hide()
                        Toast.makeText(
                            this,
                            it.value?.response_message.toString(),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                }

                is com.dream.dream_ias.util.Resource.Error -> {
                    Log.d(TAG, "observer: Error")
                    Loaders.hide()
                    it.throwable?.getError(this)?.message.toString().show(
                        binding,
                        com.dream.dream_ias.R.color.red
                    )
                }

                is com.dream.dream_ias.util.Resource.Failure -> {
                    Log.d(TAG, "observer: Failure")
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    Log.d(TAG, "observer: else")
                }
            }
        }

        viewModel.updateUserDetail.observe(this@VerifyPanCardActivity) {
            when (it) {
                is com.dream.dream_ias.util.Resource.Loading -> {
                    Loaders.show(this)
                    Log.d(TAG, "observer: Loading")
                }

                is com.dream.dream_ias.util.Resource.Success -> {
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

                is com.dream.dream_ias.util.Resource.Failure -> {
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
        binding.toolbar.tvTittle.text = "Verify Pan Card"
        binding.editText.isClickable = false
        binding.editText.text = Editable.Factory.getInstance().newEditable(
            App.app.prefManager.userDetail?.fullName ?: ""
        )
    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.btnContinue.setOnClickListener {
            finish()
        }
        binding.editDate.setOnClickListener {
            MaterialDatePicker.Builder.datePicker().setSelection(Date().time).build().apply {
                show(supportFragmentManager, this@VerifyPanCardActivity.toString())
                addOnPositiveButtonClickListener {
                    binding.editDate.setText(
                        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(
                            Date(it)
                        )
                    )
                }
            }
        }
        binding.btnContinue.setOnClickListener {
            val name = binding.editText.text.toString()
            if (name.isNullOrEmpty()) {
                Toast.makeText(this, "Name not be null...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val panNumber = binding.editPan.text.toString()
            if (panNumber.isNullOrEmpty() || panNumber.length != 10) {
                Toast.makeText(
                    this,
                    "Please enter 10 digits Pan card number...",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            //Call Zoom.one api call for check the pan Card verification here
            val taskId = UUID.randomUUID().toString()
            val panData = PanData(
                customer_pan_number = panNumber,
                pan_holder_name = name,
                consent = "Y",
                consent_text = "I hear by declare my consent agreement for fetching my information via ZOOP API"
            )
            val request = PanVerificationRequest(
                mode = "sync",
                data = panData,
                task_id = taskId
            )
            viewModel.verifyPan(request)
        }

    }
}


data class PanVerificationRequest(
    val mode: String,
    val data: PanData,
    val task_id: String
)

data class PanData(
    val customer_pan_number: String,
    val pan_holder_name: String,
    val consent: String,
    val consent_text: String
)
