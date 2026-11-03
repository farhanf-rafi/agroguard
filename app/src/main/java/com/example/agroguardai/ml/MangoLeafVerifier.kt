package com.example.agroguardai.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.nio.FloatBuffer
import java.util.Collections
import kotlin.math.exp

class MangoLeafVerifier(private val context: Context) : AutoCloseable {

    data class Result(
        val isMangoLeaf: Boolean,
        val mangoScore: Float,
        val predictedIndex: Int,
        val predictedLabel: String,
        val errorMessage: String? = null
    )

    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session: OrtSession
    private val labels: List<String>
    private var mean: FloatArray = floatArrayOf(0.485f, 0.456f, 0.406f)
    private var std: FloatArray = floatArrayOf(0.229f, 0.224f, 0.225f)

    init {
        try {
            // To avoid OOM, copy the model to internal storage and load from path
            // instead of loading the entire 190MB+ byte array into the Java heap.
            val modelFile = File(context.filesDir, MODEL_FILE_NAME)
            
            // Basic check: if file doesn't exist or size is 0, copy it.
            // In a production app, you might want a more robust version check.
            if (!modelFile.exists() || modelFile.length() == 0L) {
                context.assets.open(MODEL_FILE_NAME).use { input ->
                    FileOutputStream(modelFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            
            session = env.createSession(modelFile.absolutePath)

            // Load labels
            labels = context.assets.open(LABEL_FILE_NAME).bufferedReader().useLines { it.toList() }
            if (labels.size < 16) {
                Log.w(TAG, "Labels file has fewer than 16 classes: ${labels.size}")
            }

            // Load preprocessing config
            loadPreprocessingConfig()
            
            validateModel()
        } catch (e: Exception) {
            Log.e(TAG, "Initialization failed", e)
            throw e
        }
    }

    private fun loadPreprocessingConfig() {
        try {
            val jsonString = context.assets.open(CONFIG_FILE_NAME).bufferedReader().use { it.readText() }
            val json = JSONObject(jsonString)
            val meanArray = json.getJSONArray("mean")
            val stdArray = json.getJSONArray("std")
            
            mean = FloatArray(3) { meanArray.getDouble(it).toFloat() }
            std = FloatArray(3) { stdArray.getDouble(it).toFloat() }
            
            Log.d(TAG, "Loaded preprocessing config: mean=${mean.contentToString()}, std=${std.contentToString()}")
        } catch (e: Exception) {
            Log.w(TAG, "Could not load $CONFIG_FILE_NAME, using defaults (ImageNet)", e)
        }
    }

    private fun validateModel() {
        val inputInfo = session.inputInfo
        val outputInfo = session.outputInfo
        
        Log.d(TAG, "Input Info: $inputInfo")
        Log.d(TAG, "Output Info: $outputInfo")
        
        // Basic validation of expected names
        if (!inputInfo.containsKey(INPUT_NAME)) {
            Log.w(TAG, "Input name mismatch. Expected $INPUT_NAME")
        }
        if (!outputInfo.containsKey(OUTPUT_NAME)) {
            Log.w(TAG, "Output name mismatch. Expected $OUTPUT_NAME")
        }
    }

    fun verify(bitmap: Bitmap): Result {
        var resized: Bitmap? = null
        try {
            resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
            val floatBuffer = prepareInputBuffer(resized)
            
            val inputName = session.inputNames.iterator().next()
            val inputTensor = OnnxTensor.createTensor(env, floatBuffer, longArrayOf(1, 3, INPUT_SIZE.toLong(), INPUT_SIZE.toLong()))
            
            inputTensor.use {
                val output = session.run(Collections.singletonMap(inputName, inputTensor))
                output.use {
                    @Suppress("UNCHECKED_CAST")
                    val logits = (output[0].value as Array<FloatArray>)[0]
                    
                    val probabilities = softmax(logits)
                    val bestIndex = probabilities.indices.maxByOrNull { probabilities[it] } ?: -1
                    val mangoScore = if (MANGO_CLASS_INDEX < probabilities.size) probabilities[MANGO_CLASS_INDEX] else 0f
                    
                    val isMangoLeaf = mangoScore >= THRESHOLD
                    val label = labels.getOrElse(bestIndex) { "Unknown" }

                    return Result(
                        isMangoLeaf = isMangoLeaf,
                        mangoScore = mangoScore,
                        predictedIndex = bestIndex,
                        predictedLabel = label
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Verification error", e)
            return Result(false, 0f, -1, "Error", e.message)
        } finally {
            resized?.recycle()
        }
    }

    private fun prepareInputBuffer(bitmap: Bitmap): FloatBuffer {
        val buffer = FloatBuffer.allocate(1 * 3 * INPUT_SIZE * INPUT_SIZE)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        // NCHW layout: [Channels, Height, Width]
        // Red channel
        for (i in pixels.indices) {
            val r = (pixels[i] shr 16 and 0xFF) / 255f
            buffer.put((r - mean[0]) / std[0])
        }
        // Green channel
        for (i in pixels.indices) {
            val g = (pixels[i] shr 8 and 0xFF) / 255f
            buffer.put((g - mean[1]) / std[1])
        }
        // Blue channel
        for (i in pixels.indices) {
            val b = (pixels[i] and 0xFF) / 255f
            buffer.put((b - mean[2]) / std[2])
        }
        
        buffer.rewind()
        return buffer
    }

    private fun softmax(logits: FloatArray): FloatArray {
        val maxLogit = logits.maxOrNull() ?: 0f
        val exps = logits.map { exp(it - maxLogit) }
        val sumExps = exps.sum()
        return exps.map { it / sumExps }.toFloatArray()
    }

    override fun close() {
        session.close()
        env.close()
    }

    companion object {
        private const val TAG = "MangoLeafVerifier"
        private const val MODEL_FILE_NAME = "mango_leaf_verifier.onnx"
        private const val LABEL_FILE_NAME = "mango_labels.txt"
        private const val CONFIG_FILE_NAME = "preprocessing_config.json"
        
        private const val INPUT_SIZE = 224
        private const val INPUT_NAME = "input"
        private const val OUTPUT_NAME = "logits"
        
        private const val MANGO_CLASS_INDEX = 8
        private const val THRESHOLD = 0.20f
    }
}
