package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.AsyncTask
import android.util.Log
import android.widget.TextView
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class QuotesAsyncTask(private val quoteTextView: TextView) : AsyncTask<Void, Void, String>() {

    override fun doInBackground(vararg params: Void?): String? {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url(Constants.QUOTES_WEB_SERVICE_ADDRESS)
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return "Eroare HTTP: ${response.code}"
                }

                val jsonString = response.body?.string() ?: return "Răspuns gol"
                val jsonObject = JSONObject(jsonString)
                val quotesArray = jsonObject.getJSONArray("quotes")
                val firstQuote = quotesArray.getJSONObject(0)

                val quote = firstQuote.getString("quote")
                val author = firstQuote.getString("author")
                "\"$quote\" — $author"
            }
        } catch (e: Exception) {
            Log.e(Constants.TAG, "Quote fetch error: ${e.message}")
            "Eroare la încărcarea citatului: ${e.message}"
        }
    }

    override fun onPostExecute(result: String?) {
        quoteTextView.text = result
    }
}