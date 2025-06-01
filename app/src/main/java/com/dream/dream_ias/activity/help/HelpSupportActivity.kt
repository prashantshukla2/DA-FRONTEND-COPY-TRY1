package com.dream.dream_ias.activity.help

import android.os.Bundle
import android.util.Log
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.databinding.ActivityHelpSupportBinding
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.getProperText
import com.dream.dream_ias.util.openLink

class HelpSupportActivity : BaseActivity<ActivityHelpSupportBinding>() {
    override fun getLayout(): ActivityHelpSupportBinding {
        return ActivityHelpSupportBinding.inflate(layoutInflater)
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
        CommonUtil.clearLightStatusBar(this)
        CommonUtil.themeSet(this, window)
        binding.toolbar.tvTittle.text = "Help & Support"

    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.ivTwitter.setOnClickListener {
            openLink(this, "https://twitter.com")
        }

        binding.ivDiscord.setOnClickListener {
            openLink(this, "https://discord.com")
        }

        binding.ivInsta.setOnClickListener {
            openLink(this, "https://instagram.com/")
        }
    }
}