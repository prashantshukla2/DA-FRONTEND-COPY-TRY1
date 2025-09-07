package com.dream.dream_ias.adapter.leaderBoard

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dream.dream_ias.R
import com.dream.dream_ias.apiResponse.leaderBoard.ContestMainLeaderBoardRes
import com.dream.dream_ias.apiResponse.leaderBoard.Leaderboard
import com.dream.dream_ias.databinding.LeaderBoardItemBinding

class LeaderBoardAdapter(
    val con: Context,
    val list: ArrayList<Leaderboard>,
    var isAbsentee: Boolean
) :
    RecyclerView.Adapter<LeaderBoardAdapter.MyViewHolder>() {

    fun updateList(newList: List<Leaderboard>, isAbsentee: Boolean) {
        list.clear()
        list.addAll(newList)
        this.isAbsentee = isAbsentee
        notifyDataSetChanged()
    }

    class MyViewHolder(val mView: LeaderBoardItemBinding) : RecyclerView.ViewHolder(mView.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(LeaderBoardItemBinding.inflate(LayoutInflater.from(con), parent, false))
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        if (position == 0) {
            holder.mView.main.background =
                ContextCompat.getDrawable(con, R.drawable.dark_orange_stroke_light_yellow_bg)
        }

        Glide.with(con).load(list[position].userData?.firstOrNull()?.image ?: "")
            .into(holder.mView.imageView31)
        holder.mView.textView68.text = list[position].userData?.firstOrNull()?.fullName ?: ""
//        holder.mView.textView69.text = "${list[position].totalScore ?: 0} Score"
        if (!isAbsentee) {
            holder.mView.pointsCv.visibility = View.VISIBLE
            holder.mView.cardView2.visibility = View.VISIBLE
            holder.mView.wonAmountTv.visibility = View.VISIBLE
            holder.mView.textView70.text = "${list[position].ranking ?: 0}"
            holder.mView.pointsTv.text = list[position].totalScore?.toString() ?: ""
            holder.mView.wonAmountTv.text = ("Won ₹ " + list[position].prize ?: 0) as CharSequence?

            // Show app logo for dream aspirant winners
            if (list[position].isPrizeWinning == true) {
                holder.mView.dreamAspirantLogo.visibility = android.view.View.VISIBLE
            } else {
                holder.mView.dreamAspirantLogo.visibility = android.view.View.GONE
            }
        } else {
            holder.mView.pointsCv.visibility = View.GONE
            holder.mView.cardView2.visibility = View.GONE
            holder.mView.wonAmountTv.visibility = View.GONE

        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}