package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.AsyncTask
import android.util.Log
import android.widget.TextView
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants
import java.io.IOException
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.data.OperationsDatabaseHelper


class CalculatorWebServiceAsyncTask(private val resultTextView: TextView, private val dbHelper: OperationsDatabaseHelper) : AsyncTask<String, Void, String>() {

    override fun doInBackground(vararg params: String?): String? {
        Log.d(Constants.TAG, "Params: op1=${params[0]}, op2=${params[1]}, op=${params[2]}, method=${params[3]}")
        val operator1 = params[0]
        val operator2 = params[1]
        val operation = params[2]
        val method = params[3]?.toInt() ?: 0

        if (operator1.isNullOrEmpty() || operator2.isNullOrEmpty()) {
            return Constants.ERROR_MESSAGE_EMPTY
        }

        val client = OkHttpClient()
        val request: Request = when (method) {
            Constants.GET_OPERATION -> {
                val url = "${Constants.GET_WEB_SERVICE_ADDRESS}?" +
                        "${Constants.OPERATION_ATTRIBUTE}=$operation&" +
                        "${Constants.OPERATOR1_ATTRIBUTE}=$operator1&" +
                        "${Constants.OPERATOR2_ATTRIBUTE}=$operator2"
                Request.Builder()
                    .url(url)
                    .build()
            }

            Constants.POST_OPERATION -> {
                val body = FormBody.Builder()
                    .add(Constants.OPERATION_ATTRIBUTE, operation ?: "")
                    .add(Constants.OPERATOR1_ATTRIBUTE, operator1)
                    .add(Constants.OPERATOR2_ATTRIBUTE, operator2)
                    .build()
                Request.Builder()
                    .url(Constants.POST_WEB_SERVICE_ADDRESS)
                    .post(body)
                    .build()
            }

            else -> return null
        }

        return try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val result = response.body?.string()
                    if (result != null) {
                        val methodName = if (method == Constants.GET_OPERATION) "GET" else "POST"
                        dbHelper.insertOperation(
                            operator1,
                            operator2,
                            operation ?: "",
                            methodName,
                            result
                        )
                    }
                    result
                } else {
                    "Eroare HTTP: ${response.code}"
                }
            }
        } catch (e: IOException) {
            Log.e(Constants.TAG, "An exception has occurred: ${e.message}")
            "Eroare de rețea: ${e.message}"
        }
    }

    override fun onPostExecute(result: String?) {
        Log.d(Constants.TAG, "Result: '$result'")
        resultTextView.text = result
    }

}