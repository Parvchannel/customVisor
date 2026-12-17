import android.util.Log
import com.macedonga.visor.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

/** Five model providers asked at once. Each gets 60 s; one that has not answered by then is cancelled and left out. */
object MultiModel {
    private const val TIMEOUT_MS = 60_000L
    const val DESCRIBE = "Describe what this photo shows in two or three sentences."

    /** The answers that came in time, by provider. Takes as long as the slowest call, and never more than 60 s. */
    suspend fun askAll(prompt: String, image: ByteArray? = null): Map<String, String> = coroutineScope {
        Log.d("CUSTOM_CODE_DAT", "MultiModel.askAll() starting for prompt: '$prompt', image size: ${image?.size ?: 0} bytes")
        val calls: List<Pair<String, suspend () -> String>> = listOf(
            "Gemini" to { callGemini(prompt, image) },
            "provider2" to { callProvider2(prompt, image) },
            "provider3" to { callProvider3(prompt, image) },
            "provider4" to { callProvider4(prompt, image) },
            "provider5" to { callProvider5(prompt, image) },
        )
        // All five start together; each has its own timeout, so a slow one never holds up the others.
        val results = calls.map { (name, call) ->
            async {
                val answer = try {
                    withTimeoutOrNull(TIMEOUT_MS) { call() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.d("CUSTOM_CODE_DAT", "MultiModel provider '$name' failed: ${e.message}")
                    null // a failed call counts like a late one
                }
                answer?.takeIf { it.isNotBlank() }?.also {
                    Log.d("CUSTOM_CODE_DAT", "MultiModel provider '$name' answered: ${it.take(50)}...")
                }?.let { name to it }
            }
        }.awaitAll().filterNotNull().toMap()
        Log.d("CUSTOM_CODE_DAT", "MultiModel.askAll() completed with ${results.size} successful responses: ${results.keys}")
        results
    }

    // runInterruptible: a blocking HTTP call inside is interrupted at the timeout, so its thread is not left waiting.

    private suspend fun callGemini(prompt: String, image: ByteArray?): String = runInterruptible(Dispatchers.IO) {
        // ur code here
        ""
    }

    private suspend fun callProvider2(prompt: String, image: ByteArray?): String = runInterruptible(Dispatchers.IO) {
        // ur code here
        ""
    }

    private suspend fun callProvider3(prompt: String, image: ByteArray?): String = runInterruptible(Dispatchers.IO) {
        // ur code here
        ""
    }

    private suspend fun callProvider4(prompt: String, image: ByteArray?): String = runInterruptible(Dispatchers.IO) {
        // ur code here
        ""
    }

    private suspend fun callProvider5(prompt: String, image: ByteArray?): String = runInterruptible(Dispatchers.IO) {
        // ur code here
        ""
    }
}
