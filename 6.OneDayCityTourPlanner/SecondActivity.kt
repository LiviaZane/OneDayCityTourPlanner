package com.example.onedaycitytourplanner

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SecondActivity : AppCompatActivity() {
    companion object {lateinit var myDataList: ArrayList<MyData>
    lateinit var selectedCity: String}

    private val urlBase = "https://attractions-api-4bmy.onrender.com"
    //private val urlBase = "http://attractionsapi.ignorelist.com:9000"   //home cloud
    //private val urlBase = "http://172.20.10.5:9000" //just for testing...see the IP in cmd with ipconfig

    private val channelId = "tourist_experience_channel"
    private val channelName = "Tourist Experience Channel"
    private val channelDescription = "Notifications for tourist experience"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        // Create the notification channel for Android 8.0 and above
        createNotificationChannel()

        // Set the background image
        findViewById<LinearLayout>(R.id.mainLayout).setBackgroundResource(R.drawable.second_pic)

        // Send the notification when the activity is opened
        sendNotification()

        // Fetch data from the API
        fetchDataFromApi()

        // Find the "Start" button by its ID
        val startButton1: Button = findViewById(R.id.mostVisited)
        val startButton2: Button = findViewById(R.id.mostAppreciated)

        // Set a click listener for the button1
        startButton1.setOnClickListener {
            selectedCity = findViewById<Spinner>(R.id.spinner).selectedItem.toString()
            val intent = Intent(this, ThirdActivity::class.java)
            intent.putExtra("attractionsOrder", "most_visited")
            startActivity(intent)
        }
        startButton2.setOnClickListener {
            selectedCity = findViewById<Spinner>(R.id.spinner).selectedItem.toString()
            val intent = Intent(this, ThirdActivity::class.java)
            intent.putExtra("attractionsOrder", "most_appreciated")
            startActivity(intent)
        }
    }

    private fun fetchDataFromApi() {
        val retrofit = Retrofit.Builder()
            .baseUrl(urlBase)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ApiService::class.java)
        val call = service.fetchData()

        call.enqueue(object : Callback<ArrayList<MyData>> {
            override fun onResponse(call: Call<ArrayList<MyData>>, response: Response<ArrayList<MyData>>) {
                if (response.isSuccessful) {
                    myDataList = response.body()!!
                    setupSpinner()
                } else {
                    showErrorMessage("Request to the server failed.")
                }
            }

            override fun onFailure(call: Call<ArrayList<MyData>>, t: Throwable) {
                showErrorMessage("Request to the server failed.")
            }
        })
    }

    private fun setupSpinner() {
        val cities = myDataList.map { it.city }.distinct()

        val spinner: Spinner = findViewById(R.id.spinner)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    @Suppress("SameParameterValue")
    private fun showErrorMessage(message: String) {
        val rootView = findViewById<LinearLayout>(R.id.mainLayout)
        Snackbar.make(rootView, message, Snackbar.LENGTH_LONG).show()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = channelDescription
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification) // Use a suitable notification icon
            .setContentTitle("Welcome!")
            .setContentText("We are happy to improve your tourist experience")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true) // Clear when tapped
            .build()

        notificationManager.notify(1, notification)  // Unique notification ID
    }
}
