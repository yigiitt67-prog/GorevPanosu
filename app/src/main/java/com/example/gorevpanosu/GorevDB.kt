package com.example.gorevpanosu

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class GorevDB(context: Context) : SQLiteOpenHelper(context, "KahramanDB", null, 1) {
    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("CREATE TABLE gorevler (id INTEGER PRIMARY KEY AUTOINCREMENT, baslik TEXT, zorluk REAL)")
    }
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {}

    fun gorevEkle(baslik: String, zorluk: Float) {
        val db = this.writableDatabase
        val degerler = ContentValues()
        degerler.put("baslik", baslik)
        degerler.put("zorluk", zorluk)
        db.insert("gorevler", null, degerler)
        db.close()
    }

    fun tumGorevleriGetir(): List<Gorev> {
        val liste = mutableListOf<Gorev>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM gorevler", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val baslik = cursor.getString(cursor.getColumnIndexOrThrow("baslik"))
                val zorluk = cursor.getFloat(cursor.getColumnIndexOrThrow("zorluk"))
                liste.add(Gorev(id, baslik, zorluk))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return liste
    }

    fun tumunuSil() {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM gorevler")
        db.close()
    }
}