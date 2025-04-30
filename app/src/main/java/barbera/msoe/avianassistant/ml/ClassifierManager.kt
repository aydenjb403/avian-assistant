package barbera.msoe.avianassistant.ml

import android.content.Context
import android.graphics.Bitmap
import barbera.msoe.avianassistant.utils.assetFilePath
import org.pytorch.IValue
import org.pytorch.Module
import org.pytorch.Tensor
import org.pytorch.torchvision.TensorImageUtils


class ClassifierManager(context: Context) {

    // Load the TorchScript model from assets
    private val model: Module = Module.load(assetFilePath(context, "resnet50_traced.pt"))

    // Load class labels from assets (bird_labels.txt)
    private val classLabels: List<String> = loadLabels(context)

    /**
     * Loads the bird class labels from a text file in assets.
     * Each label should be on a new line.
     */
    private fun loadLabels(context: Context): List<String> {
        val labels = mutableListOf<String>()
        context.assets.open("bird_labels.txt").bufferedReader().useLines { lines ->
            lines.forEach { labels.add(it.trim()) }
        }
        return labels
    }

    /**
     * Predicts the bird species from a given Bitmap image.
     * @param bitmap The captured or uploaded image.
     * @return A Pair of (predicted label, confidence score)
     */
    fun predict(bitmap: Bitmap): Pair<String, Float> {
        // Preprocess the Bitmap into a normalized Tensor
        val inputTensor = TensorImageUtils.bitmapToFloat32Tensor(
            bitmap,
            TensorImageUtils.TORCHVISION_NORM_MEAN_RGB,    // Mean for ImageNet
            TensorImageUtils.TORCHVISION_NORM_STD_RGB      // Std for ImageNet
        )

        // Run inference
        val outputTensor = model.forward(IValue.from(inputTensor)).toTensor()
        val scores = outputTensor.dataAsFloatArray

        // Find the highest score index
        val maxScoreIdx = scores.indices.maxByOrNull { scores[it] } ?: -1

        // Apply softmax to get probability distribution
        val expScores = scores.map { Math.exp(it.toDouble()) }
        val sumExp = expScores.sum()
        val probabilities = expScores.map { it / sumExp }

        val confidence = probabilities[maxScoreIdx].toFloat()
        val predictedLabel = if (maxScoreIdx in classLabels.indices) {
            classLabels[maxScoreIdx]
        } else {
            "Unknown"
        }

        return Pair(predictedLabel, confidence)
    }
}