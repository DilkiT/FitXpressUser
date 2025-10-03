package com.example.fitxpress
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.auth
import com.google.firebase.auth.ktx.auth

class LoginActivity : AppCompatActivity() {

    private lateinit var signupTab: TextView
    private lateinit var editTextEmail: TextInputEditText
    private lateinit var editTextPassword: TextInputEditText
    private lateinit var textForgotPassword: TextView
    private lateinit var btnLogin: Button
    private lateinit var googleLogin: ImageView
    private lateinit var facebookLogin: ImageView
    private lateinit var loginProgressBar: ProgressBar

    private lateinit var auth: FirebaseAuth

    companion object {
        private const val TAG = "LoginActivity" // For logging
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = Firebase.auth

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        signupTab = findViewById(R.id.signupTab)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        textForgotPassword = findViewById(R.id.textForgotPassword)
        btnLogin = findViewById(R.id.btnLogin)
        googleLogin = findViewById(R.id.googleLogin)
        facebookLogin = findViewById(R.id.facebookLogin)
        loginProgressBar = findViewById(R.id.loginProgressBar)
    }

    private fun setupClickListeners() {
        signupTab.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
             handleLogin()
        }

        textForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot Password", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ForgotPasswordActivity::class.java) // Changed to ForgotPasswordActivity for clarity
            startActivity(intent)
        }

        googleLogin.setOnClickListener {
            Toast.makeText(this, "Google Login", Toast.LENGTH_SHORT).show()
        }

        facebookLogin.setOnClickListener {
            Toast.makeText(this, "Facebook Login", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            loginProgressBar.visibility = View.VISIBLE
            btnLogin.isEnabled = false
            btnLogin.alpha = 0.5f // Visual cue for disabled state
        } else {
            loginProgressBar.visibility = View.GONE
            btnLogin.isEnabled = true
            btnLogin.alpha = 1.0f
        }
    }

    private fun handleLogin() {
        val emailString = editTextEmail.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        editTextEmail.error = null
        editTextPassword.error = null

        var isValid = true

        if (TextUtils.isEmpty(emailString)) {
            editTextEmail.error = "Email address is required"
            if (isValid) editTextEmail.requestFocus()
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailString)
                .matches()
        ) { // Email format validation
            editTextEmail.error = "Enter a valid email address"
            if (isValid) editTextEmail.requestFocus()
            isValid = false
        }

        if (TextUtils.isEmpty(password)) {
            editTextPassword.error = "Password is required"
            if (isValid) editTextPassword.requestFocus()
            isValid = false
        }

        if (!isValid) {
            return // Stop if client-side validation fails
        }
        setLoadingState(true) // Show progress bar
        auth.signInWithEmailAndPassword(emailString, password)
            .addOnCompleteListener(this) { task ->
                setLoadingState(false) // Hide progress bar
                if (task.isSuccessful) {
                    // Sign in success
                    Log.d(TAG, "signInWithEmail:success")
                    val user = auth.currentUser
                    Toast.makeText(baseContext, "Login Successful.", Toast.LENGTH_SHORT).show()

                    // Navigate to MainActivity
                    val mainIntent = Intent(this, MainActivity::class.java)
                    // Clear the activity stack, so pressing "back" from MainActivity
                    // won't go to LoginActivity.
                    mainIntent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(mainIntent)
                    finish() // Finish LoginActivity
                } else {
                    // If sign in fails, display a message to the user.
                    Log.w(TAG, "signInWithEmail:failure", task.exception)
                    try {
                        throw task.exception!!
                    } catch (e: FirebaseAuthInvalidUserException) {
                        editTextEmail.error = "No account found with this email."
                        editTextEmail.requestFocus()
                    } catch (e: FirebaseAuthInvalidCredentialsException) {
                        editTextPassword.error = "Incorrect password."
                        editTextPassword.requestFocus()
                    } catch (e: Exception) {
                        Toast.makeText(
                            baseContext,
                            "Authentication failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
    }
    }

