package com.dream.dream_ias.apiResponse


import com.google.gson.annotations.SerializedName

data class AwsCredModel(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("creds")
    val creds: Creds?,
    @SerializedName("message")
    val message: String?
)

data class Creds(
    @SerializedName("accessKeyId")
    val accessKeyId: String?,
    @SerializedName("bucketName")
    val bucketName: String?,
    @SerializedName("dirName")
    val dirName: String?,
    @SerializedName("region")
    val region: String?,
    @SerializedName("secretAccessKey")
    val secretAccessKey: String?
)