package com.dream.dream_ias.fragments

import android.Manifest
import android.app.Activity.RESULT_OK
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.dream.dream_ias.AwsCreds
import com.dream.dream_ias.R
import com.dream.dream_ias.aws.AWSListener
import com.dream.dream_ias.aws.AWSUtils
import com.dream.dream_ias.databinding.FragmentProfileBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import java.io.File

class ProfileFragment : BaseFragment<FragmentProfileBinding>(), AWSListener {


    private val viewModel: AuthViewModel by viewModels()
    private val TAG: String? = ProfileFragment::class.java.name
    private lateinit var progressDialog: MyProgressDialog
    private var profileImage: String = App.app.prefManager.userDetail?.image.toString()
    private var cameraFile: File? = null
    private val CAMERA_REQUEST_CODE = 1001
    private val GALLERY_REQUEST_CODE = 1002
    val DENIED = "denied"
    val EXPLAINED = "explained"

    override fun getLayout(): FragmentProfileBinding {
        return FragmentProfileBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            Log.e(
                "AwsCreds",
                "${AwsCreds.BUCKET_NAME} ${AwsCreds.REGION} ${AwsCreds.FOLDER_PATH} ${AwsCreds.IMAGE_URL} ${AwsCreds.IMAGE_URL}"
            )
            initView()
            listener()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }

    private fun initView() {
        viewModel.getAwsCreds()

        progressDialog = MyProgressDialog(requireActivity())
        progressDialog.dismiss()



        binding.textView50.text = App.app.prefManager.userDetail?.fullName.toString()
//        binding.textView501.text = App.app.prefManager.userDetail?.lastName.toString()
        if (!App.app.prefManager.userDetail?.email.isNullOrEmpty()) {
            binding.textView5011.text = App.app.prefManager.userDetail?.email.toString()
            binding.imageView19.visibility = View.VISIBLE
        } else {
            binding.imageView19.visibility = View.GONE
        }

        binding.textView50111.text = App.app.prefManager.userDetail?.phoneNumber.toString()
        if (!App.app.prefManager.userDetail?.image.isNullOrEmpty()) {


            Glide.with(requireContext()).load(App.app.prefManager.userDetail?.image.toString())
                .into(binding.imageView18)


        }


//////////
        binding.editText2.setText(App.app.prefManager.userDetail?.fullName.toString())
        binding.editText4.setText(App.app.prefManager.userDetail?.email.toString())
        binding.phone.setText(App.app.prefManager.userDetail?.phoneNumber.toString())
        binding.phone.isEnabled = false
        if (!App.app.prefManager.userDetail?.image.isNullOrEmpty()) {
            Glide.with(requireContext()).load(App.app.prefManager.userDetail?.image.toString())
                .into(binding.imageView181)
        }
    }

    private fun listener() {
        binding.textView46.setOnClickListener {
            if (binding.mainProfile.visibility == View.VISIBLE) {
                binding.textView46.text = "Save"
                binding.saveProfile.visibility = View.VISIBLE
                binding.mainProfile.visibility = View.GONE
            } else {
                val token = App.app.prefManager.loginData?.jwtToken.toString()
                val params = HashMap<String, Any>()
                params["fullName"] = binding.editText2.text.toString().trim()
                params["email"] = binding.editText4.text.toString().trim()
                params["phoneNumber"] = binding.phone.text.toString().trim()
                params["image"] = profileImage
                viewModel.updateUserDetail(token, params)
            }
        }

        binding.imageView181.setOnClickListener {
            showImagePickDialog()

        }

    }

    private fun showImagePickDialog() {
        val dialog: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        dialog.setMessage("Choose image")
        dialog.setPositiveButton(
            "Gallery"
        ) { _, _ ->
            openPhotoPicker()
            /*val intent = Intent(requireContext(), TakeImageWithCrop::class.java)
            intent.putExtra("from", "gallery")
            startActivityForResult(intent, TakeImageWithCrop.GALLERY_REQUEST)*/
        }
        dialog.setNegativeButton(
            "Camera"
        ) { _, _ ->
            openPhotoPicker()
            /* val intent = Intent(requireContext(), TakeImageWithCrop::class.java)
             intent.putExtra("from", "camera")
             startActivityForResult(intent, TakeImageWithCrop.CAMERA_REQUEST)*/

        }
        dialog.setNeutralButton(
            "Cancel"
        ) { dialog, which -> dialog.dismiss() }
        dialog.show()
    }

