package com.dream.dream_ias.fragments.wallet

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.dream.dream_ias.adapter.WalletAdapter
import com.dream.dream_ias.apiResponse.GetAmountRes
import com.dream.dream_ias.apiResponse.WalletCategoryRes
import com.dream.dream_ias.databinding.FragmentWalletTransactionsBinding
import com.dream.dream_ias.fragments.BaseFragment
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel

class WalletTransactionsFragment : BaseFragment<FragmentWalletTransactionsBinding>() {
    
    private lateinit var adapter: WalletAdapter
    private var transactionType: String = "all"
    private var allTransactions: List<WalletCategoryRes.TransactionItem> = emptyList()
    private val viewModel: AuthViewModel by viewModels()
    
    override fun getLayout(): FragmentWalletTransactionsBinding {
        return FragmentWalletTransactionsBinding.inflate(layoutInflater)
    }
    
    companion object {
        private const val ARG_TRANSACTION_TYPE = "transaction_type"
        
        fun newInstance(transactionType: String): WalletTransactionsFragment {
            val fragment = WalletTransactionsFragment()
            val args = Bundle()
            args.putString(ARG_TRANSACTION_TYPE, transactionType)
            fragment.arguments = args
            return fragment
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            transactionType = it.getString(ARG_TRANSACTION_TYPE) ?: "all"
        }
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            initView()
            setupObserver()
            loadTransactions()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }
    
    private fun initView() {
        binding.rcy.layoutManager = LinearLayoutManager(requireContext())
        adapter = WalletAdapter(requireContext(), transactionType)
        binding.rcy.adapter = adapter
        
        // Hide RecyclerView initially
        binding.rcy.visibility = View.GONE
    }
    
    private fun setupObserver() {
        viewModel._getWalletByCategoryLiveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("WalletTransactions", "Loading transactions for $transactionType")
                    // Show loading state
                    binding.rcy.visibility = View.GONE
                    showLoadingState()
                }
                is Resource.Success -> {
                    Log.d("WalletTransactions", "API Success for $transactionType: ${it.value?.success}")
                    hideLoadingState()
                    if (it.value?.success == true) {
                        allTransactions = it.value.data.transactions ?: emptyList()
                        Log.d("WalletTransactions", "Received ${allTransactions.size} transactions for $transactionType")
                        updateTransactions()
                    } else {
                        Log.d("WalletTransactions", "API returned success=false: ${it.value?.message}")
                        showEmptyState("No transactions found")
                    }
                }
                is Resource.Failure -> {
                    Log.e("WalletTransactions", "API Failure for $transactionType: ${it.throwable?.message}")
                    hideLoadingState()
                    showErrorState("Failed to load transactions")
                }
                else -> {
                    Log.d("WalletTransactions", "Unknown state for $transactionType")
                    hideLoadingState()
                    showEmptyState("No data available")
                }
            }
        }
    }
    
    private fun loadTransactions() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        Log.d("WalletTransactions", "Loading transactions for category: $transactionType")
        viewModel._getWalletByCategory(token, transactionType)
    }
    
    private fun updateTransactions() {
        Log.d("WalletTransactions", "Updating transactions for $transactionType: ${allTransactions.size} items")
        if (allTransactions.isNotEmpty()) {
            adapter.set(allTransactions)
            binding.rcy.visibility = View.VISIBLE
            Log.d("WalletTransactions", "Showing ${allTransactions.size} transactions")
        } else {
            // Just hide RecyclerView if no transactions
            binding.rcy.visibility = View.GONE
            showEmptyState("No transactions found")
            Log.d("WalletTransactions", "No transactions for $transactionType")
        }
    }
    
    private fun showLoadingState() {
        // You can add a progress bar or loading indicator here
        // For now, we'll just log it
        Log.d("WalletTransactions", "Showing loading state for $transactionType")
    }
    
    private fun hideLoadingState() {
        // Hide loading indicator
        Log.d("WalletTransactions", "Hiding loading state for $transactionType")
    }
    
    private fun showEmptyState(message: String) {
        // You can add an empty state view here
        Log.d("WalletTransactions", "Showing empty state: $message for $transactionType")
    }
    
    private fun showErrorState(message: String) {
        // You can add an error state view here
        Log.d("WalletTransactions", "Showing error state: $message for $transactionType")
    }
    
    // Legacy method - no longer needed as API filters by category
    fun updateTransactions(transactions: List<WalletCategoryRes.TransactionItem>) {
        allTransactions = transactions
        updateTransactions()
    }
}
