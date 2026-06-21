package com.example.agroguardai.ui.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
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
import com.example.agroguardai.data.mock.AIPredictor
import com.example.agroguardai.databinding.FragmentScanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ScanFragment : Fragment() {
    private var _binding: FragmentScanBinding? = null
    private val binding get() = _binding!!
    private var selectedBitmap: Bitmap? = null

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
            try {
                val bitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
                selectedBitmap = bitmap
                binding.previewImage.setImageBitmap(bitmap)
                binding.emptyState.visibility = View.GONE
                binding.analyzeButton.isEnabled = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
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

    private fun analyzeImage() {
        binding.loadingContainer.visibility = View.VISIBLE
        binding.analyzeButton.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val result = withContext(Dispatchers.Default) {
                AIPredictor.analyzeImageWithDelay(2000)
            }

            binding.loadingContainer.visibility = View.GONE

            val bundle = Bundle().apply {
                putString("diseaseName", result.diseaseName)
                putString("scientificName", result.scientificName)
                putInt("confidence", result.confidence)
                putString("severity", result.severity)
                putStringArray("symptoms", result.symptoms.toTypedArray())
                putStringArray("causes", result.causes.toTypedArray())
                putStringArray("treatments", result.treatments.toTypedArray())
                putStringArray("preventionTips", result.preventionTips.toTypedArray())
            }

            findNavController().navigate(R.id.action_scan_to_result, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
