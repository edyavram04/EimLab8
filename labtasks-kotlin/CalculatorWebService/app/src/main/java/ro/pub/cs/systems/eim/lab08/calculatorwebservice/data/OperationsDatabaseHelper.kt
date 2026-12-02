package ro.pub.cs.systems.eim.lab08.calculatorwebservice.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OperationsDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "calculator_operations.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "operations"

        private const val COL_ID = "id"
        private const val COL_OP1 = "operator1"
        private const val COL_OP2 = "operator2"
        private const val COL_OPERATION = "operation"
        private const val COL_METHOD = "method"
        private const val COL_RESULT = "result"
        private const val COL_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OP1 TEXT,
                $COL_OP2 TEXT,
                $COL_OPERATION TEXT,
                $COL_METHOD TEXT,
                $COL_RESULT TEXT,
                $COL_TIMESTAMP TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertOperation(
        operator1: String,
        operator2: String,
        operation: String,
        method: String,
        result: String
    ) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_OP1, operator1)
            put(COL_OP2, operator2)
            put(COL_OPERATION, operation)
            put(COL_METHOD, method)
            put(COL_RESULT, result)
            put(COL_TIMESTAMP, timestamp)
        }
        writableDatabase.insert(TABLE_NAME, null, values)
    }

    fun logAllOperations() {
        Log.d(Constants.TAG, "========== OPERATIONS HISTORY ==========")
        val cursor = readableDatabase.query(
            TABLE_NAME,
            null, null, null, null, null,
            "$COL_ID DESC"
        )
        cursor.use { c ->
            if (c.count == 0) {
                Log.d(Constants.TAG, "Istoricul este gol.")
                return
            }
            var index = 1
            while (c.moveToNext()) {
                val op1 = c.getString(c.getColumnIndexOrThrow(COL_OP1))
                val op2 = c.getString(c.getColumnIndexOrThrow(COL_OP2))
                val op = c.getString(c.getColumnIndexOrThrow(COL_OPERATION))
                val method = c.getString(c.getColumnIndexOrThrow(COL_METHOD))
                val result = c.getString(c.getColumnIndexOrThrow(COL_RESULT))
                val time = c.getString(c.getColumnIndexOrThrow(COL_TIMESTAMP))

                Log.d(Constants.TAG, "#$index [$time] ($method): $op1 $op $op2 = $result")
                index++
            }
        }
        Log.d(Constants.TAG, "========================================")
    }
}