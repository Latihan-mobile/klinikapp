package com.example.klinikapp

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)

        val editTextUsername = findViewById<EditText>(R.id.editTextUsername)
        val editTextPassword = findViewById<EditText>(R.id.editTextPassword)
        val checkBoxRememberMe = findViewById<CheckBox>(R.id.checkBoxRememberMe)
        val buttonLogin = findViewById<Button>(R.id.buttonLogin)

        // Check for saved credentials
        if (sharedPreferences.getBoolean("remember_me", false)) {
            editTextUsername.setText(sharedPreferences.getString("username", ""))
            editTextPassword.setText(sharedPreferences.getString("password", ""))
            checkBoxRememberMe.isChecked = true
        }

        buttonLogin.setOnClickListener {
            val username = editTextUsername.text.toString()
            val password = editTextPassword.text.toString()

            if (username.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Username dan password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (username == "user" && password == "user") {
                // Save credentials if "Remember Me" is checked
                val editor = sharedPreferences.edit()
                if (checkBoxRememberMe.isChecked) {
                    editor.putString("username", username)
                    editor.putString("password", password)
                    editor.putBoolean("remember_me", true)
                } else {
                    editor.clear()
                }
                editor.apply()

                // Navigate to DoctorScheduleActivity
                val intent = Intent(this, DoctorScheduleActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Username atau password salah", Toast.LENGTH_SHORT).show()
            }
        }
    }
}