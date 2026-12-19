package cz.whislog.data

import cz.whislog.BuildConfig
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class OpenFoodFactsProduct(
    val barcode: String,
    val name: String,
    val brand: String,
    val quantity: String
)

object OpenFoodFactsClient {
    private const val MAX_RESPONSE_BYTES = 1_000_000

    suspend fun findProduct(barcode: String, languageCode: String): OpenFoodFactsProduct? =
        withContext(Dispatchers.IO) {
            if (!barcode.matches(Regex("[0-9]{8,14}"))) {
                throw IllegalArgumentException("The scanned barcode is invalid.")
            }

            val fields = "code,product_name,abbreviated_product_name,brands,quantity"
            val url = URL(
                "https://world.openfoodfacts.org/api/v2/product/$barcode.json" +
                    "?fields=$fields&lc=$languageCode"
            )
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 8_000
                connection.readTimeout = 8_000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "WhisLog/${BuildConfig.VERSION_NAME} (Android app)")

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) return@withContext null
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("Open Food Facts returned HTTP $responseCode.")
                }

                val responseText = connection.inputStream.use(::readBoundedResponse)
                val response = try {
                    JSONObject(responseText)
                } catch (error: JSONException) {
                    throw IOException("Open Food Facts returned invalid product data.", error)
                }
                if (response.optInt("status") != 1) return@withContext null

                val product = response.optJSONObject("product") ?: return@withContext null
                val name = product.valueOrEmpty("product_name")
                    .ifBlank { product.valueOrEmpty("abbreviated_product_name") }
                OpenFoodFactsProduct(
                    barcode = product.valueOrEmpty("code").ifBlank { barcode },
                    name = name,
                    brand = product.valueOrEmpty("brands"),
                    quantity = product.valueOrEmpty("quantity")
                )
            } finally {
                connection.disconnect()
            }
        }

    private fun readBoundedResponse(input: java.io.InputStream): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8_192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > MAX_RESPONSE_BYTES) {
                throw IOException("Open Food Facts response exceeded the size limit.")
            }
            output.write(buffer, 0, count)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private fun JSONObject.valueOrEmpty(key: String): String =
        optString(key).takeUnless { it == "null" }?.trim().orEmpty()
}
