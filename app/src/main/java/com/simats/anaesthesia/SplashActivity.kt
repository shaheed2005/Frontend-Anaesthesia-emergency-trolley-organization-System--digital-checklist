package com.simats.anaesthesia

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        // Initialize Managers to load saved data
        TrolleyManager.init(this)
        UserManager.init(this)
        UserSession.init(this)

        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)
        
        // Animate progress bar from 0 to 100
        val progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", 0, 100)
        progressAnimator.duration = 2000 // 2 seconds
        progressAnimator.start()

        // When animation ends, navigate to the next screen
        progressAnimator.doOnEnd {
            startActivity(Intent(this, IntroActivity::class.java))
            finish()
        }
    }
}
