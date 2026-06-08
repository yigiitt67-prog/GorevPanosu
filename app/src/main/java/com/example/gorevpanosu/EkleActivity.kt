package com.example.gorevpanosu

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EkleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ekle)

        val etBaslik: EditText = findViewById(R.id.etGorevBaslik)
        val rbZorluk: RatingBar = findViewById(R.id.rbZorluk)
        val btnKaydet: Button = findViewById(R.id.btnKaydet)
        val db = GorevDB(this)

        btnKaydet.setOnClickListener {
            val baslik = etBaslik.text.toString()
            val zorluk = rbZorluk.rating

            if (baslik.isNotEmpty()) {
                db.gorevEkle(baslik, zorluk)
                Toast.makeText(this, "Görev Panoya Eklendi!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Lütfen bir görev başlığı girin!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}