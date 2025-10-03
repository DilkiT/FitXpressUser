package com.example.fitxpress

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var btnNext: Button
    private lateinit var editTextPassword1: EditText
    private lateinit var togglepassword1: ImageButton
    private lateinit var editTextPassword2: EditText
    private lateinit var togglepassword2: ImageButton

    private var isPassword1Visible = false
    private var isPassword2Visible = false



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        initializeViews()
        setupClickListeners()

    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        btnNext = findViewById(R.id.btnNext)
        editTextPassword1 = findViewById(R.id.editTextPassword1)
        togglepassword1 = findViewById(R.id.togglepassword1)
        editTextPassword2 = findViewById(R.id.editTextPassword2)
        togglepassword2 = findViewById(R.id.togglepassword2)


        // Set initial state: Passwords hidden, icon is the slashed eye
        editTextPassword1.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        togglepassword1.setImageResource(R.drawable.eyevissible) // Slashed eye icon

        editTextPassword2.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        togglepassword2.setImageResource(R.drawable.eyevissible) // Slashed eye icon
    }

    private fun setupClickListeners() {

        // Back Button: Navigate to VerificationActivity
        btnBack.setOnClickListener {
            // Option 1: Simply finish this activity.
            // Preferred if VerificationActivity is guaranteed to be the previous one.
            finish()

            // Option 2: Explicitly start VerificationActivity.
            // val intent = Intent(this, VerificationActivity::class.java)
            // intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            // startActivity(intent)
            // finish()
        }

        // "Finish" Button (btnNext): "Reset" password and navigate to LoginActivity
        btnNext.setOnClickListener {
            val password = editTextPassword1.text.toString().trim()
            val confirmPassword = editTextPassword2.text.toString().trim()

            if (validatePasswords(password, confirmPassword)) {
                // --- TODO: Implement actual password reset logic here ---
                // For example, using Firebase Auth:
                // if (oobCode != null) { // oobCode from email link/previous step
                //     FirebaseAuth.getInstance().confirmPasswordReset(oobCode, password)
                //         .addOnCompleteListener { task ->
                //             if (task.isSuccessful) {
                //                 Toast.makeText(this, "Password Reset Successfully!", Toast.LENGTH_LONG).show()
                //                 navigateToLogin()
                //             } else {
                //                 Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                //             }
                //         }
                // } else {
                //    Toast.makeText(this, "Error: Reset code missing.", Toast.LENGTH_LONG).show()
                // }

                // For now, mock success and navigate
                Toast.makeText(this, "Password Reset Successfully (Mock)!", Toast.LENGTH_LONG).show()
                navigateToLogin()
            }
            // Error messages are handled by validatePasswords by setting errors on EditTexts
        }
        // Toggle Password Visibility for the first password field
        togglepassword1.setOnClickListener {
            isPassword1Visible = !isPassword1Visible
            togglePasswordVisibility(editTextPassword1, togglepassword1, isPassword1Visible)
        }

        // Toggle Password Visibility for the second password field
        togglepassword2.setOnClickListener {
            isPassword2Visible = !isPassword2Visible
            togglePasswordVisibility(editTextPassword2, togglepassword2, isPassword2Visible)
        }
    }
    private fun validatePasswords(password: String, confirmPassword: String): Boolean {
        editTextPassword1.error = null // Clear previous errors
        editTextPassword2.error = null

        if (password.isEmpty()) {
            editTextPassword1.error = "Password cannot be empty"
            editTextPassword1.requestFocus()
            return false
        }
        if (password.length < 8) { // Example: Minimum length
            editTextPassword1.error = "Password must be at least 8 characters"
            editTextPassword1.requestFocus()
            return false
        }
        if (confirmPassword.isEmpty()) {
            editTextPassword2.error = "Confirm password cannot be empty"
            editTextPassword2.requestFocus()
            return false
        }
        if (password != confirmPassword) {
            editTextPassword2.error = "Passwords do not match"
            editTextPassword2.requestFocus()
            return false
        }
        return true
    }

    private fun togglePasswordVisibility(editText: EditText, toggleButton: ImageButton, isVisible: Boolean) {
        if (isVisible) {
            // Show password
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            toggleButton.setImageResource(R.drawable.eyevector) // Change to a "visible" icon
        } else {
            // Hide password
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            toggleButton.setImageResource(R.drawable.eyevissible) // Change back to the "hidden" icon
        }
        editText.setSelection(editText.text.length) // Keep cursor at the end
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // Clear the task and start a new one for LoginActivity,
        // so the user cannot go back to the password reset flow.
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish() // Finish ResetPasswordActivity
    }

}