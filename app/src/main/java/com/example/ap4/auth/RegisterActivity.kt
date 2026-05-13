package com.example.ap4.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.RegisterRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtNom = findViewById<EditText>(R.id.edtNom)
        val edtPrenom = findViewById<EditText>(R.id.edtPrenom)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val txtGoToLogin = findViewById<TextView>(R.id.txtGoToLogin)

        btnRegister.setOnClickListener {
            val nom = edtNom.text.toString()
            val prenom = edtPrenom.text.toString()
            val email = edtEmail.text.toString()
            val password = edtPassword.text.toString()

            if (nom.isNotEmpty() && prenom.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                performRegister(nom, prenom, email, password)
            } else {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            }
        }

        txtGoToLogin.setOnClickListener {
            finish() // Retour au login
        }
    }

    private fun performRegister(nom: String, prenom: String, email: String, motDePasse: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.register(RegisterRequest(nom, prenom, email, motDePasse))
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        Toast.makeText(this@RegisterActivity, "Inscription réussie ! Connectez-vous.", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@RegisterActivity, response.message ?: "Erreur d'inscription", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RegisterActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
