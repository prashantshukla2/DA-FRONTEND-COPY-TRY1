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
                if (it.type=="debit") {
                    binding.tvAmount.text = "₹${it.amount}"
                    binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                    binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                } else if(it.type=="credit") {
                    binding.tvAmount.text = "₹${it.amount}"
                    binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                    binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.text_green)
                }else if(it.status=="credit"){
                    binding.tvAmount.text = "₹${it.amount}"
                    binding.ivIcon.setImageResource(R.drawable.baseline_add_24)
                    binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.text_green)
                }else if(it.status=="debit"){
                    binding.tvAmount.text = "₹${it.amount}"
                    binding.ivIcon.setImageResource(R.drawable.baseline_horizontal_rule_24)
                    binding.ivIcon.backgroundTintList = ContextCompat.getColorStateList(con, R.color.red)
                }
                binding.tvTitle.text = it.type?.capitalize() ?: ""
                binding.tvTransaction.text =
                    "${it.upiId ?: ""} ${showTransactionTime(it.createdAt)}"
                binding.textView21.text = ""
            }
        }
    }

}