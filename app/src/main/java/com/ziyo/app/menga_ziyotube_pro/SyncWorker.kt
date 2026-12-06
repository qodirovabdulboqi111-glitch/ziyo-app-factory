package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*













class SyncWorker : Activity() {
    private lateinit var statusText: TextView
    private lateinit var syncDetailsText: TextView
    private val countries = listOf("O'zbekiston", "AQSh", "Rossiya", "Janubiy Koreya", "Yaponiya", "Germaniya", "Birlashgan Arab Amirliklari", "Turki
}