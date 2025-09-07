package com.dream.dream_ias.fragments

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import com.dream.dream_ias.activity.RegistrationActivity
import com.dream.dream_ias.aws.AWSListener
import com.dream.dream_ias.aws.AWSUtils
import com.dream.dream_ias.databinding.FragmentUploadProfileBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.viewModel.AuthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class UploadPhotoFragment : BaseRegistrationFragment<FragmentUploadProfileBinding>(), AWSListener {

    private lateinit var progressDialog: MyProgressDialog
    private var profileImage: String = ""
    val TAG = UploadPhotoFragment::class.java.name
    private val viewModel: AuthViewModel by viewModels()
    private var cameraFile: File? = null
    private val CAMERA_REQUEST_CODE = 1001
    private val GALLERY_REQUEST_CODE = 1002
    val DENIED = "denied"
    val EXPLAINED = "explained"

    override fun onContinue() {
        val activity = requireActivity() as RegistrationActivity
        activity.params["image"] = profileImage
        moveToNext()


    }

    override fun getLayout(): FragmentUploadProfileBinding {
        return FragmentUploadProfileBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            progressDialog = MyProgressDialog(requireActivity())
            observer()
            viewModel.getAwsCreds()
            binding.tvSkip.setOnClickListener {
                activity.isSkip = true
                //startActivity(Intent(requireContext(), LoginActivity::class.java))
                CoroutineScope(Dispatchers.Main).launch {
                    viewModel.signUp(activity.params)
                }
            }
            binding.userPic.setOnClickListener {
                showImagePickDialog()
                /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (CommonUtil.checkCameraPermission2(requireActivity())) {
                    openGallery()
                } else {
                    CommonUtil.requestCamFilePermission2(requireActivity())
                }
            } else {
                if (CommonUtil.checkCameraPermission(requireActivity())) {
                    openGallery()
                } else {
                    CommonUtil.requestCamFilePermission(requireActivity())
                }
            }*/


            }
        }catch (e:Exception){
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} "+e.message)
        }
    }

    private fun openGallery() {
        val imagePicker = Intent(Intent.ACTION_GET_CONTENT)
        imagePicker.type = "image/*"
        //pickImageLauncher.launch(imagePicker)
    }

    /* private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
         if (result.resultCode == Activity.RESULT_OK) {
             val data: Intent? = result.data
             val selectedImageUri = data?.data
 //            binding.userPic.setImageURI(selectedImageUri)
             Glide.with(requireActivity()).load(selectedImageUri).circleCrop().into(binding.userPic)
             val imgPath = FilePath.getPath(requireActivity(), selectedImageUri!!)
             AWSUtils(
                 requireContext(),
                 imgPath,
                 this
             )

         }
     }*/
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

            openCamera()
           /* val intent = Intent(requireContext(), TakeImageWithCrop::class.java)
            intent.putExtra("from", "camera")
            startActivityForResult(intent, TakeImageWithCrop.CAMERA_REQUEST)
*/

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

        if (resultCode == Activity.RESULT_OK) {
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

    override fun onAWSLoader(isLoader: Boolean) {
        progressDialog.show()
        Log.d(TAG, "onAWSLoader: $isLoader ")
    }

    override fun onAWSSuccess(url: String?) {
        progressDialog.dismiss()
        Log.d(TAG, "onAWSSuccess: $url")
        Glide.with(requireActivity()).load(currentImagePath.toString()).circleCrop()
            .into(binding.userPic)
        profileImage = url ?: ""
    }

    override fun onAWSError(error: String?) {
        progressDialog.dismiss()
        Log.e(TAG, "onAWSError: $error")
    }

    override fun onAWSProgress(progress: Int?) {
        progressDialog.show()
        Log.d(TAG, "onAWSProgress: $progress")
    }

    private fun observer() {
        viewModel.userSignUp.observe(requireActivity()) {
            when (it) {
                is Resource.Loading -> {
                    Log.d(TAG, "observer: Loading")
                }

                is Resource.Success -> {
                    if (it.value?.status == Constants.SUCCESS) {
                        App.app.prefManager.loginData = it.value.data
                        requireActivity().shortToast(it.value.message ?: "")
                        moveToNext()
                    } else if (it.value?.status == Constants.STATUS_FAILURE) {
                        requireActivity().shortToast(it.value.message ?: "")
                    } else if (it.value?.status == Constants.STATUS_409) {
                        requireActivity().shortToast(it.value.message ?: "")
                    } else if (it.value?.status == Constants.STATUS_500) {
                        requireActivity().shortToast(it.value.message ?: "")
                    }
                }

                is Resource.Failure -> {
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    requireActivity().shortToast("Something Went Wrong")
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
                            AwsCreds.IMAGE_URL = "https://${AwsCreds.BUCKET_NAME}.s3.amazonaws.com/"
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

}