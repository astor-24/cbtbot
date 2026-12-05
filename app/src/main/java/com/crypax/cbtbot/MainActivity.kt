package com.crypax.cbtbot

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Prefs.init(this)

        val etKey = findViewById<EditText>(R.id.etKey)
        val etEndpoint = findViewById<EditText>(R.id.etEndpoint)
        val etModel = findViewById<EditText>(R.id.etModel)
        val swAuto = findViewById<Switch>(R.id.swAuto)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnAccess = findViewById<Button>(R.id.btnAccess)

        etKey.setText(Prefs.apiKey)
        etEndpoint.setText(Prefs.endpoint)
        etModel.setText(Prefs.model)
        swAuto.isChecked = Prefs.autoAnswer

        btnSave.setOnClickListener {
            Prefs.apiKey = etKey.text.toString().trim()
            Prefs.endpoint = etEndpoint.text.toString().trim()
            Prefs.model = etModel.text.toString().trim()
            Prefs.autoAnswer = swAuto.isChecked
            Toast.makeText(this, "Tersimpan", Toast.LENGTH_SHORT).show()
        }

        btnAccess.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}
