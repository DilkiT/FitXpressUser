//package com.example.fitxpress
//
//import android.app.TimePickerDialog
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import com.bumptech.glide.Glide
//import com.google.android.material.button.MaterialButton
//import java.util.*
//
//class BookTraineeActivity : AppCompatActivity() {
//
//    private lateinit var trainee: Trainee
//    private lateinit var calendarView: CalendarView
//    private lateinit var selectedDateText: TextView
//    private lateinit var selectedTimeText: TextView
//    private var selectedTime = ""
//    private var selectedDate = ""
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_book_trainee)
//
//        // Get trainee object from intent
//        trainee = intent.getSerializableExtra("trainee") as Trainee
//
//        // Bind views
//        val profileImage = findViewById<ImageView>(R.id.profileImage)
//        val nameText = findViewById<TextView>(R.id.nameText)
//        val specialtyText = findViewById<TextView>(R.id.specialtyText)
//        val experienceText = findViewById<TextView>(R.id.experienceText)
//        val feeText = findViewById<TextView>(R.id.feeText)
//        val availabilityText = findViewById<TextView>(R.id.availabilityText)
//        val checkAvailabilityBtn = findViewById<MaterialButton>(R.id.checkAvailabilityBtn)
//        val callTrainerBtn = findViewById<MaterialButton>(R.id.callTrainerBtn)
//        val confirmBookingBtn = findViewById<MaterialButton>(R.id.confirmBookingBtn)
//        val additionalNotes = findViewById<EditText>(R.id.additionalNotes)
//
//        calendarView = findViewById(R.id.calendarView)
//        selectedDateText = findViewById(R.id.selectedDate)
//        selectedTimeText = findViewById(R.id.selectedTime)
//
//        // Populate trainee info
//        Glide.with(this).load(trainee.imageUrl).into(profileImage)
//        nameText.text = trainee.name
//        specialtyText.text = trainee.specialty
//        experienceText.text = "Experience: ${trainee.experience}"
//        feeText.text = "Fee: ${trainee.fee}"
//
//        // Set calendar date change
//        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
//            selectedDate = "$dayOfMonth/${month + 1}/$year"
//            selectedDateText.text = "Date: $selectedDate"
//        }
//
//        // Set time picker
//        selectedTimeText.setOnClickListener {
//            val c = Calendar.getInstance()
//            val hour = c.get(Calendar.HOUR_OF_DAY)
//            val minute = c.get(Calendar.MINUTE)
//
//            val timePickerDialog = TimePickerDialog(this, { _, h, m ->
//                selectedTime = String.format("%02d:%02d", h, m)
//                selectedTimeText.text = "Time: $selectedTime"
//            }, hour, minute, false)
//
//            timePickerDialog.show()
//        }
//
//        checkAvailabilityBtn.setOnClickListener {
//            availabilityText.text = "Available ✅"
//        }
//
//        callTrainerBtn.setOnClickListener {
//            val phoneIntent = Intent(Intent.ACTION_DIAL)
//            phoneIntent.data = Uri.parse("tel:123456789") // replace with actual phone
//            startActivity(phoneIntent)
//        }
//
//        confirmBookingBtn.setOnClickListener {
//            if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
//                Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show()
//            } else {
//                Toast.makeText(this, "Booking confirmed for $selectedDate at $selectedTime", Toast.LENGTH_LONG).show()
//            }
//        }
//    }
//}


package com.example.fitxpress

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton

class BookTraineeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_trainee)

        // Receive data
        val name = intent.getStringExtra("name")
        val specialty = intent.getStringExtra("specialty")
        val experience = intent.getStringExtra("experience")
        val fee = intent.getStringExtra("fee")
        val imageUrl = intent.getStringExtra("imageUrl")

        // Set data to views
        findViewById<TextView>(R.id.nameText).text = name
        findViewById<TextView>(R.id.specialtyText).text = specialty
        findViewById<TextView>(R.id.experienceText).text = experience
        findViewById<TextView>(R.id.feeText).text = fee
        Glide.with(this).load(imageUrl).into(findViewById(R.id.profileImage))

        // Handle Confirm Booking button
        val confirmBookingBtn = findViewById<MaterialButton>(R.id.confirmBookingBtn)
        confirmBookingBtn.setOnClickListener {
            val intent = Intent(this, BookingSuccessActivity::class.java)
            startActivity(intent)
        }
    }
}