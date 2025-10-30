package com.example.firstapp.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.R
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Button
import android.text.Editable
import android.text.TextWatcher

class FirstActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_first)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val showHidePassword = findViewById<ImageButton>(R.id.showHidePassword)
        val loginButton = findViewById<Button>(R.id.loginButton)

        showHidePassword.setOnClickListener {
            if (passwordInput.inputType ==
                android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD) {
                passwordInput.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                passwordInput.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            passwordInput.setSelection(passwordInput.text.length)
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            val isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

            var valid = true

            if (email.isBlank()) {
                emailInput.error = "Введите email"
                valid = false
            } else if (!isEmailValid) {
                emailInput.error = "Некорректный email"
                valid = false
            }

            if (password.isBlank()) {
                passwordInput.error = "Введите пароль"
                valid = false
            } else if (password.length < 8) {
                passwordInput.error = "Пароль слишком короткий"
                valid = false
            }


            if (valid) if (valid) {
                val intent = Intent(this, SecondActivity::class.java)
                intent.putExtra("email", email)
                startActivity(intent)
            }
        }

        emailInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { emailInput.error = null }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        passwordInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { passwordInput.error = null }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


    }
}
