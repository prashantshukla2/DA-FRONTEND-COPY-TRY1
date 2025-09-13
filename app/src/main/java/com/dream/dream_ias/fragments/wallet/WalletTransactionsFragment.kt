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
    private var allTransactions: List<GetAmountRes.DataX> = emptyList()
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
        adapter = WalletAdapter(requireContext())
        binding.rcy.adapter = adapter
        
        // Hide RecyclerView initially
        binding.rcy.visibility = View.GONE
    }
    
    private fun setupObserver() {
        viewModel._getWalletByCategoryLiveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    // Hide RecyclerView while loading
                    binding.rcy.visibility = View.GONE
                }
                is Resource.Success -> {
                    if (it.value?.status == Constants.SUCCESS) {
                        allTransactions = it.value.data.data ?: emptyList()
                        updateTransactions()
                    }
                    // No else case - just don't show anything if API fails
                }
                is Resource.Failure -> {
                    // API call failed - just hide RecyclerView
                    binding.rcy.visibility = View.GONE
                }
                else -> {
                    // Unknown state - just hide RecyclerView
                    binding.rcy.visibility = View.GONE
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
            Log.d("WalletTransactions", "No transactions for $transactionType")
        }
    }
    
    // Legacy method - no longer needed as API filters by category
    fun updateTransactions(transactions: List<GetAmountRes.DataX>) {
        allTransactions = transactions
        updateTransactions()
    }
}
