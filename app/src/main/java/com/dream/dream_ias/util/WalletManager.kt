package com.dream.dream_ias.util

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.dream.dream_ias.apiResponse.GetAmountRes
import com.dream.dream_ias.util.Resource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

object WalletManager {
    
    private val _walletData = MutableLiveData<Resource<GetAmountRes?>>()
    val walletData: LiveData<Resource<GetAmountRes?>> = _walletData
    
    private var isRefreshing = AtomicBoolean(false)
    private var lastRefreshTime = 0L
    private val REFRESH_COOLDOWN = 3000L // 3 seconds cooldown
    
    private var currentWalletAmount = 0
    private var currentWinningAmount = 0
    
    // Callback for wallet updates
    private var walletUpdateCallback: (() -> Unit)? = null
    
    fun setWalletUpdateCallback(callback: () -> Unit) {
        walletUpdateCallback = callback
    }
    
    fun getCurrentWalletAmount(): Int = currentWalletAmount
    
    fun getCurrentWinningAmount(): Int = currentWinningAmount
    
    fun refreshWallet(token: String, forceRefresh: Boolean = false) {
        val currentTime = System.currentTimeMillis()
        
        // Check if already refreshing
        if (!forceRefresh && isRefreshing.get()) {
            Log.d("WalletManager", "Wallet refresh already in progress, skipping...")
            return
        }
        
        // Check cooldown period
        if (!forceRefresh && currentTime - lastRefreshTime < REFRESH_COOLDOWN) {
            Log.d("WalletManager", "Wallet refresh within cooldown period, skipping...")
            return
        }
        
        isRefreshing.set(true)
        lastRefreshTime = currentTime
        
        Log.d("WalletManager", "Refreshing wallet data...")
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // This will be called from the ViewModel
                // The actual API call is handled by AuthViewModel
            } catch (e: Exception) {
                Log.e("WalletManager", "Error refreshing wallet: ${e.message}")
                isRefreshing.set(false)
            }
        }
    }
    
    fun updateWalletData(data: GetAmountRes?) {
        try {
            if (data?.data != null) {
                val walletData = data.data
                
                // Get deposit amount from totalAmount[0] (addedAmount) or use depositAmount field
                val depositAmount = walletData.totalAmount?.getOrNull(0)?.amount?.toInt() ?: walletData.depositAmount?.toInt() ?: 0
                
                // Get winning amount from totalAmount[1] (WinningAmount) or use winningAmount field
                val winningAmount = walletData.totalAmount?.getOrNull(1)?.amount?.toInt() ?: walletData.winningAmount?.toInt() ?: 0
                
                // Calculate total balance as sum of deposit and winnings
                val totalBalance = depositAmount + winningAmount
                
                // Update current amounts
                currentWalletAmount = depositAmount
                currentWinningAmount = winningAmount
                
                // Update shared preferences with total balance
                App.app.prefManager.wallect_amt = totalBalance
                
                Log.d("WalletManager", "Wallet updated - Deposit: $depositAmount, Winnings: $winningAmount, Total: $totalBalance")
                Log.d("WalletManager", "Raw data - totalAmount: ${walletData.totalAmount}, winningAmount: ${walletData.winningAmount}, depositAmount: ${walletData.depositAmount}")
                
                // Notify callback on main thread
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    walletUpdateCallback?.invoke()
                }
            } else {
                Log.w("WalletManager", "Wallet data is null")
            }
        } catch (e: Exception) {
            Log.e("WalletManager", "Error updating wallet data: ${e.message}")
        } finally {
            isRefreshing.set(false)
        }
    }
    
    fun isRefreshing(): Boolean = isRefreshing.get()
    
    fun clearCallback() {
        walletUpdateCallback = null
    }
}





























