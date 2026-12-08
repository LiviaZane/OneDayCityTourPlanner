package com.example.onedaycitytourplanner

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.toBitmap
import com.example.onedaycitytourplanner.ThirdActivity.Companion.selectedAttractions
import com.example.onedaycitytourplanner.ui.Attraction
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.*
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions

class FourthActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fourth)

        // Enable the Up button (back navigation)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize MapView
        mapView = findViewById(R.id.mapView)
        mapView.mapboxMap.loadStyle(Style.MAPBOX_STREETS)

        // Enable location component
        mapView.location.apply {
            enabled = true
            pulsingEnabled = true
        }

        // Get selected attractions list from intent
        val attractionsList = selectedAttractions
        displayAttractionsOnMap(attractionsList)

        // Set a click listener for the Finish button
        val finishButton: Button = findViewById(R.id.finishButton)
        finishButton.setOnClickListener {
            val intent = Intent(this, FifthActivity::class.java)
            startActivity(intent)

        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun displayAttractionsOnMap(attractionsList: List<Attraction>) {
        val annotationApi = mapView.annotations
        val pointAnnotationManager = annotationApi.createPointAnnotationManager()

        // Loop through each selected attraction
        for (attraction in attractionsList) {
            val attractionPoint = Point.fromLngLat(attraction.longitude, attraction.latitude)

            // Create options for the point annotation
            val pointAnnotationOptions = PointAnnotationOptions()
                .withPoint(attractionPoint)
                .withTextField(attraction.attraction)
                .withTextColor("Magenta")
                .withIconImage(getDrawable(R.drawable.red_marker)!!.toBitmap(60, 80))

            // Create the annotation for the attraction
            pointAnnotationManager.create(pointAnnotationOptions)
        }

        // If there are attractions selected, center the camera on the first attraction
        if (attractionsList.isNotEmpty()) {
            var mediaLatitude = 0.0
            var mediaLongitude = 0.0
            val attractionsNo = attractionsList.size
            for(i in 0..< attractionsNo){
                mediaLatitude += attractionsList[i].latitude
                mediaLongitude += attractionsList[i].longitude
            }
            mediaLatitude /= attractionsNo
            mediaLongitude /= attractionsNo
            val mediaPoint = Point.fromLngLat(mediaLongitude, mediaLatitude)
            mapView.mapboxMap.setCamera(
                CameraOptions.Builder()
                    .center(mediaPoint)
                    .zoom(11.0)
                    .build()
            )
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        // Back button behavior
        return true
    }
}