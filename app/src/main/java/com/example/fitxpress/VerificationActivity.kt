package com.example.fitxpress
import android.content.Intent
import java.util.concurrent.TimeUnit
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider


class VerificationActivity : AppCompatActivity() {
    private lateinit var btnBack: ImageButton
    private lateinit var btnNext: Button
    private lateinit var otp1: EditText
    private lateinit var otp2: EditText
    private lateinit var otp3: EditText
    private lateinit var otp4: EditText
    private lateinit var otp5: EditText
    private lateinit var otp6: EditText
    private lateinit var titleText: TextView
    private lateinit var subTitleText: TextView
    private lateinit var progressIndicator: CircularProgressIndicator
    private lateinit var tvResendOtp: TextView

    private lateinit var firebaseAuth: FirebaseAuth

    private var verificationId: String? = null
    private var userIdentifier: String? = null // Email or Phone
    private var resendingToken: PhoneAuthProvider.ForceResendingToken? = null // For SMS resend

    private var otpTimer: CountDownTimer? = null
    private val otpTimeoutMillis = 60000L // 1 minute
    private val otpResendDelayMillis = 30000L // 30 seconds before resend is allowed (example)
    private var canResendOtpAt: Long = 0L

    companion object {
        private const val TAG = "VerificationActivity"
        private const val OTP_LENGTH = 6
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        firebaseAuth = FirebaseAuth.getInstance()

        // Retrieve data from Intent
        verificationId = intent.getStringExtra("VERIFICATION_ID")
        userIdentifier = intent.getStringExtra("USER_IDENTIFIER")
        resendingToken = intent.getParcelableExtra("RESENDING_TOKEN") // If you pass it for resend

        if (userIdentifier == null || verificationId == null) {
            Toast.makeText(this, "Error: Missing verification data.", Toast.LENGTH_LONG).show()
            Log.e(TAG, "VerificationType or UserIdentifier is null. Finishing activity.")
            finish()
            return
        }
        initializeViews()
        setupOtpInputListeners()
        setupClickListeners()
        startOtpTimer()
        Log.d(TAG, "SMS Verification for Phone: $userIdentifier, Verification ID: $verificationId")



    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        btnNext = findViewById(R.id.btnNext)
        otp1 = findViewById(R.id.otp1)
        otp2 = findViewById(R.id.otp2)
        otp3 = findViewById(R.id.otp3)
        otp4 = findViewById(R.id.otp4)
        otp5 = findViewById(R.id.otp5)
        otp6 = findViewById(R.id.otp6)
        titleText = findViewById(R.id.titleForgot)
        subTitleText = findViewById(R.id.subTitleForgot)
        progressIndicator = findViewById(R.id.progress_circular)
        tvResendOtp = findViewById(R.id.tvResendOtp)

        titleText.text = "Enter $OTP_LENGTH - digit \nVerification Code"
    }

