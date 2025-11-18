package com.dream.dream_ias.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.apiResponse.GetAmountRes
import com.dream.dream_ias.apiResponse.WalletCategoryRes
import com.dream.dream_ias.databinding.WalletItemBinding
import com.dream.dream_ias.util.getCurrentTime
import com.dream.dream_ias.util.showTransactionTime

class WalletAdapter(val con : Context, private val category: String = "all") : BaseAdapter<WalletCategoryRes.TransactionItem >() {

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
                
                // Format amount to 2 decimal places
                val formattedAmount = String.format("%.2f", it.amount)
                
                // Use category to determine display type since backend filters by category
                when (category) {
                    "entryFees" -> {
                        // Entry Fee - Red with minus icon
                        binding.tvAmount.text = "-₹$formattedAmount"
                        binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                        binding.tvTitle.text = "Entry Fee"
                    }
                    "deduction" -> {
                        // Deduction - Red with minus icon (same as Entry Fee)
                        binding.tvAmount.text = "-₹$formattedAmount"
                        binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                        binding.tvTitle.text = "Deduction"
                    }
                    "winning" -> {
                        // Winnings - Green with plus icon
                        binding.tvAmount.text = "+₹$formattedAmount"
                        binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                        binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.text_green)
                        binding.tvTitle.text = "Winning"
                    }
                    "deposit" -> {
                        if (it.type.equals("success")) {
                            // Deposits - Green with plus icon
                            binding.tvAmount.text = "+₹$formattedAmount"
                            binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                            binding.ivIcon.backgroundTintList =
                                ContextCompat.getColorStateList(con, R.color.text_green)
                            binding.tvTitle.text = "Deposit"
                        } else {
                            // Deposits - Red with minus icon
                            binding.tvAmount.text = "-₹$formattedAmount"
                            binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                            binding.ivIcon.backgroundTintList =
                                ContextCompat.getColorStateList(con, R.color.red)
                            binding.tvTitle.text = "Deposit"
                        }
                    }
                    "withdrawal" -> {
                        if (it.type.equals("SUCCESS")) {
                            // Withdrawals - Red with minus icon
                            binding.tvAmount.text = "-₹$formattedAmount"
                            binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                            binding.ivIcon.backgroundTintList =
                                ContextCompat.getColorStateList(con, R.color.text_green)
                            binding.tvTitle.text = "Withdrawal Success"
                        } else if (it.type.equals("PROCESSING") || it.type.equals("PENDING") || it.type.equals("processing")) {
                            // Withdrawals - Red with minus icon
                            binding.tvAmount.text = "-₹$formattedAmount"
                            binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                            binding.ivIcon.backgroundTintList =
                                ContextCompat.getColorStateList(con, R.color.gold)
                            binding.tvTitle.text = "Withdrawal Pending"
                        } else {
                            // Withdrawals - Red with minus icon
                            binding.tvAmount.text = "+₹$formattedAmount"
                            binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                            binding.ivIcon.backgroundTintList =
                                ContextCompat.getColorStateList(con, R.color.red)
                            binding.tvTitle.text = "Withdrawal Failed"
                        }
                    }
                    else -> {
                        // Default case - fallback to transaction type logic
                        when {
                            isDebit -> {
                                // General debit - Red with minus icon
                                binding.tvAmount.text = "-₹$formattedAmount"
                                binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                                binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                                binding.tvTitle.text = it.type?.capitalize() ?: "Debit"
                            }
                            isCredit -> {
                                // General credit - Green with plus icon
                                binding.tvAmount.text = "+₹$formattedAmount"
                                binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                                binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.text_green)
                                binding.tvTitle.text = it.type?.capitalize() ?: "Credit"
                            }
                            else -> {
                                // Default case
                                binding.tvAmount.text = "₹$formattedAmount"
                                binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                                binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.dark_gray)
                                binding.tvTitle.text = it.type?.capitalize() ?: "Transaction"
                            }
                        }
                    }
                }
                
                binding.tvTransaction.text = "${it.type} ${showTransactionTime(it.date)}"
                // Hide transaction ID - not needed
                binding.textView21.visibility = View.GONE
            }
        }
    }

}