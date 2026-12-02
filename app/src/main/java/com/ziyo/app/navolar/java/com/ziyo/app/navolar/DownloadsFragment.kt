package com.ziyo.app.navolar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.io.File

class DownloadsFragment : Fragment() {
    private lateinit var listDownloads: ListView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var trackList: MutableList<TrackModel>
    private lateinit var adapter: DownloadAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_downloads, container, false)
        listDownloads = view.findViewById(R.id.list_downloads)
        dbHelper = DatabaseHelper(requireContext())

        loadTracks()
        return view
    }

    private fun loadTracks() {
        trackList = dbHelper.getAllTracks().toMutableList()
        adapter = DownloadAdapter()
        listDownloads.adapter = adapter
    }

    inner class DownloadAdapter : BaseAdapter() {
        override fun getCount(): Int = trackList.size
        override fun getItem(position: Int): Any = trackList[position]
        override fun getItemId(position: Int): Long = trackList[position].id.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(requireContext()).inflate(R.layout.item_download, parent, false)
            val track = trackList[position]

            val tvName = view.findViewById<TextView>(R.id.tv_file_name)
            val tvSize = view.findViewById<TextView>(R.id.tv_file_size)
            val btnPlay = view.findViewById<Button>(R.id.btn_play_item)
            val btnDelete = view.findViewById<Button>(R.id.btn_delete_item)

            tvName.text = track.title
            tvSize.text = track.size

            btnPlay.setOnClickListener {
                val playerFragment = PlayerFragment().apply {
                    arguments = Bundle().apply {
                        putString("path", track.path)
                        putString("title", track.title)
                    }
                }
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, playerFragment)
                    .commit()
            }

            btnDelete.setOnClickListener {
                val file = File(track.path)
                if (file.exists()) {
                    file.delete()
                }
                dbHelper.deleteTrack(track.id)
                trackList.removeAt(position)
                notifyDataSetChanged()
                Toast.makeText(requireContext(), "O'chirildi", Toast.LENGTH_SHORT).show()
            }

            return view
        }
    }
}