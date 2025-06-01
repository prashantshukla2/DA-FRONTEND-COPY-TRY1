package com.dream.dream_ias.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.viewpager.widget.ViewPager
import com.dream.dream_ias.MainActivity
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.login.LoginActivity
import com.dream.dream_ias.adapter.TourAdapter
import com.dream.dream_ias.databinding.ActivityTourBinding
import com.dream.dream_ias.model.TourModel
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil

class TourActivity : BaseActivity<ActivityTourBinding>(), ViewPager.OnPageChangeListener {
    private val walkthroughmodel: ArrayList<TourModel> = ArrayList()
    override fun getLayout(): ActivityTourBinding {
        return ActivityTourBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            initView()
            listener()
        }catch (e:Exception){
            Log.e("CatchException", "${this::class.java.simpleName} "+e.message)
        }
    }

    private fun initView() {
        walkthroughmodel.add(TourModel(R.drawable.tour_1))
        walkthroughmodel.add(TourModel(R.drawable.tour_2))
        walkthroughmodel.add(TourModel(R.drawable.tour_3))
        binding.commonBtn.tv.text = "Continue"
        binding.viewPager.adapter = TourAdapter(this, walkthroughmodel)
    }

    private fun listener() {
        binding.commonBtn.tv.setOnClickListener {
            if (binding.viewPager.currentItem != 2) {
                binding.viewPager.currentItem = binding.viewPager.currentItem + 1
            } else {
                App.app.prefManager.isTutorial = true
                startActivity(Intent(this, RegistrationActivity::class.java))
                finish()
            }

        }
        binding.tvSkip.setOnClickListener {
            App.app.prefManager.isTutorial = true
            startActivity(Intent(this, RegistrationActivity::class.java))
            finish()
        }
        binding.viewPager.addOnPageChangeListener(this)
        changeIndicators(0)
    }

    override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

    }

    private fun changeIndicators(position: Int) {
        for (childIndex in 0 until binding.tabLayout.childCount)
            binding.tabLayout.getChildAt(childIndex).isSelected = childIndex <= position
    }

    override fun onPageSelected(position: Int) {
        changeIndicators(position)
        binding.tvSkip.visibility = if (position == 2) View.GONE else View.VISIBLE
        when (position) {
            0 -> {
                binding.textView5.text =
                    "Participate in MCQ-based tests to prepare for your exam."
                binding.textView6.text =
                    "Weprovide daily multiple-choice questions (MCQs) for various competitive exams. Additionally," +
                            " we offer explanatory PDFs and videos to aid your preparation."
            }

            1 -> {
                binding.textView5.text = "Daily Practice makes you skilled and ensure Success"
                binding.textView6.text =
                    " Improve your speed, giving you extra time in the exam hall. This also helps enhance your" +
                            " accuracy, leading to better marks."
            }

            else -> {
                binding.textView5.text = "Earn through Knowledge"
                binding.textView6.text =
                    "Join our contests with a nominal entry fee and gain the opportunity to earn rewards through your" +
                            " knowledge."
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (App.app.prefManager.isTutorial && App.app.prefManager.isloggedIn) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }

    override fun onPageScrollStateChanged(state: Int) {

    }

}