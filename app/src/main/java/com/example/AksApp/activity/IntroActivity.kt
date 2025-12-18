package com.example.AksApp.activity

import android.content.Intent
import android.os.Bundle
import com.example.AksApp.Helper.LanguageHelper
import com.example.AksApp.databinding.ActivityIntroBinding

class IntroActivity : BaseActivity() {
    private lateinit var binding: ActivityIntroBinding

    // Initialize activity, set up layout and language
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val languageCode = LanguageHelper.getSavedLanguage(this)  // Get saved language code
        LanguageHelper.setLocale(this, languageCode)  // Set the locale based on the saved language

        binding.startBtn.setOnClickListener {
            // Navigate to MainActivity when start button is clicked
            startActivity(Intent(this@IntroActivity, MainActivity::class.java))
        }

        binding.languageToggleButton.setOnClickListener {
            // Toggle between English and Greek languages
            toggleLanguage()
        }
    }

    // Switch between English and Greek languages
    private fun toggleLanguage() {
        val currentLanguage = LanguageHelper.getSavedLanguage(this)  // Get the current language
        val newLanguage = if (currentLanguage == "en") "el" else "en"  // Toggle language
        LanguageHelper.setLocale(this, newLanguage)  // Apply the new language

        // Restart the activity to apply the new language configuration
        val intent = Intent(this, IntroActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()  // Finish the current activity
    }
}
