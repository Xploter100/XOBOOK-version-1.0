package com.xobook.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.xobook.app.utils.PreferencesManager

class OnboardingActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PreferencesManager(this)

        if (prefs.isLoggedIn) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_onboarding)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etName = findViewById<EditText>(R.id.etName)
        val etAge = findViewById<EditText>(R.id.etAge)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val btnContinue = findViewById<Button>(R.id.btnContinue)

        btnContinue.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val name = etName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val age = etAge.text.toString().toIntOrNull() ?: 0

            if (email.isEmpty() || name.isEmpty() || username.isEmpty()) {
                Toast.makeText(this, "Completa los campos requeridos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.userEmail = email
            prefs.userName = name
            prefs.userHandle = username
            prefs.userAge = age
            prefs.isLoggedIn = true

            AlertDialog.Builder(this)
                .setTitle("¡Bienvenido a XOBOOK, $name!")
                .setMessage("¿Deseas ver el tutorial rápido para elegir tu carpeta de libros, tipografía y cómo abrir un libro?")
                .setPositiveButton("Sí, ver tutorial") { _, _ ->
                    showQuickTutorial()
                }
                .setNegativeButton("Ir a la estantería") { _, _ ->
                    goToShelf()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun showQuickTutorial() {
        AlertDialog.Builder(this)
            .setTitle("Tutorial rápido de XOBOOK")
            .setMessage(
                "1. Ve a Ajustes > Importación y elige tu carpeta de PDFs.
" +
                "2. La app revisará automáticamente cada 5 segundos.
" +
                "3. Toca un libro en la estantería para sacarlo y ver su info y porcentaje.
" +
                "4. Toca la portada para abrirlo con animación.
" +
                "5. En Ajustes > Diseño elige Arial, Times New Roman o Fast Sans y el modo Kindle."
            )
            .setPositiveButton("Entendido") { _, _ -> goToShelf() }
            .setCancelable(false)
            .show()
    }

    private fun goToShelf() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
