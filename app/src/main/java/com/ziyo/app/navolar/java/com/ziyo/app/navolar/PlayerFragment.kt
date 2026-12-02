package com.ziyo.app.navolar

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.VideoView
import androidx.fragment.app.Fragment

class PlayerFragment : Fragment() {
    private lateinit var videoView: VideoView
    private lateinit var tvTrackTitle: TextView
    private lateinit var btnPlay: Button
    private lateinit var btnPause: Button
    private var mediaPlayer: MediaPlayer? = null
    private var currentPath: String? = null
    private var currentTitle: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_player, container, false)
        videoView = view.findViewById(R.id.video_view)
        tvTrackTitle = view.findViewById(R.id.tv_track_title)
        btnPlay = view.findViewById(R.id.btn_play)
        btnPause = view.findViewById(R.id.btn_pause)

        arguments?.let {
            currentPath = it.getString("path")
            currentTitle = it.getString("title")
        }

        if (currentTitle != null) {
            tvTrackTitle.text = currentTitle
        }

        btnPlay.setOnClickListener {
            if (currentPath != null) {
                if (currentPath!!.endsWith(".mp4")) {
                    videoView.setVideoURI(Uri.parse(currentPath))
                    videoView.start()
                } else {
                    if (mediaPlayer == null) {
                        mediaPlayer = MediaPlayer.create(requireContext(), Uri.parse(currentPath))
                    }
                    mediaPlayer?.start()
                }
            } else {
                if (mediaPlayer == null) {
                    mediaPlayer = MediaPlayer.create(requireContext(), Uri.parse("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"))
                }
                mediaPlayer?.start()
            }
        }

        btnPause.setOnClickListener {
            if (videoView.isPlaying) {
                videoView.pause()
            }
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
        }

        return view
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}