
package com.example.fitxpress
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fitxpress.DataClasses.UserProfile // <--- ADD THIS IMPORT
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.ktx.Firebase
import io.michaelrocks.libphonenumber.android.NumberParseException
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil
import io.michaelrocks.libphonenumber.android.Phonenumber

class SignupActivity : AppCompatActivity() {
    private lateinit var editTextFName: EditText
    private lateinit var editTextLName: EditText
    private lateinit var editTextEmail: EditText
    private lateinit var editTextMobile: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var btnSignup: Button
    private lateinit var loginTab: TextView
    private lateinit var signupProgressBar: ProgressBar

    private var phoneUtil: PhoneNumberUtil? = null

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    private val redirectHandler = Handler(Looper.getMainLooper())
    private var redirectRunnable: Runnable? = null

    companion object {
        private const val TAG = "SignupActivity"
        private const val DEFAULT_COUNTRY_ISO = "LK"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        try {
            phoneUtil = PhoneNumberUtil.createInstance(this)
        } catch (e: Exception) {
            // This can happen if the metadata fails to load, though rare with the library.
            Log.e(TAG, "Failed to initialize PhoneNumberUtil", e)
            Toast.makeText(
                this,
                "Error initializing phone services. Please try again later.",
                Toast.LENGTH_LONG
            ).show()
            // You might want to disable phone input or the signup button if this fails.
        }

            // Initialize Firebase Auth and Database
        auth = Firebase.auth
        database = FirebaseDatabase.getInstance() // Get default instance

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        loginTab = findViewById(R.id.loginTab)
        editTextFName = findViewById(R.id.editTextFName)
        editTextLName = findViewById(R.id.editTextLName)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextMobile = findViewById(R.id.editTextMobile)
        editTextPassword = findViewById(R.id.editTextPassword)
        btnSignup = findViewById(R.id.btnSignup)
        signupProgressBar = findViewById(R.id.signupProgressBar)
    }

    private fun setupClickListeners() {
        loginTab.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Finish SignupActivity so user can't go back
        }