    fun openPhotoPicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "*/*"
        intent.putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*"))
        startActivityForResult(intent, GALLERY_REQUEST_CODE)
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            cameraFile = createImageFile()
            if (cameraFile != null) {
                val photoUri: Uri = FileProvider.getUriForFile(
                    requireContext(),
                    "com.dream.dream_ias",
                    cameraFile!!
                )
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE)
            }
        } else {
            // Request camera permission
            requestPermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
        }
    }

    private fun createImageFile(): File? {
        // Create a unique image file
        val imageDirectory = requireContext().getExternalFilesDir(null)
        return File.createTempFile("image_${System.currentTimeMillis()}", ".jpg", imageDirectory)
    }


    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result: Map<String, Boolean> ->
            val deniedList: List<String> = result.filter {
                !it.value
            }.map {
                it.key
            }

            when {
                deniedList.isNotEmpty() -> {
                    val map = deniedList.groupBy { permission ->
                        if (shouldShowRequestPermissionRationale(permission)) DENIED else EXPLAINED
                    }
                    try {
                        map[DENIED]?.let {
                            if (it.size > 0) {
                                Log.e("Denied ", " " + it.get(0))
                            } else {
                                Log.e("Denied ", "not index found ")
                            }
                        }
                        if (map[EXPLAINED]?.size!! > 0) {
                            showSettingPermissionPage()
                        }
                    } catch (e: Exception) {
                        showSettingPermissionPage()
                    }
                }

                else -> {
                    // Permissions granted, proceed with the action
                    when {
                        result[Manifest.permission.CAMERA] == true -> openCamera()
                        result[Manifest.permission.READ_EXTERNAL_STORAGE] == true -> openPhotoPicker()
                    }
                }
            }
        }

    private fun showSettingPermissionPage() {
        /*if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {*/
        val adb: androidx.appcompat.app.AlertDialog.Builder =
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
        adb.setTitle("App Permissions")
        adb.setMessage("Click on ok then app will redirect to app settings then please click on Other Permissions and Please Allow All")
        adb.setPositiveButton("ok", DialogInterface.OnClickListener { dialogInterface, i ->
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            val uri: Uri = Uri.fromParts("package", requireActivity().packageName, null)
            intent.data = uri
            startActivity(intent)

        })
        adb.setNegativeButton("cancel",
            DialogInterface.OnClickListener { dialogInterface, i ->
                /*finishAffinity()*/
                dialogInterface.dismiss()
                Toast.makeText(
                    requireContext(),
                    "Can't proceed without permission. Please enable required permissions",
                    Toast.LENGTH_LONG
                ).show()
            })
        adb.show()
        /*  }else{
              Toast.makeText(this,"Allow required permission",Toast.LENGTH_LONG).show()
          }*/
    }

    private var currentImagePath: Uri = Uri.EMPTY
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val path = data?.getStringExtra("filePath")

        if (resultCode == RESULT_OK) {
            if (requestCode == CAMERA_REQUEST_CODE) {
                // Since data is null, use photoUri from when you launched the intent
                if (cameraFile != null) {
                    Loaders.show(requireContext())
                    // Build the URI again
                    val photoUri: Uri = FileProvider.getUriForFile(
                        requireContext(),
                        "com.dream.dream_ias",
                        cameraFile!!
                    )
                    currentImagePath = photoUri
                    AWSUtils(requireContext(), cameraFile!!.absolutePath, this)
                }
            } else if (requestCode == GALLERY_REQUEST_CODE) {
                val selectedUri = data?.data
                if (selectedUri != null) {
                    Loaders.show(requireContext())
                    currentImagePath = selectedUri
                    // If you need a file path for AWSUtils, convert Uri to file path if needed
//                    AWSUtils(requireContext(), selectedUri.toString(), this)
                    uploadFromContentUri(requireContext(), selectedUri)
                }
            }
        }
    }

    fun uploadFromContentUri(context: Context, uri: Uri) {
        // Use ContentResolver to open InputStream
        val inputStream = context.contentResolver.openInputStream(uri)
        if (inputStream != null) {
            // Create a temporary file
            val tempFile = File.createTempFile("upload_img", ".jpg", context.cacheDir)
            tempFile.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            // Now upload tempFile with AWSUtils or your upload logic
            AWSUtils(context, tempFile.absolutePath, this)
        } else {
            // Handle error: couldn't open stream
            Toast.makeText(context, "Unable to access selected image", Toast.LENGTH_SHORT).show()
        }
    }


    private fun observer() {

        viewModel.updateUserDetail.observe(viewLifecycleOwner) {


            when (it) {

                is Resource.Loading -> {
                    progressDialog.show()

                    Log.d(TAG, "observer: Loading")
                    ToastUtils.showToast(requireContext(), "Loader")


                }

                is Resource.Success -> {
                    progressDialog.dismiss()

                    ToastUtils.showToast(requireContext(), "Success")

                    Log.e(ContentValues.TAG, "observer: " + it.value?.data?.isbankVerify)

                    if (it.value?.status == Constants.SUCCESS) {
                        App.app.prefManager.userDetail = it.value?.data

                        CommonUtil.showSnackBar(
                            requireActivity(),
                            it.value.message.toString(),
                            android.R.color.holo_green_dark

                        )



                        Log.d(TAG, "observer: success")
                        App.app.prefManager.userDetail = it.value.data
                        binding.textView46.text = "Edit"
                        binding.saveProfile.visibility = View.GONE
                        binding.mainProfile.visibility = View.VISIBLE

                        binding.textView50.text =
                            App.app.prefManager.userDetail?.fullName.toString()
//                        binding.textView501.text =
//                            App.app.prefManager.userDetail?.lastName.toString()
                        binding.textView5011.text =
                            App.app.prefManager.userDetail?.email.toString()
                        binding.textView50111.text =
                            App.app.prefManager.userDetail?.phoneNumber.toString()
                        Glide.with(requireContext())
                            .load(App.app.prefManager.userDetail?.image.toString())
                            .into(binding.imageView18)
                        /*  Glide.with(requireActivity()).load(currentImagePath.toString()).into(binding.imageView18)
                          profileImage =App.app.prefManager.userDetail?.image.toString()*/


                    } else {
                        ToastUtils.showToast(requireContext(), "Error")


                        CommonUtil.showSnackBar(
                            requireActivity(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    progressDialog.dismiss()
                    ToastUtils.showToast(requireContext(), "Fail")
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    progressDialog.dismiss()
                    ToastUtils.showToast(requireContext(), "Outside else")

                    CommonUtil.showSnackBar(
                        requireActivity(),
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }

        viewModel.getAwsCred.observe(viewLifecycleOwner) {
            when (it) {

                is Resource.Loading -> {
                    progressDialog.show()
                    Log.d(TAG, "observer: Loading")
                    ToastUtils.showToast(requireContext(), "Loader")
                }

                is Resource.Success -> {
                    progressDialog.dismiss()

                    ToastUtils.showToast(requireContext(), "Success")


                    if (it.value?.code == Constants.SUCCESS) {
                        it.value.creds?.let { cred ->
                            AwsCreds.ACCESS_KEY = cleanString(cred.accessKeyId ?: "")
                            AwsCreds.SECRET_KEY = cleanString(cred.secretAccessKey ?: "")
                            AwsCreds.REGION = cleanString(cred.region ?: "")
                            AwsCreds.BUCKET_NAME = cleanString(cred.bucketName ?: "")
                            AwsCreds.IMAGE_URL =
                                "https://${AwsCreds.BUCKET_NAME}.s3.amazonaws.com/"
                            AwsCreds.FOLDER_PATH = cleanString(cred.dirName ?: "")
                        }
                    } else {
                        ToastUtils.showToast(requireContext(), "Error")
                        CommonUtil.showSnackBar(
                            requireActivity(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    progressDialog.dismiss()
                    ToastUtils.showToast(requireContext(), "Fail")
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    progressDialog.dismiss()
                    ToastUtils.showToast(requireContext(), "Outside else")

                    CommonUtil.showSnackBar(
                        requireActivity(),
                        "Something Went Wrong",
                        android.R.color.holo_red_light
                    )
                }
            }
        }
    }

    override fun onAWSLoader(isLoader: Boolean) {
        progressDialog.show()
        Log.d(TAG, "onAWSLoader: $isLoader ")
    }

    override fun onAWSSuccess(url: String?) {
        progressDialog.dismiss()
        Log.d(TAG, "onAWSSuccess: $url")
        Glide.with(requireActivity()).load(currentImagePath.toString())
            .into(binding.imageView181)
        profileImage = url ?: App.app.prefManager.userDetail?.image.toString()
    }

    override fun onAWSError(error: String?) {
        Log.e(TAG, "onAWSError: $error")
    }

    override fun onAWSProgress(progress: Int?) {
        Log.d(TAG, "onAWSProgress: $progress")
    }


}