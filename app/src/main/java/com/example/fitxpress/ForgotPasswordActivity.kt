package com.example.fitxpress

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var btnNext: Button
    private lateinit var inputContainer: LinearLayout

    private lateinit var layoutSms: LinearLayout
    private lateinit var layoutEmail: LinearLayout

    // Views for the dynamic input fields
    private lateinit var tilResetInputEmail: TextInputLayout
    private lateinit var etResetInputEmail: TextInputEditText
    private lateinit var tilResetInputPhone: TextInputLayout
    private lateinit var firebaseAuth: FirebaseAuth

    private enum class ResetMode { NONE, EMAIL, SMS }

    private var currentResetMode = ResetMode.NONE

    companion object {
        private const val TAG = "ForgotPasswordActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)
        Log.d(TAG, "onCreate: Activity created")

        firebaseAuth = FirebaseAuth.getInstance()

        initializeViews()
        setupClickListeners()

        inputContainer.visibility = View.GONE
        Log.d(
            TAG,
            "onCreate: Email input field should be visible by default in your current setup."
        )

    }

    private fun initializeViews() {
        Log.d(TAG, "initializeViews: Initializing UI elements")
        btnBack = findViewById(R.id.btnBack)
        btnNext = findViewById(R.id.btnNext)

        // Initialize the new input fields
        tilResetInputEmail = findViewById(R.id.tilResetInputEmail)
        etResetInputEmail = findViewById(R.id.etResetInputEmail)
        inputContainer = findViewById(R.id.inputContainer)
        tilResetInputPhone = findViewById(R.id.tilResetInputPhone)

        layoutSms = findViewById(R.id.layoutSms)
        layoutEmail = findViewById(R.id.layoutemail)

        Log.d(TAG, "initializeViews: UI elements initialized")

    }

    private fun setupClickListeners() {

        layoutEmail.setOnClickListener {
            Log.d(TAG, "layoutEmail: Clicked")
            currentResetMode = ResetMode.EMAIL
            inputContainer.visibility = View.VISIBLE
            tilResetInputEmail.visibility = View.VISIBLE
            tilResetInputPhone.visibility = View.GONE
            etResetInputEmail.text = null // Clear any previous input
            etResetInputEmail.error = null // Clear any previous error

            // Optional: Hide selection layouts after choosing one
            // layoutSms.visibility = View.GONE
            // layoutEmail.visibility = View.GONE
            Log.d(TAG, "layoutEmail: Email input section now visible.")
        }

        layoutSms.setOnClickListener {
            Log.d(TAG, "layoutSms: Clicked")
            currentResetMode = ResetMode.SMS
            inputContainer.visibility = View.VISIBLE
            tilResetInputEmail.visibility = View.GONE
            tilResetInputPhone.visibility = View.VISIBLE
            // etResetInputPhone.text = null // Clear
            // etResetInputPhone.error = null // Clear

            // Optional: Hide selection layouts
            // layoutSms.visibility = View.GONE
            // layoutEmail.visibility = View.GONE
            Log.d(TAG, "layoutSms: SMS input section now visible.")
            // You'll need to implement logic for phone input if you use this
            Toast.makeText(this, "SMS reset not fully implemented yet.", Toast.LENGTH_SHORT).show()
        }
        btnNext.setOnClickListener {
            Log.d(TAG, "btnNext: Clicked")
            when (currentResetMode) {
                ResetMode.EMAIL -> {
                    val email = etResetInputEmail.text.toString().trim()
                    Log.d(TAG, "btnNext: Email entered for reset: '$email'")

                    if (!isValidEmail(email)) { // Validation
                        etResetInputEmail.error = "Enter a valid email address"
                        Toast.makeText(this, "Please enter a valid registered email.", Toast.LENGTH_SHORT).show()
                        Log.w(TAG, "btnNext: Invalid email format: '$email'")
                        return@setOnClickListener
                    }
                    etResetInputEmail.error = null // Clear error if valid
                    Log.d(TAG, "btnNext: Email format is valid. Calling sendFirebasePasswordResetEmail for: '$email'")
                    sendFirebasePasswordResetEmail(email)
                }
                ResetMode.SMS -> {
                    // val phone = etResetInputPhone.text.toString().trim()
                    // Implement phone validation and reset logic here
                    Log.d(TAG, "btnNext: SMS mode selected, but reset logic not implemented.")
                    Toast.makeText(this, "SMS reset not implemented yet.", Toast.LENGTH_SHORT).show()
                }
                ResetMode.NONE -> {
                    Log.d(TAG, "btnNext: No reset method selected.")
                    Toast.makeText(this, "Please select a reset method (Email or SMS) first.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        Log.d(TAG, "setupClickListeners: Click listeners set up")
    }


    private fun isValidEmail(email: String): Boolean {
        if (email.isEmpty()) {
            // Handled by the check below, but good to be explicit if needed elsewhere
            return false
        }
        // Patterns.EMAIL_ADDRESS is a good general-purpose validator.
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }


    private fun sendFirebasePasswordResetEmail(email: String) {
        Log.d(TAG, "sendFirebasePasswordResetEmail: Attempting to send reset link to: '$email'")
        btnNext.isEnabled = false // Disable button during the call
        Toast.makeText(this, "Sending password reset link to $email...", Toast.LENGTH_SHORT).show()

        firebaseAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                btnNext.isEnabled = true // Re-enable button
                if (task.isSuccessful) {
                    Log.d(TAG, "sendFirebasePasswordResetEmail: SUCCESS - Password reset email sent to '$email'")
                    Toast.makeText(
                        this,
                        "Password reset email sent. Please check your inbox (and spam folder).",
                        Toast.LENGTH_LONG
                    ).show()
                    Log.d(TAG, "sendFirebasePasswordResetEmail: Finishing ForgotPasswordActivity.")
                    finish() // << --- THIS IS CORRECT. The activity closes. User handles reset via email.
                } else {
                    Log.w(TAG, "sendFirebasePasswordResetEmail: FAILURE - Failed to send email to '$email'", task.exception)
                    Toast.makeText(
                        this,
                        "Failed to send password reset email. Error: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

    }
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Activity destroyed")
    }

}