package com.dream.dream_ias.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dream.dream_ias.adapter.WalletAdapter
import com.dream.dream_ias.databinding.FragmentWalletTabBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.ToastUtils.showToast
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WalletTabFragment : Fragment() {
    private var _binding: FragmentWalletTabBinding? = null
    private val binding get() = _binding!!
    
    private val adapter: WalletAdapter by lazy {
        WalletAdapter(requireContext())
    }
    
    private val viewModel: AuthViewModel by lazy {
        AuthViewModel()
    }
    
    private var tabType: String = ""
    
    companion object {
        private const val ARG_TAB_TYPE = "tab_type"
        
        fun newInstance(tabType: String): WalletTabFragment {
            return WalletTabFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TAB_TYPE, tabType)
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            tabType = it.getString(ARG_TAB_TYPE, "")
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWalletTabBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObserver()
        loadTransactions()
    }
    
    private fun setupRecyclerView() {
        binding.rvTransactions.layoutManager = LinearLayoutManager(context)
        binding.rvTransactions.adapter = adapter
    }
    
    private fun setupObserver() {
        viewModel._getAmountLiveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> Loaders.show(requireContext())
                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        if (!it.value.data.data.isNullOrEmpty()) {
                            adapter.set(it.value.data.data)
                            binding.rvTransactions.visibility = View.VISIBLE
                            binding.llNoTransactions.visibility = View.GONE
                        } else {
                            binding.rvTransactions.visibility = View.GONE
                            binding.llNoTransactions.visibility = View.VISIBLE
                        }
                    } else {
                        Loaders.hide()
                        requireContext().shortToast(it.value?.message ?: "Something went wrong")
                    }
                }
                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }
                else -> {
                    Loaders.hide()
                    requireContext().shortToast("Something Went Wrong")
                }
            }
        }
    }
    
    private fun loadTransactions() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        // Call different API based on tab type
        when (tabType) {
            "deposits" -> {
                // Call deposits API
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel._getAmount(token) // Deposits API
                }
            }
            "winnings" -> {
                // Call winnings API
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel._getAmount(token) // Winnings API
                }
            }
            "entry_fee" -> {
                // Call entry fee API
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel._getAmount(token) // Entry fee API
                }
            }
            "withdraws" -> {
                // Call withdraws API
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel._getAmount(token) // Withdraws API
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 