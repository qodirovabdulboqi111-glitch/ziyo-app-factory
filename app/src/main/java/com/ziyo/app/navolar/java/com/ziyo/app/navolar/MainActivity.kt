package com.ziyo.app.navolar

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {
    private lateinit var btnNavSearch: Button
    private lateinit var btnNavPlayer: Button
    private lateinit var btnNavDownloads: Button

    override fun onCreate(savedInstanceState: Bundle?):
            Void? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnNavSearch = findViewById(R.id.btn_nav_search)
        btnNavPlayer = findViewById(R.id.btn_nav_player)
        btnNavDownloads = findViewById(R.id.btn_nav_downloads)

        if (savedInstanceState == null) {
            loadFragment(SearchFragment())
        }

        btnNavSearch.setOnClickListener { loadFragment(SearchFragment()) }
        btnNavPlayer.setOnClickListener { loadFragment(PlayerFragment()) }
        btnNavDownloads.setOnClickListener { loadFragment(DownloadsFragment()) }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}