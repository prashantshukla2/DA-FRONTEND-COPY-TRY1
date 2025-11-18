package com.dream.dream_ias.util

object Constants {

    //    const val BASE_URL = "http://65.0.2.208:3400/api/"

    //Zoom.One base Url for kyc documents Check
    const val ZOOM_ONE_BASE_URL = "https://live.zoop.one/api/v1/"
    const val ZOOM_ONE_PAN_VERIFY = "in/identity/pan/lite"
    const val ZOOM_ONE_BANK_ACCOUNT_VERIFY = "in/financial/bav/advance"

    //  const val BASE_URL = "https://dreamaspirantbackend.onrender.com/api/"
    const val RAZOR_BASE_URL = "https://api.razorpay.com/v1/"
    const val PREF_NAME = "app_data"
    const val LOGIN = "user/login"
    const val SIGNUP = "user/signup"
    const val DELETE = "user/delete"
    const val LIST = "user/list"
    const val LOGOUT = "user/logout"
    const val UPDATE_PROFILE = "user/update"
    const val STATIC_CONTENT = "user/static-content/list"
    const val EXAM_CATEGORY_LIST = "user/home/exam-category-list"
    const val FAQ_LIST = "user/static-content/faq-list"
    const val TEST_LIST = "user/home/test-list"
    const val TEST_CONTEST = "user/home/test-contest"
    const val CONTEST_ENTRY = "user/home/contest-entry"
    const val MYCONTEST = "user/home/my-contest"
    const val ADD_AMOUNT = "user/wallet/add-amount"
    const val CHECK_ACCOUNT = "user/check_account"
    const val AMOUNT = "user/wallet/amount"
    const val WALLET_BY_CATEGORY = "user/wallet/walletByCategory"
    const val DETAILS = "user/contest/detail"
    const val CHILD_LEADER_BOARD = "user/contest/leaderboard-list"
    const val CONTEST_RESULTS_SET = "user/contest/result"
    const val CONTEST_RESULTS = "user/contest/get_result"
    const val PRACTICE_LIST = "user/practice-list/list"
    const val PRACTICE_COMPLETED = "user/practice/complete_list"
    const val PLAN_LIST = "user/plan/list"
    const val ADD_PLAN = "user/plan/add"
    const val CONTEST_LEADER_BOARD = "user/contest/winning_user_list"
    const val WITHDRAW = "user/wallet/amount-Withdraw"
    const val SUB = "user/my_sub/list"
    const val PRACTICE_DETAIL = "user/practice/detail"
    const val PRACTICE_START = "user/practice/start"
    const val SAVE_RESPONSE = "user/practice/save_response"
    const val PRACTICE_RESULT = "user/practice/result"
    const val PRACTICE_LEARDER_BOARD = "user/practice/leaderBoard"
    const val SEND_OTP = "user/sent_otp"
    const val AWS_CREDS = "user/bucket_data"
    const val CREATE_ORDER = "user/webhook/create_order"
    const val CREATE_RAZORPAYX_ACCOUNT = "user/razorpay/fund_account"
    const val RAZORPAY_PAYOUT = "user/razorpay/payout"

    const val SUCCESS = 200
    const val STATUS_FAILURE = 400
    const val STATUS_404 = 404
    const val STATUS_401 = 401
    const val STATUS_409 = 409
    const val STATUS_501 = 501
    const val STATUS_500 = 500
    const val STATUS_503 = 503

}