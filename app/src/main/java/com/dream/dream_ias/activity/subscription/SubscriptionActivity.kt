package com.dream.dream_ias.activity.subscription

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.databinding.ActivitySubscriptionBinding
import com.dream.dream_ias.fragments.subScription.ActiveFragment
import com.dream.dream_ias.fragments.subScription.ExpiredFragment
import com.dream.dream_ias.util.CommonUtil
import com.google.android.material.tabs.TabLayoutMediator
import java.lang.Exception

class SubscriptionActivity : BaseActivity<ActivitySubscriptionBinding>() {
    override fun getLayout(): ActivitySubscriptionBinding {
        return ActivitySubscriptionBinding.inflate(layoutInflater)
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
        binding.toolbar.tvTittle.text = "Subscription"
        binding.viewpagr.adapter = ScreenSlidePagerAdapter(this)
        TabLayoutMediator(binding.tabLay, binding.viewpagr) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Active"
                }
                1 -> {
                    tab.text = "Expired"

                }

            }
        }.attach()
    }

    private inner class ScreenSlidePagerAdapter(fa: FragmentActivity) : FragmentStateAdapter(fa) {
        override fun getItemCount(): Int = 2

        override fun createFragment(position: Int): Fragment {

            when (position) {
                0 -> {
                    return ActiveFragment()
                }
                1 -> {
                    return ExpiredFragment()
                }

            }


            return ActiveFragment()
        }
    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}