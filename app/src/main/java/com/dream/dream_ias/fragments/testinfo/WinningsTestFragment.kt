package com.dream.dream_ias.fragments.testinfo

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat.getColor
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.TestContestListRes
import com.dream.dream_ias.databinding.FragmentTestWinningsBinding
import com.dream.dream_ias.databinding.ItemWinningListBinding
import com.dream.dream_ias.fragments.BaseFragment

class WinningsTestFragment : BaseFragment<FragmentTestWinningsBinding>() {
    private lateinit var adapter: WinningsAdapter
    private var list: TestContestListRes.Data.Result? = null
    override fun getLayout(): FragmentTestWinningsBinding {
        return FragmentTestWinningsBinding.inflate(layoutInflater)
    }

    private var winningAmtList: ArrayList<String> = ArrayList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            list = arguments?.getSerializable("list_winning") as TestContestListRes.Data.Result?
            println("----------list$list")
            
            // Debug logging for winnings fragment
            Log.d("WinningsFragmentDebug", "=== WINNINGS FRAGMENT RECEIVED DATA ===")
            Log.d("WinningsFragmentDebug", "Contest: ${list?.testTitle}")
            Log.d("WinningsFragmentDebug", "Prize Type: ${list?.prizeType}")
            Log.d("WinningsFragmentDebug", "Prize Ranges Size: ${list?.prizeRanges?.size ?: 0}")
            Log.d("WinningsFragmentDebug", "Prize Ranges: ${list?.prizeRanges}")
            Log.d("WinningsFragmentDebug", "Range Amount Size: ${list?.rangeAmount?.size ?: 0}")
            Log.d("WinningsFragmentDebug", "Range Amount: ${list?.rangeAmount}")
            Log.d("WinningsFragmentDebug", "=== END WINNINGS FRAGMENT DATA ===")

            adapter = WinningsAdapter()
            binding.rvWinnings.adapter = adapter
            //adapter.add((0..6).toList())
            if (list?.prizeType?.equals("crosscutOff") == true) {
                binding.tvcuttoff.visibility = View.VISIBLE
                list!!.cutoffMarks?.let { cutoffs ->
                    val lastIndex = cutoffs.size - 1
                    val lastItem = cutoffs[lastIndex]

                    binding.tvcuttoff.text =
                        "Whoever crosses the ${lastItem.CutoffMarks} cut-off will receive a reward of ₹${lastItem.prizeAmount} amount!"
                }
                if (list?.dreamCandidatePrizeAmount?.toInt() == 0) {
                    winningAmtList.add("₹${list?.prizeAmount.toString()}")
                } else {
                    winningAmtList.add(
                        "₹${list?.dreamCandidatePrizeAmount}"
                    )
                }
            } else if (list?.prizeType?.equals("dreamcandidate") == true) {
                binding.tvcuttoff.visibility = View.GONE
                // For dream contests, don't add any items to winningAmtList
                // We'll only show the dream aspirant prize at the top
            } else {
                binding.tvcuttoff.visibility = View.GONE

                list?.prizeRanges?.let { rangeList ->
                    getFlattenedAmounts(rangeList).forEach { amount ->
                        winningAmtList.add("₹${amount}")
                    }
                }

            }
            adapter.set(winningAmtList)
            
            // Show Dream Aspirant Prize at the top if it exists
            // Only show Dream Aspirant Prize for actual Dream Aspirant contests
            Log.d("DreamAspirantDebug", "=== WINNINGS FRAGMENT DEBUG ===")
            Log.d("DreamAspirantDebug", "Contest: ${list?.testTitle}")
            Log.d("DreamAspirantDebug", "Prize Type: ${list?.prizeType}")
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount: ${list?.dreamCandidatePrizeAmount}")
            Log.d("DreamAspirantDebug", "Regular Prize Amount: ${list?.prizeAmount}")
            
            val shouldShowDreamPrize = list?.prizeType?.equals("dreamcandidate") == true
            Log.d("DreamAspirantDebug", "Should show dream prize in winnings: $shouldShowDreamPrize")
            
            if (shouldShowDreamPrize) {
                binding.tvDreamAspirantPrize.visibility = View.VISIBLE
                // Use the same logic as TestInfoActivity for consistency
                // For unjoined dream contests: use prizeAmount (same as prize above progress bar)
                val dreamPrizeAmount = list?.prizeAmount?.toIntOrNull() ?: 0
                binding.tvDreamAspirantPrize.text = "🏆 Dream Aspirant Prize: ₹$dreamPrizeAmount"
                // Hide rank/prize headers and RecyclerView for dream contests
                binding.tvRank.visibility = View.GONE
                binding.tvWinnings.visibility = View.GONE
                binding.rvWinnings.visibility = View.GONE
                Log.d("DreamAspirantDebug", "✅ SHOWING Dream Aspirant Prize in winnings: ₹$dreamPrizeAmount (prizeAmount: ${list?.prizeAmount}) - SAME AS PRIZE ABOVE PROGRESS BAR")
            } else {
                binding.tvDreamAspirantPrize.visibility = View.GONE
                // Show rank/prize headers and RecyclerView for non-dream contests
                binding.tvRank.visibility = View.VISIBLE
                binding.tvWinnings.visibility = View.VISIBLE
                binding.rvWinnings.visibility = View.VISIBLE
                Log.d("DreamAspirantDebug", "❌ HIDING Dream Aspirant Prize in winnings")
            }
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }


    fun getFlattenedAmounts(rangeList: List<TestContestListRes.Data.Result.PrizeRange>): List<Int?> {
        return rangeList.flatMap { range ->
            val lower = range.lowerRange ?: return@flatMap emptyList()
            val higher = range.higherRange ?: return@flatMap emptyList()
            val amount = range.prizeAmount

            // Create a list of the amount for each ID in the range
            List(higher - lower + 1) { amount }
        }
    }


    class WinningsAdapter : BaseAdapter<String>() {


        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return WinningsViewHolder(
                ItemWinningListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as WinningsViewHolder).apply {
                if (position > 2) {
                    binding.viewStart.visibility = View.GONE
                    binding.ivPrize.visibility = View.GONE
                } else {
                    when (position) {
                        0 ->
                            binding.viewStart.setBackgroundColor(
                                getColor(
                                    binding.root.context,
                                    R.color.blue_100
                                )
                            )


                        1 ->
                            binding.viewStart.setBackgroundColor(
                                getColor(
                                    binding.root.context,
                                    R.color.blue_80
                                )
                            )


                        2 ->
                            binding.viewStart.setBackgroundColor(
                                getColor(
                                    binding.root.context,
                                    R.color.blue_60
                                )
                            )

                    }
                    /*val newColor = ColorUtils.setAlphaComponent(
                        getColor(binding.root.context, R.color.blue),
                        1 - (position / 2)
                    )*/
                    binding.viewStart.visibility = View.VISIBLE
                    binding.ivPrize.visibility = View.VISIBLE
                    //chnages

                }
                binding.tvRank.text = "${position + 1}"
                binding.tvPriceValue.text = "${get(absoluteAdapterPosition) ?: 0}"
            }
        }

        inner class WinningsViewHolder(val binding: ItemWinningListBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {

            }
        }
    }
}