    private fun startOtpTimer() {
        tvResendOtp.isVisible = false // Hide resend initially
        btnNext.isEnabled = true
        otpTimer?.cancel() // Cancel any existing timer
        subTitleText.text = "Code expires in: 01:00" // Initial display
        otpTimer = object : CountDownTimer(otpTimeoutMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = java.util.concurrent.TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = java.util.concurrent.TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) -
                        java.util.concurrent.TimeUnit.MINUTES.toSeconds(minutes)
                subTitleText.text = String.format("Code expires in: %02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                subTitleText.text = "Code expired. Please resend."
                // Optionally disable the "Next" button or OTP fields
                btnNext.isEnabled = false
                tvResendOtp.isVisible = true // Show resend option
                canResendOtpAt = 0L
                // TODO: Add a resend button/logic here
                Toast.makeText(
                    this@VerificationActivity,
                    "OTP has expired. Please request a new one.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.start()
        canResendOtpAt = System.currentTimeMillis() + otpResendDelayMillis
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnNext.setOnClickListener {
            val enteredOTP = getAllOtp()
            if (validateOTP(enteredOTP)) {
                showLoading(true)
                // Only SMS path now
                Log.d(TAG, "Verifying SMS OTP: $enteredOTP for $userIdentifier with verificationId: $verificationId")
                if (verificationId != null) {
                    val credential = PhoneAuthProvider.getCredential(verificationId!!, enteredOTP)
                    signInWithPhoneAuthCredential(credential)
                } else {
                    showLoading(false)
                    Toast.makeText(this, "SMS Verification ID is missing internally.", Toast.LENGTH_SHORT).show()
                    Log.e(TAG, "Attempted to verify SMS OTP but verificationId is null (should not happen if initial check passed).")
                    tvResendOtp.isVisible = true
                }
            } else {
                Toast.makeText(this, "Please enter a valid $OTP_LENGTH-digit OTP.", Toast.LENGTH_SHORT).show()
                otp1.error = "Invalid"
                otp1.requestFocus()
            }
        }


        tvResendOtp.setOnClickListener {
            if (System.currentTimeMillis() < canResendOtpAt) {
                val remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(canResendOtpAt - System.currentTimeMillis())
                Toast.makeText(this, "Please wait $remainingSeconds seconds to resend.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            resendSmsOtp()
        }
    }

    private fun resendSmsOtp() {
        showLoading(true)
        tvResendOtp.isVisible = false // Hide while attempting to resend

        if (userIdentifier != null && resendingToken != null) { // userIdentifier is phone number
            Log.d(TAG, "Resending SMS OTP to: $userIdentifier")
            PhoneAuthProvider.verifyPhoneNumber(
                PhoneAuthOptions.newBuilder(firebaseAuth)
                    .setPhoneNumber(userIdentifier!!)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(this)
                    .setForceResendingToken(resendingToken!!) // Use the stored token
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            showLoading(false)
                            Log.d(TAG, "Resend SMS onVerificationCompleted. Credential: $credential")
                            // signInWithPhoneAuthCredential(credential) // Optional: auto sign-in on resend auto-retrieval
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
                            showLoading(false)
                            tvResendOtp.isVisible = true
                            Log.w(TAG, "Resend SMS onVerificationFailed", e)
                            Toast.makeText(applicationContext, "Resend failed: ${e.message}", Toast.LENGTH_LONG).show()
                        }

                        override fun onCodeSent(
                            newVerificationId: String,
                            newToken: PhoneAuthProvider.ForceResendingToken
                        ) {
                            showLoading(false)
                            Log.d(TAG, "Resend SMS OTP sent. New VerificationId: $newVerificationId")
                            Toast.makeText(this@VerificationActivity, "New OTP Sent.", Toast.LENGTH_SHORT).show()
                            verificationId = newVerificationId // IMPORTANT
                            resendingToken = newToken          // IMPORTANT
                            startOtpTimer()                    // Restart timer
                        }
                    })
                    .build()
            )
        } else {
            showLoading(false)
            tvResendOtp.isVisible = true
            var errorMsg = "Cannot resend SMS: "
            if (userIdentifier == null) errorMsg += "Phone number missing. "
            if (resendingToken == null) errorMsg += "Resend token missing."
            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            Log.e(TAG, "Resend SMS OTP failed: userIdentifier=$userIdentifier, resendingToken=$resendingToken")
        }
    }



    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Log.d(TAG, "SMS OTP verification successful for: $userIdentifier (Phone)")
                    Toast.makeText(this, "Phone OTP Verified.", Toast.LENGTH_SHORT).show()
                    // Navigate to ResetPasswordActivity, which will now expect
                    // "USER_IDENTIFIER" (phone number) and "VERIFICATION_TYPE" ("SMS")
                    navigateToResetPassword() // Call without arguments
                } else {
                    Log.w(TAG, "SMS OTP verification failed for: $userIdentifier", task.exception)
                    Toast.makeText(this, "OTP Verification Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    clearOtpFields()
                    otp1.requestFocus()
                    otp1.error = "Incorrect OTP"
                    tvResendOtp.isVisible = true
                }
            }
    }


    private fun navigateToResetPassword() {
        otpTimer?.cancel()
        val intent = Intent(this, ResetPasswordActivity::class.java)
        intent.putExtra("USER_IDENTIFIER", userIdentifier)
        intent.putExtra("VERIFICATION_TYPE", "SMS")
        startActivity(intent)
        finishAffinity()
    }


    private fun validateOTP(otp: String): Boolean {
        return otp.length == OTP_LENGTH && otp.all { it.isDigit() }
    }

    private fun clearOtpFields() { // ADDED HELPER
        otp1.text.clear()
        otp2.text.clear()
        otp3.text.clear()
        otp4.text.clear()
        otp5.text.clear()
        otp6.text.clear()
    }

    private fun setupOtpInputListeners() {
        otp1.addTextChangedListener(GenericTextWatcher(otp1, otp2))
        otp2.addTextChangedListener(GenericTextWatcher(otp2, otp3))
        otp3.addTextChangedListener(GenericTextWatcher(otp3, otp4))
        otp4.addTextChangedListener(GenericTextWatcher(otp4, otp5)) // MODIFIED
        otp5.addTextChangedListener(GenericTextWatcher(otp5, otp6)) // ADDED
        otp6.addTextChangedListener(GenericTextWatcher(otp6, null, true))

        otp2.setOnKeyListener(GenericKeyEvent(otp2, otp1))
        otp3.setOnKeyListener(GenericKeyEvent(otp3, otp2))
        otp4.setOnKeyListener(GenericKeyEvent(otp4, otp3))
        otp5.setOnKeyListener(GenericKeyEvent(otp5, otp4)) // ADDED
        otp6.setOnKeyListener(GenericKeyEvent(otp6, otp5))
    }

    inner class GenericTextWatcher(
        private val currentView: EditText,
        private val nextView: EditText?,
        private val isLastOtpField: Boolean = false
    ) : TextWatcher {
        override fun afterTextChanged(editable: Editable) {
            val text = editable.toString()
            if (text.length == 1 && nextView != null) {
                nextView.requestFocus()
            } else if (text.length == 1 && isLastOtpField) {

                    if (getAllOtp().length == OTP_LENGTH) {
                        // All OTP fields filled, automatically click "Next" or verify
                        btnNext.performClick() // Or directly call verification logic
                    }
                }

        }
        override fun beforeTextChanged(arg0: CharSequence, arg1: Int, arg2: Int, arg3: Int) {}
        override fun onTextChanged(S: CharSequence, arg1: Int, arg2: Int, arg3: Int) {}
    }

    inner class GenericKeyEvent(private val currentView: EditText, private val previousView: EditText?) :
        View.OnKeyListener {
        override fun onKey(v: View?, keyCode: Int, event: KeyEvent?): Boolean {
            if (event?.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentView.text.isEmpty() && previousView != null) {
                previousView.text = null // Clear previous
                previousView.requestFocus()
                return true
            }
            return false
        }
    }

    private fun getAllOtp(): String { // ADDED HELPER
        return otp1.text.toString() +
                otp2.text.toString() +
                otp3.text.toString() +
                otp4.text.toString() +
                otp5.text.toString() +
                otp6.text.toString()
    }


    private fun showLoading(isLoading: Boolean) {
        progressIndicator.isVisible = isLoading
        btnNext.isEnabled = !isLoading // Disable button while loading
        val enableOtpFields = !isLoading
        otp1.isEnabled = !isLoading
        otp2.isEnabled = !isLoading
        otp3.isEnabled = !isLoading
        otp4.isEnabled = !isLoading
        otp5.isEnabled = !isLoading // ADDED
        otp6.isEnabled = !isLoading
    }

    override fun onDestroy() {
        super.onDestroy()
        otpTimer?.cancel() // Important to prevent leaks
    }
}