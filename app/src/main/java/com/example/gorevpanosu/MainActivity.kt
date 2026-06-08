package com.example.gorevpanosu

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var rvGorevler: RecyclerView
    private lateinit var db: GorevDB
    private lateinit var tvKahramanAd: TextView

    // GÖREV 3 DEĞİŞKENLERİ: Sensör Yönetimi
    private lateinit var sensorManager: SensorManager
    private var ivmeOlcer: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvGorevler = findViewById(R.id.rvGorevler)
        tvKahramanAd = findViewById(R.id.tvKahramanAd)

        // HATA AVCISI TESTİ DÜZELTİLDİ: rvGeziler yerine doğru değişken atandı
        rvGorevler.layoutManager = LinearLayoutManager(this)
        db = GorevDB(this)

        val btnYeniGorev: Button = findViewById(R.id.btnYeniGorev)
        btnYeniGorev.setOnClickListener {
            startActivity(Intent(this, EkleActivity::class.java))
        }

        // GÖREV 1: SharedPreferences ile Kahraman Adı Okuma
        val sharedPref = getSharedPreferences("KahramanAyar", Context.MODE_PRIVATE)
        val kahramanAd = sharedPref.getString("isim", "Bilinmeyen Kahraman")
        tvKahramanAd.text = kahramanAd

        // GÖREV 3 SENSÖR KURULUMU
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        ivmeOlcer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onResume() {
        super.onResume()

        // GÖREV 2: SQLite Okuma ve Zorluğa Göre Büyükten Küçüğe Sıralama
        yenileVeSirala()

        // GÖREV 3 SENSÖR KAYDI
        ivmeOlcer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        // Uygulama arka plana geçtiğinde sensörü durdurarak şarj tasarrufu sağlıyoruz
        sensorManager.unregisterListener(this)
    }

    // GÖREV 3 SENSÖR METOTLARI (Panik Modu)
    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null && event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Toplam ivme hesabı
            val ivme = sqrt(x * x + y * y + z * z)

            // Şiddetli sallanma kontrolü (İvme > 15)
            if (ivme > 15) {
                db.tumunuSil() // Veritabanını temizle
                yenileVeSirala() // Ekranı güncelle
                Toast.makeText(this, "Tüm Görevler İptal Edildi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Bu sınav kapsamında boş bırakılabilir
    }

    // Görev 2 ve Görev 3'ün ortak ekran yenileme fonksiyonu
    private fun yenileVeSirala() {
        val hamListe = db.tumGorevleriGetir()
        // Zorluk derecesine göre EN YÜKSEKTEN EN DÜŞÜĞE sıralama
        val siraliListe = hamListe.sortedByDescending { it.zorluk }

        val adapter = GorevAdapter(siraliListe)
        rvGorevler.adapter = adapter
    }
}