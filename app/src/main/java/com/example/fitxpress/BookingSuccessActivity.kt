package com.example.fitxpress

import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class BookingSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_success)

        val successImage = findViewById<ImageView>(R.id.successImage)
        val backButton = findViewById<ImageButton>(R.id.backButton)

        val scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        successImage.startAnimation(scaleAnim)

        backButton.setOnClickListener {
            finish() // Go back to previous screen
        }
    }
}