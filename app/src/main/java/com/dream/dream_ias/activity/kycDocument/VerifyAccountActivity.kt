package com.dream.dream_ias.activity.kycDocument

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.databinding.ActivityVerifyAccountBinding
import com.dream.dream_ias.util.AlarmManagerHelper
import com.dream.dream_ias.util.AlarmUtils
import com.dream.dream_ias.util.App

class VerifyAccountActivity : BaseActivity<ActivityVerifyAccountBinding>() {
    override fun getLayout(): ActivityVerifyAccountBinding {
        return ActivityVerifyAccountBinding.inflate(layoutInflater)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            initView()
            listener()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun initView() {
        binding.toolbar.tvTittle.text = "Verify Account"
        binding.textView34.text = "+91"+App.app.prefManager.userDetail?.phoneNumber.toString()


        // Check for the required permission before setting the alarm
        if (isExactAlarmPermissionGranted()) {
            Log.d("VerifyAccountActivity", "Permission granted for exact alarm")

            val triggerTimeMillis = System.currentTimeMillis() + 10 * 1000 // Trigger after 10 seconds
           // AlarmManagerHelper.setCustomAlarm(this ,"TestStartsIn", triggerTimeMillis)
        } else {
            // Request permission if not granted
            Log.d("VerifyAccountActivity", "Permission required for exact alarm")

            requestExactAlarmPermission()
        }
    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.constraintLayout12.setOnClickListener {
            startActivity(Intent(this, VerifyEmailAddressActivity::class.java))
        }
        binding.constraintLayout13.setOnClickListener {
            startActivity(Intent(this, VerifyPanCardActivity::class.java))
        }
        binding.constraintLayout14.setOnClickListener {
            startActivity(Intent(this, VerifyBankAccountActivity::class.java))
        }
    }

    private fun isExactAlarmPermissionGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SCHEDULE_EXACT_ALARM
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Permission is not required for versions below Android 12
        }
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Request the permission
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.SCHEDULE_EXACT_ALARM),
                REQUEST_CODE_PERMISSION
            )
        }
    }

    // Handle permission result in onRequestPermissionsResult
    @RequiresApi(Build.VERSION_CODES.M)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        Log.d("VerifyAccountActivity", "onRequestPermissionsResult called")
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSION) {
            Log.d("VerifyAccountActivity", "Permission granted, setting alarm")

            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, now set the alarm
                val triggerTimeMillis = System.currentTimeMillis() + 10 * 1000 // Trigger after 10 seconds
                //AlarmManagerHelper.setCustomAlarm(this ,"TestStartsIn", triggerTimeMillis)

            } else {
                Log.d("VerifyAccountActivity", "Permission denied")

                // Permission denied, handle accordingly (e.g., show a message)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (App.app.prefManager.userDetail?.isbankVerify == true) {
            binding.imageView1511.setImageResource(R.drawable.verify)
            binding.constraintLayout14.isClickable = false
        } else {
            binding.imageView15.setImageResource(R.drawable.forword_arrow)
        }
        if (App.app.prefManager.userDetail?.isPanVerify == true) {
            binding.imageView151.setImageResource(R.drawable.verify)
            binding.constraintLayout13.isClickable = false
        } else {
            binding.imageView151.setImageResource(R.drawable.forword_arrow)
        }
    }

    companion object {
        private const val REQUEST_CODE_PERMISSION = 1001
    }
}
