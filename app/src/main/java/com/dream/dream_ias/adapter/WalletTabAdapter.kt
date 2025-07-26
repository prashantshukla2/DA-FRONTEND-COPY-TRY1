package com.dream.dream_ias.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.dream.dream_ias.fragments.WalletTabFragment

class WalletTabAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {
    
    private val tabTypes = listOf("deposits", "winnings", "entry_fee", "withdraws")
    
    override fun getItemCount(): Int = tabTypes.size
    
    override fun createFragment(position: Int): Fragment {
        return WalletTabFragment.newInstance(tabTypes[position])
    }
    
    fun getTabType(position: Int): String {
        return tabTypes[position]
    }
} 