package com.dream.dream_ias.activity.wallet

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.Html
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.widget.AppCompatButton
import com.dream.dream_ias.BuildConfig
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.databinding.ActivityTopUpBinding
import com.dream.dream_ias.databinding.DialogEnterMinAmountBinding
import com.dream.dream_ias.databinding.DialogWithdrawPolicyBinding
import com.dream.dream_ias.databinding.DialogWithdrawTermBinding
import com.dream.dream_ias.model.CreateOrderModel
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.viewModel.AuthViewModel
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject


class TopUpActivity : BaseActivity<ActivityTopUpBinding>(), PaymentResultListener {
    private var from: String = ""
    private var wallet_amt: Int = 0
    private val viewModel: AuthViewModel by viewModels()

    override fun getLayout(): ActivityTopUpBinding {
        return ActivityTopUpBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            from = intent.getStringExtra("from") ?: ""
            wallet_amt = intent.getIntExtra("wallet_amt", 0)
            if (from == "withDraw") {
                binding.toolbar.tvTittle.text = "Withdraw"
                binding.btnContinue.text = "Withdraw ₹ 0"
                binding.textView30.text = "Note : You can withdraw only from your winnings balance."
                binding.textView30.visibility = View.VISIBLE
                binding.textView29.text = "₹ $wallet_amt"
                binding.editUPI.visibility = View.GONE
                binding.textView26.text = "₹ 200"
                binding.textView261.text = "₹ 300"
                binding.textView2611.text = "₹ 500"
                binding.textView28.text = "Winnings Balance"
            } else {
                binding.toolbar.tvTittle.text = "Top Up"
                binding.btnContinue.text = "Add ₹ 0"
                binding.textView30.text = "Note : Add minimum Rs. 30 to the wallet"
                binding.textView29.text = "₹ $wallet_amt"
                binding.editUPI.visibility = View.GONE
                binding.textView26.text = "₹ 50"
                binding.textView261.text = "₹ 100"
                binding.textView2611.text = "₹ 200"
                binding.textView28.text = "Current Balance"
            }
            initView()
            listener()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun initView() {
        observer()
    }

    private fun addAmountAPI(transId: String, paymentStatus: String) {
        val amount = binding.editText.text.trim().toString()
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        CoroutineScope(Dispatchers.Main).launch {
            viewModel._addAmount(token, amount.toInt(), transId, paymentStatus)
        }
    }

    private fun withDrowAmountAPI(from: String) {
        val amount = binding.editText.text.trim().toString()
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        val dataMap: HashMap<String, Any> = HashMap()
        dataMap["userId"] = App.app.prefManager.loginData?._id ?: ""
        if (from.equals("policy")) {
            var updatedAmt = amount.toInt() - 100
            dataMap["amountINR"] = updatedAmt
            viewModel.razorpayPayout(token, dataMap)
//            viewModel.withDrowAmount(token, updatedAmt, binding.editUPI.text.trim().toString())
        } else {
            dataMap["amountINR"] = amount.toInt()
            viewModel.razorpayPayout(token, dataMap)
//            viewModel.withDrowAmount(token, amount.toInt(), binding.editUPI.text.trim().toString())
        }
        /*if (amount.toInt() <= wallet_amt - 50) {
            viewModel.withDrowAmount(token, amount.toInt(), binding.editUPI.text.trim().toString())
        } else {
            CommonUtil.showSnackBar(
                this, "minimum ₹ 50 is required in your wallet", R.color.red
            )
        }*/
    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (from == "withDraw") {
                    binding.btnContinue.text = "Withdraw ₹ ${s}"
                } else {
                    binding.btnContinue.text = "Add ₹ ${s}"
                }
            }
        })
        binding.constraintLayout8.setOnClickListener {
            if (from == "withDraw") {
                binding.editText.setText("200")
                binding.btnContinue.text = "Withdraw ₹ ${binding.editText.text}"
            } else {
                binding.editText.setText("50")
                binding.btnContinue.text = "Add ₹ ${binding.editText.text}"
            }

        }
        binding.constraintLayout9.setOnClickListener {

            if (from == "withDraw") {
                binding.editText.setText("300")
                binding.btnContinue.text = "Withdraw ₹ ${binding.editText.text}"
            } else {
                binding.editText.setText("100")
                binding.btnContinue.text = "Add ₹ ${binding.editText.text}"
            }
        }
        binding.constraintLayout10.setOnClickListener {
            if (from == "withDraw") {
                binding.editText.setText("500")
                // CommonUtil.showSnackBar(this, "You can withdrawal maximum 100", R.color.red)
                binding.btnContinue.text = "Withdraw ₹ ${binding.editText.text}"
            } else {
                binding.editText.setText("200")
                binding.btnContinue.text = "Add ₹ ${binding.editText.text}"
            }

        }
        binding.btnContinue.setOnClickListener {
            if (TextUtils.isEmpty(binding.editText.text?.trim().toString())) {
                CommonUtil.showSnackBar(this, "Please Enter Amount!!", R.color.red)
            } else {
                if (from.equals("withDraw")) {
                    if (/*binding.editText.text.trim().toString()*/
                        wallet_amt.toInt() >= 200 && binding.editText.text.trim().isNotEmpty()
                    ) {
                        if (from == "withDraw") {
                            if (binding.editText.text.trim().toString()
                                    .toInt() < 200 && binding.editText.text.trim().isNotEmpty()
                            ) {
                                /*CommonUtil.showSnackBar(
                                    this, "Please Enter minimum 100 Rs or Above!!", R.color.red
                                )*/
                                termAndConditionDialog()
                            } else if (wallet_amt <= 0) {
                                CommonUtil.showSnackBar(
                                    this, "Not Sufficient balance in Wallet", R.color.red
                                )
                            } else if (wallet_amt < binding.editText.text.trim().toString()
                                    .toInt()
                            ) {
                                CommonUtil.showSnackBar(
                                    this, "Please Add balance in Wallet", R.color.red
                                )
//                            } else if (TextUtils.isEmpty(
//                                    binding.editUPI.text?.trim().toString()
//                                )
//                            ) {
//                                CommonUtil.showSnackBar(this, "Please Enter UPI!!", R.color.red)
                            } else {
                                withDrowAmountAPI("")
                                /*if ((wallet_amt - binding.editText.text.trim().toString()
                                        .toInt()) >= 100
                                ) {
                                    withDrowAmountAPI("")
                                } else {
                                    *//*withdrawPolicyDialog()*//*
                                    termAndConditionDialog()
                                }*/
                            }
                        }

                    } else {
                        /*enterMinAmount(200)*/
                        termAndConditionDialog()
                    }
                } else {
                    if (binding.editText.text.trim().toString()
                            .toInt() >= 30 && binding.editText.text.trim().isNotEmpty()
                    ) {
                        createOrder()
                        /*initiateRazorpayPayment()*/
                    } else {
                        enterMinAmount(30)
                    }
                }
                /* if (binding.editText.text.trim().toString()
                         .toInt() >= 30 && binding.editText.text.trim().isNotEmpty()
                 ) {
                     if (from != "withDraw") {
                         initiateRazorpayPayment()
                     } else {
                         if (from == "withDraw") {
                             if (binding.editText.text.trim().toString()
                                     .toInt() < 100 && binding.editText.text.trim().isNotEmpty()
                             ) {
                                 CommonUtil.showSnackBar(
                                     this, "Please Enter minimum 100 Rs or Above!!", R.color.red
                                 )
                             } else if (wallet_amt <= 0) {
                                 CommonUtil.showSnackBar(
                                     this, "Not Sufficient balance in Wallet", R.color.red
                                 )
                             } else if (wallet_amt <= binding.editText.text.trim().toString()
                                     .toInt()
                             ) {
                                 CommonUtil.showSnackBar(
                                     this, "Please Add balance in Wallet", R.color.red
                                 )
                             } else if (TextUtils.isEmpty(binding.editUPI.text?.trim().toString())) {
                                 CommonUtil.showSnackBar(this, "Please Enter UPI!!", R.color.red)
                             } else {
                                 withDrowAmountAPI()
                             }
                         }

                     }
                 } else {

                     enterMinAmount()


                 }*/

            }

        }
    }

    private fun createOrder() {
        val amount = binding.editText.text.trim().toString()
        val authorization = App.app.prefManager.loginData?.jwtToken ?: ""
        viewModel.createOrder(authorization, amount.toInt())
    }

    private fun observer() {
        viewModel._addAmountLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        addPaymentPopup()
                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            binding.root.context, it.value?.message, android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    shortToast("Something Went Wrong")
                }
            }
        }
        viewModel._withDrowAmountLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        addPaymentPopup()
                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            binding.root.context, it.value?.message, android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    shortToast("Something Went Wrong")
                }
            }
        }

        viewModel.razorpayPayout.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.code == Constants.SUCCESS) {
                        if (it.value.message.equals("Payout Success")) {
                            addPaymentPopup()
                        }
                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            binding.root.context, it.value?.message, android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    shortToast("Something Went Wrong")
                }
            }
        }

        viewModel.createOrder.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(this)
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    it.value?.let {
                        initiateRazorpayPayment(it)
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        binding.root.context,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    shortToast("Something Went Wrong")
                }
            }
        }

    }

    private fun enterMinAmount(minPrice: Int) {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val binding: DialogEnterMinAmountBinding =
            DialogEnterMinAmountBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window!!.setLayout(
            CommonUtil.getWidth(this) / 100 * 90, LinearLayout.LayoutParams.WRAP_CONTENT
        )
//        binding.tvMinAmtDesc.text = "You have to add  minimum  ₹ $minPrice  to your wallet"
        if (from != "withDraw") {
            binding.condition.text = "Minimum deposit amount"
        }
        binding.tvMinAmtDesc.text =
            "The minimum deposit amount is ₹ $minPrice. Please enter an amount greater than or equal to $minPrice to proceed."

        dialog.show()
    }


    private fun withdrawPolicyDialog() {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val binding: DialogWithdrawPolicyBinding =
            DialogWithdrawPolicyBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window!!.setLayout(
            CommonUtil.getWidth(this) / 100 * 90, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        binding.tvMinAmtDesc.text =
            "You must maintain a minimum balance of ₹ 100 rupees in your wallet, and any surplus amount is available for withdrawal."

        binding.btnContinue.setOnClickListener {
            withDrowAmountAPI("policy")
            dialog?.dismiss()
        }

        dialog.show()
    }

    private fun termAndConditionDialog() {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val binding: DialogWithdrawTermBinding =
            DialogWithdrawTermBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window!!.setLayout(
            CommonUtil.getWidth(this) / 100 * 90, LinearLayout.LayoutParams.WRAP_CONTENT
        )

        val htmlContent = """<ul>
  <li> You can only withdraw if amount is 200 or more in your winnings of your wallet. </li>
  <li>Processing Time: Withdrawals are usually credited within 24 hours, but sometimes, it may take 2 to 3 working days.</li>
</ul>
"""

        var htmlSpanned = Html.fromHtml(htmlContent)
        binding.htmlText.text = htmlSpanned

        dialog.show()
    }

    private fun addPaymentPopup() {
        val dialog = this.let { Dialog(this) }
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.money_add_popup)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)
        val yes = dialog.findViewById<AppCompatButton>(R.id.btnContinue)
        val text = dialog.findViewById<TextView>(R.id.textView49)
        val text1 = dialog.findViewById<TextView>(R.id.textView48)
        if (from != "withDraw") {
            text1.text = "Added successful!"
            text.text = "₹ ${binding.editText.text} added to your wallet successfully"
        } else {
            text1.text = "Withdrawn successfully!"
            text.text = "₹ ${binding.editText.text} Amount withdrawn from wallet successfully"

        }

        Handler(Looper.getMainLooper()).postDelayed({
            dialog.dismiss()
            finish()
        }, 2000)
        yes.setOnClickListener {
            dialog.dismiss()
        }
        val window = dialog.window
        if (window != null) {
            window.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
        dialog.show()
    }

    private fun initiateRazorpayPayment(data: CreateOrderModel) {
        val amount = binding.editText.text.trim().toString()
        val checkout = Checkout()
        checkout.setKeyID(BuildConfig.RZP_LIVE)
        try {
            Log.e("razorpaydata", "Amount: ${data.amount} RazorpayId: ${data.razorpayOrderId}")
            val options = JSONObject()
            options.put("name", "Dream Aspirant")
            options.put("description", "Pacyment for service")
            options.put("currency", "INR")
            options.put("amount", "${data.amount}")
            options.put("order_id", "${data.razorpayOrderId}")

            /* val paymentObject = JSONObject()
             paymentObject.put("order_id", "YOUR_ORDER_ID")
             options.put("order_id", paymentObject)*/

            checkout.open(this, options)
        } catch (e: Exception) {
            e.printStackTrace()
            println("===============${e.printStackTrace()}")
        }

    }

    override fun onPaymentSuccess(p0: String?) {
        Log.d("RAZORPAY_ID", "onPaymentSuccess: $p0")
//        addAmountAPI(p0 ?: "", "SUCCESS")
        /*CoroutineScope(Dispatchers.Main).launch {
            viewModel._getAmount(App.app.prefManager.loginData?.jwtToken ?: "")
        }*/
        finish()
        binding.editText.text.clear()
    }

    override fun onPaymentError(p0: Int, p1: String?) {
        Log.d("RAZORPAY_ID", "onPaymentError: $p0 , $p1")
    }
}