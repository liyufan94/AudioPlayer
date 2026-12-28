package com.lyf.audioplayer

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var player: MediaPlayer? = null
    private var currentUri: Uri? = null
    private lateinit var tvName: TextView

    private val picker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            currentUri = result.data?.data
            tvName.text = getName(currentUri!!)
            prepare(currentUri!!)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvName = findViewById(R.id.tvName)
        val btnPick = findViewById<Button>(R.id.btnPick)
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val ckbLoop = findViewById<CheckBox>(R.id.isLoop)

        btnPick.setOnClickListener {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/*"
            }
            picker.launch(i)
        }

        btnPlay.setOnClickListener {
            if (player == null) {
                Toast.makeText(this, "先选歌", Toast.LENGTH_SHORT).show()
            } else {
                player?.start()
            }
        }

        btnStop.setOnClickListener {
            player?.let {
                it.pause()
                it.seekTo(0)
            }
        }

        ckbLoop.setOnClickListener {
            player?.let {
                it.isLooping=!it.isLooping
            }
        }
    }

    private fun prepare(uri: Uri) {
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(this@MainActivity, uri)
                prepare()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "加载失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getName(uri: Uri): String {
        try {
            contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return c.getString(idx)
                }
            }
        } catch (_: Exception) {
        }
        return "未知"
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
    }
}