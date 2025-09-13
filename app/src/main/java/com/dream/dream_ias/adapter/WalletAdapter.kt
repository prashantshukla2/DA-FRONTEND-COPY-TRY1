package com.dream.dream_ias.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.apiResponse.GetAmountRes
import com.dream.dream_ias.databinding.WalletItemBinding
import com.dream.dream_ias.util.getCurrentTime
import com.dream.dream_ias.util.showTransactionTime

class WalletAdapter(val con : Context) : BaseAdapter<GetAmountRes.DataX >() {

    class MyViewHolder(val binding: WalletItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            WalletItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        get(position).let {
            (holder as MyViewHolder).apply {
                // Determine transaction type and set appropriate icon and color
                val transactionType = it.type?.lowercase() ?: ""
                val isCredit = it.type == "credit" || it.status == "credit"
                val isDebit = it.type == "debit" || it.status == "debit"
                
                when {
                    transactionType.contains("deposit") || (isCredit && !transactionType.contains("winning")) -> {
                        // Deposits - Green with plus icon
                        binding.tvAmount.text = "+₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.text_green)
                        binding.tvTitle.text = "Deposit"
                    }
                    transactionType.contains("winning") || transactionType.contains("win") -> {
                        // Winnings - Gold with trophy icon
                        binding.tvAmount.text = "+₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.throfy_icon)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.gold)
                        binding.tvTitle.text = "Winning"
                    }
                    transactionType.contains("entry") || transactionType.contains("fee") -> {
                        // Entry Fee - Orange with minus icon
                        binding.tvAmount.text = "-₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.orange)
                        binding.tvTitle.text = "Entry Fee"
                    }
                    transactionType.contains("withdraw") -> {
                        // Withdrawals - Red with minus icon
                        binding.tvAmount.text = "-₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                        binding.tvTitle.text = "Withdrawal"
                    }
                    isDebit -> {
                        // General debit - Red with minus icon
                        binding.tvAmount.text = "-₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                        binding.tvTitle.text = it.type?.capitalize() ?: "Debit"
                    }
                    isCredit -> {
                        // General credit - Green with plus icon
                        binding.tvAmount.text = "+₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.text_green)
                        binding.tvTitle.text = it.type?.capitalize() ?: "Credit"
                    }
                    else -> {
                        // Default case
                        binding.tvAmount.text = "₹${it.amount}"
                        binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.dark_gray)
                        binding.tvTitle.text = it.type?.capitalize() ?: "Transaction"
                    }
                }
                
                binding.tvTransaction.text = "${it.upiId ?: ""} ${showTransactionTime(it.createdAt)}"
                binding.textView21.text = it.transactionId ?: ""
            }
        }
    }

}