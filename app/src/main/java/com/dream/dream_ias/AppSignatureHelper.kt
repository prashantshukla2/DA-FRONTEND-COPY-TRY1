package com.dream.dream_ias

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.util.Base64
import android.util.Log
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.Arrays


//class AppSignatureHelper(context: Context?) : ContextWrapper(context) {
//    val appSignatures: ArrayList<String>
//        get() {
//            val appCodes = ArrayList<String>()
//
//            try {
//                // Get all package signatures for the current package
//                val packageName = packageName
//                val packageManager = packageManager
//                val signatures: Array<Signature> = packageManager.getPackageInfo(
//                    packageName,
//                    PackageManager.GET_SIGNATURES
//                ).signatures
//
//
//                // For each signature create a compatible hash
//                for (signature in signatures) {
//                    Log.e("signature", "$signature")
//                    val hash = hash(packageName, signature.toCharsString())
//                    if (hash != null) {
//                        appCodes.add(String.format("%s", hash))
//                    }
//                }
//            } catch (e: PackageManager.NameNotFoundException) {
//                Log.v(TAG, "Unable to find package to obtain hash.", e)
//            }
//            return appCodes
//        }
//
//    companion object {
//        val TAG: String = AppSignatureHelper::class.java.simpleName
//
//        private const val HASH_TYPE = "SHA-256"
//        const val NUM_HASHED_BYTES: Int = 9
//        const val NUM_BASE64_CHAR: Int = 11
//        const val appSignature =
//            "3082058830820370a003020102021401eb78648cf9fe7277283ced2f5385ad748e5340300d06092a864886f70d01010b05003074310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e205669657731143012060355040a130b476f6f676c6520496e632e3110300e060355040b1307416e64726f69643110300e06035504031307416e64726f69643020170d3234303730343132353235375a180f32303534303730343132353235375a3074310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e205669657731143012060355040a130b476f6f676c6520496e632e3110300e060355040b1307416e64726f69643110300e06035504031307416e64726f696430820222300d06092a864886f70d01010105000382020f003082020a0282020100bbcad9aa74ca51619b00a397e58a9e1ea89822e0a2fac04d1f7b0aa4b5da50d532486b1696fc52b45ec5218cfa7d449e50c4a9cff9c364f089f764ae9c3637cac0ff6852a7a4538426bdd98bd5569d665cd77d681bbea88ebf62dc79b100a3065641272cfea63eee223cedc9fe6e7a94a260b8a5084cbf76b31aa9bdfaff84250bc9a2611c37f04025ef08f14354f0350b55aa68e20c50861bad4f7007d49b01fda19f9f42e2fb12da9e6b554953ce62b1fb510d686e8a93933e34aae604dac202f4329454487f32cef71bc326a68ba0f1d747cb045637f0df6710ba3a981b0ad97dc597fa6b0703b965bb7b26415153fa6e47a67d37de96feef91495cf23d93d7ba0d7d0dac07098ed0ea9d15474b086392b9198e32d37fe6c7cfb53fedd133bc6e679e91731788e73861f644d2fc7b3c3081888797d90d626291acdfc85b90c7f0233e7ff8b329a61d9c7cf3a3b4b4c8cf7c943dcbb11ba8a4177b5cc3884361d230d894d43094f2e816c22bbbe37995b019bd21fc0e8b3b6042b3051569061915df353c8eed40540da08315d1df2665a26084e5d55b0da9f32a42bb80566efee11018ba09d6ab912f82b505a87164f4be058c3add9b86345c7a92bd1f78d54234081f9a16742bd7b76d4f914e4807a879212dff2cb6349fe8d0aab0bf746c87ddb844a8f7e9d77eb85de13e59298a363805347316ff1c7154e915ba913e5b0203010001a310300e300c0603551d13040530030101ff300d06092a864886f70d01010b050003820201008a8cfa5e96ed276f117cca280e281029036ad6cbc9ec93fea23441441f15cff5038412ce77223cb4edafc2ababc78db50dba783e954218e3e136aab29872434e65efc573ed5c2bee6b7ef659a2e910b3db71c7ad75169bad025cf17ec19b46110bb06898bb820dbe35595dfdf88251e18f5ad8370877737effe6481027ab51cc048ae05e4c35933407666ccbbd4b7128b2dd9a048da9141c14123121e9bf1e5ff6b1259ed42815dacb1374346e747adbaa37570ba84cf85d990f3dd3c316455e6174c6fe16e60fed7e468c6bf40776abf663a4d7ed66d4854845e6be2eee70570b860181707c4c043e42e93eaaa787490a7ca5a21670b0ad3e089d2cc080150daea1578c5a2eb81a360a46de4351368f496a7b16fa073bde928b200c7a5800bd69e493f36d7bfc65ba1595b558722b009c9f27d1c76ee5be3259cfc47776ccab10b737afe38367a187cf1be1c97eb067436ebc688806d6eb38cb9919f3b58c5e3704100ffd5b0e092e9867f089cc29a036245b2865d7c2bd289bc2c05e87f062de9627040254c99c0791b7d61066e1c9c6372c25a42f3272f4767ab026f2a0051ce3a22c943d694618377369676267db7e21db5716b13b1c60da45a34af8d4a3b4d5f4f25b10889bd718d838898608f8275843b0eaca57683aabfda34054472ba9a41d1eebfe0e62e646220496140cd5dbdd799a275af6225215b024b8e8b32e"
//        @SuppressLint("LongLogTag")
//        private fun hash(packageName: String, appSignaturee: String): String? {
//            val appInfo = "$packageName $appSignature"
//            Log.e("smsretreiver", "$packageName $appSignature")
//            try {
//                val messageDigest = MessageDigest.getInstance(HASH_TYPE)
//                messageDigest.update(appInfo.toByteArray(StandardCharsets.UTF_8))
//                var hashSignature = messageDigest.digest()
//
//                // truncated into NUM_HASHED_BYTES
//                hashSignature = Arrays.copyOfRange(hashSignature, 0, NUM_HASHED_BYTES)
//                // encode into Base64
//                var base64Hash: String =
//                    Base64.encodeToString(hashSignature, Base64.NO_PADDING or Base64.NO_WRAP)
//                base64Hash = base64Hash.substring(0, NUM_BASE64_CHAR)
//
//                Log.e(
//                    "smsretreiver" + "sms_sample_test",
//                    String.format("pkg: %s -- hash: %s", packageName, base64Hash)
//                )
//                return base64Hash
//            } catch (e: NoSuchAlgorithmException) {
//                Log.e("smsretreiver" + "sms_sample_test", "hash:NoSuchAlgorithm", e)
//            }
//            return null
//        }
//    }
//}
//
//
////object AppSignatureHelper {
////
////    fun getAppSignature(context: Context): String {
////        try {
////            val packageName = context.packageName
////            val signatures = context.packageManager.getPackageInfo(packageName, 64).signatures
////
////            val md: MessageDigest = MessageDigest.getInstance("SHA-256")
////            md.update(signatures[0].toByteArray())
////
////            val hash = Base64.encodeToString(md.digest(), Base64.NO_WRAP)
////            return hash.substring(0, 11)  // Use first 11 characters only
////
////        } catch (e: NoSuchAlgorithmException) {
////            Log.e("HashKey", "Error: ${e.message}")
////        }
////        return ""
////    }
////}
