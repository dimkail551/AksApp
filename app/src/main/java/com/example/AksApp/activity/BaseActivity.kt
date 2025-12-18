package com.example.AksApp.activity

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity

/**
 * BaseActivity serves as a common base class for activities in the app.
 * It extends AppCompatActivity and sets up some common window configurations.
 */
open class BaseActivity : AppCompatActivity() {

    /**
     * Called when the activity is first created.
     * Sets up initial configurations for the activity's window.
     *
     * @param savedInstanceState If the activity is being re-created from a previous saved state, this is the state.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make the content of the window extend into the system bars.
        // This flag allows content to extend into the status bar and navigation bar.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,  // Flag to let content extend into system bars
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS   // Flag to let content extend into system bars
        )


    }
}
