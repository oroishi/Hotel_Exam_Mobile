package com.example.hotel_exam.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Expense(
    val description: String,
    val amount: Double
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("description", description)
        put("amount", amount)
    }

    companion object {
        fun fromJson(obj: JSONObject): Expense = Expense(
            description = obj.optString("description", ""),
            amount = obj.optDouble("amount", 0.0)
        )
    }
}

data class Trip(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val hotelName: String = "",
    val hotelAddress: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val notes: String = "",
    val expenses: List<Expense> = emptyList()
) {
    val totalExpenses: Double get() = expenses.sumOf { it.amount }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("hotelName", hotelName)
        put("hotelAddress", hotelAddress)
        put("startDate", startDate)
        put("endDate", endDate)
        put("notes", notes)
        val arr = JSONArray()
        expenses.forEach { arr.put(it.toJson()) }
        put("expenses", arr)
    }

    companion object {
        fun fromJson(obj: JSONObject): Trip {
            val expensesArr = obj.optJSONArray("expenses") ?: JSONArray()
            val expenses = mutableListOf<Expense>()
            for (i in 0 until expensesArr.length()) {
                expenses.add(Expense.fromJson(expensesArr.getJSONObject(i)))
            }
            return Trip(
                id = obj.optString("id", UUID.randomUUID().toString()),
                title = obj.optString("title", ""),
                hotelName = obj.optString("hotelName", ""),
                hotelAddress = obj.optString("hotelAddress", ""),
                startDate = obj.optString("startDate", ""),
                endDate = obj.optString("endDate", ""),
                notes = obj.optString("notes", ""),
                expenses = expenses
            )
        }
    }
}
