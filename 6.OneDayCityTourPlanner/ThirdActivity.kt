package com.example.onedaycitytourplanner

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.onedaycitytourplanner.SecondActivity.Companion.myDataList
import com.example.onedaycitytourplanner.SecondActivity.Companion.selectedCity
import com.example.onedaycitytourplanner.ui.Attraction
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ThirdActivity : AppCompatActivity() {
    private lateinit var attractionDetails: List<MyData>
    private lateinit var chatEditText: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var adapter: MyAdapter

    companion object {
        var list = ArrayList<Attraction>()
        val selectedAttractions = mutableListOf<Attraction>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable the Up button (back navigation)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val attrOrder = intent.getStringExtra("attractionsOrder").toString()

        attractionDetails = if (attrOrder.contains("most_visited")) {
            setContentView(R.layout.activity_third)
            myDataList.filter { it.city == selectedCity }.sortedByDescending { it.attraction_reviews_no }
        } else {
            setContentView(R.layout.activity_third2)
            myDataList.filter { it.city == selectedCity }.sortedByDescending { it.reviews_score }
        }

        if (list.isNotEmpty()) {
            list.clear()
        }

        for (i in 0..9) {
            val attraction = Attraction(
                attractionDetails[i].attraction,
                attractionDetails[i].attraction_type,
                attractionDetails[i].attraction_reviews_no,
                attractionDetails[i].reviews_score,
                attractionDetails[i].latitude,
                attractionDetails[i].longitude,
                true
            )
            list.add(attraction)
        }
        for (i in 10 until attractionDetails.size) {
            val attraction = Attraction(
                attractionDetails[i].attraction,
                attractionDetails[i].attraction_type,
                attractionDetails[i].attraction_reviews_no,
                attractionDetails[i].reviews_score,
                attractionDetails[i].latitude,
                attractionDetails[i].longitude,
                false
            )
            list.add(attraction)
        }

        val rv: RecyclerView = findViewById(R.id.rv)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = MyAdapter()
        rv.adapter = adapter

        // Setup the Next button and its click listener
        val nextButton: Button = findViewById(R.id.nextButton)
        nextButton.setOnClickListener {
            // Get the selected attractions, before delete if any
            if (selectedAttractions.isNotEmpty()) {
                selectedAttractions.clear()
            }
            for (i in list.indices) {
                val item = Attraction(
                    list[i].attraction,
                    list[i].attraction_type,
                    attractionDetails[i].attraction_reviews_no,
                    attractionDetails[i].reviews_score,
                    list[i].latitude,
                    list[i].longitude,
                    list[i].isChecked
                )
                if (item.isChecked) {
                    selectedAttractions.add(item)
                }
            }

            if (selectedAttractions.isNotEmpty()) {
                // Start FourthActivity and pass the selected attractions
                val intent = Intent(this@ThirdActivity, FourthActivity::class.java)
                //intent.putParcelableArrayListExtra("selectedAttractions", ArrayList(selectedAttractions))
                startActivity(intent)
            } else {
                Toast.makeText(this@ThirdActivity, "Select at least one attraction", Toast.LENGTH_SHORT).show()
            }
        }

        // Initialize chat EditText and send button
        chatEditText = findViewById(R.id.chatEditText)
        sendButton = findViewById(R.id.sendButton)

        sendButton.setOnClickListener {
            val message = chatEditText.text.toString().trim()
            if (message.isEmpty()) {
                Toast.makeText(this@ThirdActivity, "Type something, please!", Toast.LENGTH_SHORT).show()
            } else {
                sendMessageToChatApi(message)
            }
            chatEditText.setText("")

            // Hide keyboard
            val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(chatEditText.windowToken, 0)
        }
    }

    private fun sendMessageToChatApi(message: String) {
        val apiService = RetrofitChatClient.api
        val call = apiService.getResponse(message)

        call.enqueue(object : Callback<ApiResponse> {
            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                runOnUiThread {
                    Toast.makeText(this@ThirdActivity, "Failed to contact API server", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse != null) {
                        val messageToShow = "${apiResponse.word1} ${apiResponse.word2}"

                        val word1 = apiResponse.word1
                        val word2 = apiResponse.word2

                        when (word1) {
                            "without" -> {
                                // Stergem tot ce este selectat din categoria word2
                                selectedAttractions.removeAll { it.attraction_type.equals(word2, ignoreCase = true) }
                                list.forEach { if (it.attraction_type.equals(word2, ignoreCase = true)) it.isChecked = false }
                            }
                            "only" -> {
                                // Stergem tot ce este selectat și rebifam doar ce este din categoria word2
                                selectedAttractions.clear()
                                list.forEach {
                                    it.isChecked = it.attraction_type.equals(word2, ignoreCase = true)
                                    if (it.isChecked) selectedAttractions.add(it)
                                }
                            }
                            "more" -> {
                                // Selectăm încă o atracție din categoria word2
                                val toSelect = list.firstOrNull { it.attraction_type.equals(word2, ignoreCase = true) && !it.isChecked }
                                toSelect?.let {
                                    it.isChecked = true
                                    selectedAttractions.add(it)
                                }
                            }
                            "less" -> {
                                // Deselectăm o atracție din categoria word2
                                val toDeselect = selectedAttractions.firstOrNull { it.attraction_type.equals(word2, ignoreCase = true) }
                                toDeselect?.let {
                                    it.isChecked = false
                                    selectedAttractions.remove(it)
                                    list.find { attr -> attr.attraction == it.attraction }?.isChecked = false
                                }
                            }
                        }

                        // Reîmprospătează adapter-ul după modificări
                        adapter.notifyDataSetChanged()

                        runOnUiThread {
                            Toast.makeText(this@ThirdActivity, messageToShow, Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(this@ThirdActivity, "I don't understand your message", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed() // Back button behavior
        return true
    }
}

data class ApiResponse(val word1: String, val word2: String)
