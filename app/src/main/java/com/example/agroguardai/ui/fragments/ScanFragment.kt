package com.example.agroguardai.ui.fragments

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.agroguardai.R
import com.example.agroguardai.data.mock.DiseaseDatabase
import com.example.agroguardai.databinding.FragmentScanBinding
import com.example.agroguardai.ml.MangoDiseaseClassifier
import com.example.agroguardai.ml.MangoLeafVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ScanFragment : Fragment() {
    private var _binding: FragmentScanBinding? = null
    private val binding get() = _binding!!
    private var selectedBitmap: Bitmap? = null
    private var classifier: MangoDiseaseClassifier? = null
    private var verifier: MangoLeafVerifier? = null

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val bitmap = result.data?.getParcelableExtra<Bitmap>("data")
            bitmap?.let {
                selectedBitmap = it
                binding.previewImage.setImageBitmap(it)
                binding.emptyState.visibility = View.GONE
                binding.analyzeButton.isEnabled = true
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(requireContext(), "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            processGalleryImage(it)
        }
    }

    private fun processGalleryImage(uri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val bitmap = decodeSampledBitmapFromUri(uri, 1024, 1024)
                withContext(Dispatchers.Main) {
                    if (bitmap != null) {
                        selectedBitmap?.recycle()
                        selectedBitmap = bitmap
                        binding.previewImage.setImageBitmap(bitmap)
                        binding.emptyState.visibility = View.GONE
                        binding.analyzeButton.isEnabled = true
                    } else {
                        Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun decodeSampledBitmapFromUri(uri: Uri, reqWidth: Int, reqHeight: Int): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            requireContext().contentResolver.openInputStream(uri).use {
                BitmapFactory.decodeStream(it, null, options)
            }

            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false
            
            requireContext().contentResolver.openInputStream(uri).use {
                BitmapFactory.decodeStream(it, null, options)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            classifier = MangoDiseaseClassifier(requireContext())
            verifier = MangoLeafVerifier(requireContext())
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Failed to initialize AI models", Toast.LENGTH_LONG).show()
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.cameraButton.setOnClickListener {
            checkCameraPermissionAndOpen()
        }

        binding.galleryButton.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.analyzeButton.setOnClickListener {
            analyzeImage()
        }
    }

    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(intent)
    }

    private suspend fun saveBitmapToFile(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = "scan_${UUID.randomUUID()}.jpg"
            val file = File(requireContext().getExternalFilesDir(null), fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun analyzeImage() {
        val bitmap = selectedBitmap ?: return
        val currentClassifier = classifier ?: run {
            Toast.makeText(requireContext(), "Classifier not ready", Toast.LENGTH_SHORT).show()
            return
        }
        val currentVerifier = verifier ?: run {
            Toast.makeText(requireContext(), "Verifier not ready", Toast.LENGTH_SHORT).show()
            return
        }

        binding.loadingContainer.visibility = View.VISIBLE
        binding.analyzeButton.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Step 1: Verification
                val verificationResult = withContext(Dispatchers.Default) {
                    currentVerifier.verify(bitmap)
                }

                if (verificationResult.errorMessage != null) {
                    throw Exception(verificationResult.errorMessage)
                }

                if (!verificationResult.isMangoLeaf) {
                    binding.loadingContainer.visibility = View.GONE
                    binding.analyzeButton.isEnabled = true
                    Toast.makeText(requireContext(), 
                        "This image may not contain a mango leaf. Please capture or select a clear mango-leaf image.", 
                        Toast.LENGTH_LONG).show()
                    return@launch
                }

                // Step 2: Classification (only if verified)
                val prediction = withContext(Dispatchers.Default) {
                    currentClassifier.predict(bitmap)
                }

                val disease = DiseaseDatabase.getDiseaseByName(prediction.diseaseName)
                val imagePath = saveBitmapToFile(bitmap)
                
                binding.loadingContainer.visibility = View.GONE

                if (disease != null) {
                    val bundle = Bundle().apply {
                        putString("diseaseName", disease.name)
                        putString("scientificName", disease.scientificName)
                        putInt("confidence", (prediction.confidence * 100).toInt())
                        putString("category", disease.category)
                        putString("imageUri", imagePath)
                        putStringArray("symptoms", disease.symptoms.toTypedArray())
                        putStringArray("causes", disease.causes.toTypedArray())
                        putStringArray("treatments", disease.treatments.toTypedArray())
                        putStringArray("preventionTips", disease.preventionTips.toTypedArray())
                    }
                    findNavController().navigate(R.id.action_scan_to_result, bundle)
                } else {
                    Toast.makeText(requireContext(), "Disease details not found", Toast.LENGTH_SHORT).show()
                    binding.analyzeButton.isEnabled = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                binding.loadingContainer.visibility = View.GONE
                binding.analyzeButton.isEnabled = true
                Toast.makeText(requireContext(), "Analysis failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        classifier?.close()
        classifier = null
        verifier?.close()
        verifier = null
        selectedBitmap?.recycle()
        selectedBitmap = null
        _binding = null
    }
}
