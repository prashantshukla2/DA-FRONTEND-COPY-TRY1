package com.dream.dream_ias.adapter.viewAnalysis

import android.content.ContentValues.TAG
import android.content.Context
import android.graphics.Color
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.apiResponse.NewContestResults
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes
import com.dream.dream_ias.databinding.ViewAnalysisItemBinding

class ViewAnalysisAdapter(
    val con: Context,
    val list: ArrayList<NewContestResults.ContestResult.Answer>,
    val from: String,
    val list1: ArrayList<ResultsPracticeRes.Data.Result.Answer>
) :
    RecyclerView.Adapter<ViewAnalysisAdapter.MyViewHolder>() {
    class MyViewHolder(val mView: ViewAnalysisItemBinding) : RecyclerView.ViewHolder(mView.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            ViewAnalysisItemBinding.inflate(
                LayoutInflater.from(con),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        /*when (position) {
            0 -> {
                holder.mView.ivCorrect.visibility = View.VISIBLE
                holder.mView.ivWrong.visibility = View.INVISIBLE
            }
            1 -> {
                holder.mView.ivCorrect.visibility = View.INVISIBLE
                holder.mView.ivWrong.visibility = View.VISIBLE
            }

        }*/

        Log.e(TAG, "onBindViewHolder: " + from)

        try {
            if (from == "tests") {
                if (list[position].isCorrect == "true") {
                    holder.mView.ivCorrect.visibility = View.VISIBLE
                    holder.mView.ivWrong.visibility = View.INVISIBLE
                    holder.mView.unattempted.visibility = View.GONE
                } else {
                    if (list[position].ans=="not answered"){
                        holder.mView.ivCorrect.visibility = View.INVISIBLE
                        holder.mView.ivWrong.visibility = View.INVISIBLE
                        holder.mView.unattempted.visibility = View.VISIBLE
                    }else{
                        holder.mView.ivCorrect.visibility = View.INVISIBLE
                        holder.mView.ivWrong.visibility = View.VISIBLE
                        holder.mView.unattempted.visibility = View.GONE

                    }

                }
                val htmlAsString =
                    list[position].question ?: ""
                val htmlAsSpanned = Html.fromHtml(htmlAsString)
                holder.mView.textView57.text =htmlAsSpanned
                val answer = list[position]



                val userAnswer = answer.ans // e.g., "d" or "not answered"
                val correctOptionKey = answer.queAns // e.g., "option2"

// Reset all option colors to default
                val defaultColor = ContextCompat.getColor(con, android.R.color.black)
                holder.mView.optionA.setTextColor(defaultColor)
                holder.mView.optionB.setTextColor(defaultColor)
                holder.mView.optionC.setTextColor(defaultColor)
                holder.mView.optionD.setTextColor(defaultColor)

// Set text
                holder.mView.optionA.text = answer.optionsEng.a
                holder.mView.optionB.text = answer.optionsEng.b
                holder.mView.optionC.text = answer.optionsEng.c
                holder.mView.optionD.text = answer.optionsEng.d

                if (userAnswer == "not answered") {
                    // ✅ Unattempted — show only correct in green
                    when (correctOptionKey) {
                        "option1" -> holder.mView.optionA.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                        "option2" -> holder.mView.optionB.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                        "option3" -> holder.mView.optionC.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                        "option4" -> holder.mView.optionD.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                    }
                } else {
                    // ✅ Attempted — convert user's "a"/"b"/"c"/"d" to option key
                    val selectedOptionKey = when (userAnswer?.lowercase()) {
                        "a" -> "option1"
                        "b" -> "option2"
                        "c" -> "option3"
                        "d" -> "option4"
                        else -> ""
                    }

                    // Highlight correct in green
                    when (correctOptionKey) {
                        "option1" -> holder.mView.optionA.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                        "option2" -> holder.mView.optionB.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                        "option3" -> holder.mView.optionC.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                        "option4" -> holder.mView.optionD.setTextColor(ContextCompat.getColor(con, R.color.text_green))
                    }

                    // If selected is wrong, highlight in red
                    if (selectedOptionKey != correctOptionKey) {
                        when (selectedOptionKey) {
                            "option1" -> holder.mView.optionA.setTextColor(ContextCompat.getColor(con, R.color.red))
                            "option2" -> holder.mView.optionB.setTextColor(ContextCompat.getColor(con, R.color.red))
                            "option3" -> holder.mView.optionC.setTextColor(ContextCompat.getColor(con, R.color.red))
                            "option4" -> holder.mView.optionD.setTextColor(ContextCompat.getColor(con, R.color.red))
                        }
                    }
                }

// Show user's selected text or "Not Answered"
                val selectedText = if (userAnswer == "not answered") {
                    "Not Answered"
                } else {
                    when (userAnswer?.lowercase()) {
                        "a" -> answer.optionsEng.a
                        "b" -> answer.optionsEng.b
                        "c" -> answer.optionsEng.c
                        "d" -> answer.optionsEng.d
                        else -> "Invalid Answer"
                    }
                }
                holder.mView.textView58.text = selectedText




            } else {
                if (list1[position].iscorrect == "true") {
                    holder.mView.ivCorrect.visibility = View.VISIBLE
                    holder.mView.ivWrong.visibility = View.INVISIBLE
                } else {
                    holder.mView.ivCorrect.visibility = View.INVISIBLE
                    holder.mView.ivWrong.visibility = View.VISIBLE
                }
                val htmlAsString =
                    list1[position].question ?: ""
                val htmlAsSpanned = Html.fromHtml(htmlAsString)
                holder.mView.textView57.text = htmlAsSpanned
                holder.mView.textView58.text = list1[position].queAns ?: ""
            }
        } catch (e: Exception) {
            Log.e(TAG, "onBindViewHolder: " + e.message)
        }


    }

    override fun getItemCount(): Int {
        return if (from == "tests") list.size else list1.size
    }

}