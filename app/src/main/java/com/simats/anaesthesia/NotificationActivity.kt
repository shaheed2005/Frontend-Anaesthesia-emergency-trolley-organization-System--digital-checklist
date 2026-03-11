package com.simats.anaesthesia

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class NotificationActivity : AppCompatActivity() {

    private var unreadCount = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notification)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        setupDeleteButtons()
        updateUnreadText()
    }

    private fun setupDeleteButtons() {
        findViewById<ImageView>(R.id.btn_delete_1).setOnClickListener {
            findViewById<CardView>(R.id.card_notification_1).visibility = View.GONE
            unreadCount = Math.max(0, unreadCount - 1)
            updateUnreadText()
        }

        findViewById<ImageView>(R.id.btn_delete_2).setOnClickListener {
            findViewById<CardView>(R.id.card_notification_2).visibility = View.GONE
            unreadCount = Math.max(0, unreadCount - 1)
            updateUnreadText()
        }

        findViewById<ImageView>(R.id.btn_delete_3).setOnClickListener {
            findViewById<CardView>(R.id.card_notification_3).visibility = View.GONE
            updateUnreadText()
        }

        findViewById<ImageView>(R.id.btn_delete_4).setOnClickListener {
            findViewById<CardView>(R.id.card_notification_4).visibility = View.GONE
            updateUnreadText()
        }

        findViewById<ImageView>(R.id.btn_delete_5).setOnClickListener {
            findViewById<CardView>(R.id.card_notification_5).visibility = View.GONE
            updateUnreadText()
        }
    }

    private fun updateUnreadText() {
        val tvUnread = findViewById<TextView>(R.id.tv_unread_count)
        if (unreadCount > 0) {
            tvUnread.text = "You have $unreadCount unread notifications"
        } else {
            tvUnread.text = "All notifications read"
        }
    }
}