        btnSignup.setOnClickListener {
            handleSignup()
        }
    }

    private fun handleSignup() {
        val firstName = editTextFName.text.toString().trim()
        val lastName = editTextLName.text.toString().trim()
        val email = editTextEmail.text.toString().trim()
        val rawmobile = editTextMobile.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        // --- Reset previous errors ---
        editTextFName.error = null
        editTextLName.error = null
        editTextEmail.error = null
        editTextMobile.error = null
        editTextPassword.error = null

        var isValid = true
        var formattedMobile: String? = null

        if (TextUtils.isEmpty(firstName)) {
            editTextFName.error = "First name is required"
            if (isValid) editTextFName.requestFocus()
            isValid = false
        }
        if (TextUtils.isEmpty(lastName)) {
            editTextLName.error = "Last name is required"
            if (isValid) editTextLName.requestFocus()
            isValid = false
        }
        if (TextUtils.isEmpty(email)) {
            editTextEmail.error = "Email is required"
            if (isValid) editTextEmail.requestFocus()
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.error = "Enter a valid email"
            if (isValid) editTextEmail.requestFocus()
            isValid = false
        }

        if (phoneUtil == null) { // Check if phoneUtil failed to initialize
            Toast.makeText(this, "Phone validation service is unavailable. Cannot proceed.",
                Toast.LENGTH_LONG
            ).show()
            isValid = false
        } else if (TextUtils.isEmpty(rawmobile)) {
            // Mobile number is optional in your current logic.
            // If it becomes mandatory, change this:
            // editTextMobile.error = "Mobile number is required"
            // if (isValid) editTextMobile.requestFocus()
            // isValid = false
        } else {
            try {
                // Attempt to parse the number.
                // DEFAULT_COUNTRY_ISO is used if the number isn't in full E.164 format (e.g., missing '+').
                val phoneNumberProto: Phonenumber.PhoneNumber =
                    phoneUtil!!.parse(rawmobile, DEFAULT_COUNTRY_ISO)

                if (phoneUtil!!.isValidNumber(phoneNumberProto)) {
                    // Get the number in E.164 format (e.g., +94761234567)
                    formattedMobile =
                        phoneUtil!!.format(phoneNumberProto, PhoneNumberUtil.PhoneNumberFormat.E164)
                    Log.d(TAG, "Valid phone number: $rawmobile, formatted as: $formattedMobile")
                } else {
                    editTextMobile.error = "Invalid mobile number format."
                    if (isValid) editTextMobile.requestFocus()
                    isValid = false
                }
            }catch (e: NumberParseException) { // This will now be recognized
                Log.w(TAG, "NumberParseException for '$rawmobile': ${e.message}") // USE rawmobile
                var errorMessage = "Invalid mobile number. "
                errorMessage += when (e.errorType) {
                    NumberParseException.ErrorType.INVALID_COUNTRY_CODE -> "Missing or invalid country code."
                    NumberParseException.ErrorType.NOT_A_NUMBER -> "Not a valid number."
                    NumberParseException.ErrorType.TOO_SHORT_AFTER_IDD -> "Number is too short."
                    NumberParseException.ErrorType.TOO_SHORT_NSN -> "Number is too short."
                    NumberParseException.ErrorType.TOO_LONG -> "Number is too long."
                    else -> "Please check the format (e.g., +94761234567)."
                }
                editTextMobile.error = errorMessage
                if (isValid) editTextMobile.requestFocus()
                isValid = false
            }
        }


        if (TextUtils.isEmpty(password)) {
            editTextPassword.error = "Password is required"
            if (isValid) editTextPassword.requestFocus()
            isValid = false
        } else if (password.length < 8) { // Firebase default minimum is 6, but 8 is a good practice
            editTextPassword.error = "Password must be at least 8 characters"
            if (isValid) editTextPassword.requestFocus()
            isValid = false
        }

        if (!isValid) {
            return // Stop if client-side validation fails
        }

        // --- Show ProgressBar and disable button ---
        setLoadingState(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "createUserWithEmail:success")
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        saveAdditionalUserInfo(firebaseUser, firstName, lastName,formattedMobile?: rawmobile)
                    } else {
                        // This case should ideally not happen if task was successful
                        setLoadingState(false)
                        Toast.makeText(baseContext, "Authentication successful but failed to get user ID.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    setLoadingState(false)
                    Log.w(TAG, "createUserWithEmail:failure", task.exception)
                    try {
                        throw task.exception!!
                    } catch (e: FirebaseAuthUserCollisionException) {
                        editTextEmail.error = "This email address is already registered."
                        editTextEmail.requestFocus()
                    } catch (e: Exception) {
                        Toast.makeText(
                            baseContext, "Authentication failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
    }

    private fun saveAdditionalUserInfo(firebaseUser: FirebaseUser, firstName: String, lastName: String, mobileToSave: String) {
        val userId = firebaseUser.uid
        // It's good practice to use the email from the FirebaseUser object,
        // as it's the one verified/stored by Firebase Auth.
        val userEmail = firebaseUser.email

        // Now UserProfile is imported, so this line will work correctly.
        val userProfile = UserProfile(firstName, lastName, userEmail, mobileToSave)

        database.getReference("users").child(userId).setValue(userProfile)
            .addOnCompleteListener { dbTask ->
                setLoadingState(false) // Hide progress bar after DB operation
                if (dbTask.isSuccessful) {
                    Toast.makeText(this@SignupActivity, "Successfully Registered!", Toast.LENGTH_LONG).show()

                    // Optional: Send email verification
                    firebaseUser.sendEmailVerification()
                        .addOnCompleteListener { verificationTask ->
                            if (verificationTask.isSuccessful) {
                                Log.d(TAG, "Email verification sent.")
                            } else {
                                Log.e(TAG, "sendEmailVerification failed", verificationTask.exception)
                            }
                        }

                    // Redirect to LoginActivity after a short delay
                    redirectRunnable = Runnable {
                        val intent = Intent(this@SignupActivity, LoginActivity::class.java)
                        // Clear back stack and start LoginActivity as new task
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish() // Finish SignupActivity
                    }
                    redirectHandler.postDelayed(redirectRunnable!!, 1500) // 1.5 seconds delay
                } else {
                    // Failed to save additional info.
                    Log.w(TAG, "saveAdditionalUserInfo:failure", dbTask.exception)
                    Toast.makeText(
                        this@SignupActivity,
                        "Registration successful, but failed to save user details: ${dbTask.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    // Consider signing out the user here if DB save fails to prevent an inconsistent state.
                    // auth.signOut()
                }
            }
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            signupProgressBar.visibility = View.VISIBLE
            btnSignup.isEnabled = false
            btnSignup.alpha = 0.5f
        } else {
            signupProgressBar.visibility = View.GONE
            btnSignup.isEnabled = true
            btnSignup.alpha = 1.0f
        }
    }

    private fun isValidMobileFormat(mobile: String): Boolean {
        // Basic 10-digit mobile number validation. Adjust regex as needed for your region.
        return mobile.matches(Regex("^\\d{10}$"))
    }

    override fun onDestroy() {
        super.onDestroy()
        // Remove any pending runnables to prevent memory leaks if activity is destroyed
        redirectRunnable?.let { redirectHandler.removeCallbacks(it) }
    }
}

