package com.example.agroguardai.ml

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class MangoDiseaseClassifier(
    context: Context,
    private val modelFileName: String = MODEL_FILE_NAME,
    labels: List<String>? = null
) : AutoCloseable {

    data class Prediction(
        val classIndex: Int,
        val diseaseName: String,
        val confidence: Float,
        val probabilities: FloatArray
    )

    private val classLabels: List<String> = labels ?: DEFAULT_LABELS
    private val interpreter: Interpreter

    init {
        require(classLabels.size == OUTPUT_CLASSES) {
            "Labels size must be $OUTPUT_CLASSES but was ${classLabels.size}"
        }

        try {
            val modelBuffer = loadModelFile(context.assets, modelFileName)
            val options = Interpreter.Options()
            interpreter = Interpreter(modelBuffer, options)
        } catch (e: Exception) {
            throw IllegalStateException(
                "Failed to initialize TensorFlow Lite interpreter",
                e
            )
        }

        validateModel()
    }

    private fun loadModelFile(assetManager: AssetManager, fileName: String): ByteBuffer {
        val fileDescriptor = assetManager.openFd(fileName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    /**
     * Runs disease classification on the supplied Bitmap.
     *
     * IMPORTANT:
     * The TFLite model contains:
     *
     * Rescaling(1./127.5, offset=-1)
     *
     * Therefore Android must send RAW Float32 RGB values
     * in the range 0..255.
     *
     * Do NOT divide by 255 here.
     */
    fun predict(bitmap: Bitmap): Prediction {

        require(bitmap.width > 0 && bitmap.height > 0) {
            "Input bitmap has invalid dimensions: " +
                    "${bitmap.width}x${bitmap.height}"
        }

        // Resize to exactly 224x224.
        val resizedBitmap = Bitmap.createScaledBitmap(
            bitmap,
            INPUT_WIDTH,
            INPUT_HEIGHT,
            true
        )

        val inputBuffer = createInputBuffer(resizedBitmap)

        // Model output: [1, 8]
        val output = Array(1) {
            FloatArray(OUTPUT_CLASSES)
        }

        try {
            interpreter.run(inputBuffer, output)
        } catch (e: Exception) {
            throw IllegalStateException(
                "TensorFlow Lite inference failed",
                e
            )
        } finally {
            // Avoid keeping a temporary resized bitmap in memory.
            if (resizedBitmap !== bitmap) {
                resizedBitmap.recycle()
            }
        }

        val probabilities = output[0]

        require(probabilities.size == OUTPUT_CLASSES) {
            "Invalid model output size: ${probabilities.size}. " +
                    "Expected $OUTPUT_CLASSES."
        }

        // The model already has a Softmax output.
        // Therefore, DO NOT apply Softmax again.
        val bestIndex = probabilities.indices.maxByOrNull {
            probabilities[it]
        } ?: throw IllegalStateException(
            "Unable to determine predicted class"
        )

        val confidence = probabilities[bestIndex]

        val diseaseName = classLabels.getOrNull(bestIndex)
            ?: "Unknown"

        return Prediction(
            classIndex = bestIndex,
            diseaseName = diseaseName,
            confidence = confidence,
            probabilities = probabilities.copyOf()
        )
    }

    /**
     * Converts the 224x224 RGB Bitmap into the exact input
     * format expected by the model.
     *
     * Input tensor:
     * [1, 224, 224, 3]
     *
     * Data type:
     * FLOAT32
     *
     * Pixel range:
     * 0..255
     *
     * Channel order:
     * RGB
     */
    private fun createInputBuffer(bitmap: Bitmap): ByteBuffer {

        val inputBuffer = ByteBuffer
            .allocateDirect(INPUT_BYTE_COUNT)
            .order(ByteOrder.nativeOrder())

        val pixels = IntArray(
            INPUT_WIDTH * INPUT_HEIGHT
        )

        bitmap.getPixels(
            pixels,
            0,
            INPUT_WIDTH,
            0,
            0,
            INPUT_WIDTH,
            INPUT_HEIGHT
        )

        for (pixel in pixels) {

            // Android Bitmap pixels are stored as ARGB.
            // Extract RGB channels.
            val red = ((pixel shr 16) and 0xFF).toFloat()
            val green = ((pixel shr 8) and 0xFF).toFloat()
            val blue = (pixel and 0xFF).toFloat()

            /*
             * IMPORTANT:
             *
             * Send RAW 0..255 Float32 values.
             *
             * Do NOT do:
             * red / 255f
             *
             * Do NOT do:
             * (red - 127.5f) / 127.5f
             *
             * The model itself performs:
             *
             * (x / 127.5) - 1
             */
            inputBuffer.putFloat(red)
            inputBuffer.putFloat(green)
            inputBuffer.putFloat(blue)
        }

        inputBuffer.rewind()

        return inputBuffer
    }

    /**
     * Checks that the TFLite model has the dimensions and
     * datatype expected by this classifier.
     */
    private fun validateModel() {

        val inputTensor = interpreter.getInputTensor(0)
        val outputTensor = interpreter.getOutputTensor(0)

        val inputShape = inputTensor.shape()
        val outputShape = outputTensor.shape()

        require(
            inputShape.contentEquals(
                intArrayOf(
                    1,
                    INPUT_HEIGHT,
                    INPUT_WIDTH,
                    INPUT_CHANNELS
                )
            )
        ) {
            "Unexpected input shape: ${inputShape.contentToString()}"
        }

        require(
            inputTensor.dataType() ==
                    org.tensorflow.lite.DataType.FLOAT32
        ) {
            "Unexpected input datatype: ${inputTensor.dataType()}"
        }

        require(
            outputShape.contentEquals(
                intArrayOf(1, OUTPUT_CLASSES)
            )
        ) {
            "Unexpected output shape: ${outputShape.contentToString()}"
        }

        require(
            outputTensor.dataType() ==
                    org.tensorflow.lite.DataType.FLOAT32
        ) {
            "Unexpected output datatype: ${outputTensor.dataType()}"
        }

        Log.d(
            TAG,
            "Model validated successfully. " +
                    "Input=${inputShape.contentToString()}, " +
                    "Output=${outputShape.contentToString()}"
        )
    }

    /**
     * Releases TensorFlow Lite resources.
     */
    override fun close() {
        try {
            interpreter.close()
        } catch (e: Exception) {
            Log.e(
                TAG,
                "Error closing TensorFlow Lite interpreter",
                e
            )
        }
    }

    companion object {

        private const val TAG =
            "MangoDiseaseClassifier"

        private const val MODEL_FILE_NAME =
            "agroguard_mobilenetv2.tflite"

        private const val INPUT_WIDTH = 224
        private const val INPUT_HEIGHT = 224
        private const val INPUT_CHANNELS = 3

        private const val FLOAT_SIZE_BYTES = 4

        private const val OUTPUT_CLASSES = 8

        private const val INPUT_BYTE_COUNT =
            1 *
                    INPUT_WIDTH *
                    INPUT_HEIGHT *
                    INPUT_CHANNELS *
                    FLOAT_SIZE_BYTES

        /**
         * Must exactly match the class order used during training.
         */
        val DEFAULT_LABELS = listOf(
            "Anthracnose",
            "Bacterial Canker",
            "Cutting Weevil",
            "Die Back",
            "Gall Midge",
            "Healthy",
            "Powdery Mildew",
            "Sooty Mould"
        )
    }
}
