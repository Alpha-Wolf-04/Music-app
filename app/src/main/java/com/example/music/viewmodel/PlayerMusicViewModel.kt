package com.example.music.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.music.manager.MusicPlayerManager

class PlayerMusicViewModel(application: Application) :AndroidViewModel(application)  {
    val isPlayingLiveData: LiveData<Boolean> = MusicPlayerManager.isPlayingLiveData
    val currentPositionLiveData: LiveData<Int> = MusicPlayerManager.currentPositionLiveData
    val totalTimeLiveData: LiveData<Int> = MusicPlayerManager.totalTimeLiveData
    val currentTitleLiveData: LiveData<String> = MusicPlayerManager.currentTitleLiveData // <-- Thêm LiveData này
    val currentImageResLiveData: LiveData<Int> = MusicPlayerManager.currentImageResLiveData
    val currentAudioResLiveData: LiveData<Int?> = MusicPlayerManager.currentAudioResLiveData



    fun run(title: String, imageRes: Int, audioRes: Int) {
        Log.d("MusicPlayerViewModel", "playSongIfNecessary called for: $title, currentAudioRes: ${MusicPlayerManager.currentAudioRes}, requestedAudioRes: $audioRes")

        if (MusicPlayerManager.currentAudioRes == audioRes) {
            if (MusicPlayerManager.mediaPlayer?.isPlaying == true) {
                Log.d("MusicPlayerViewModel", "Song $title is already playing. No action needed.")
            } else if (MusicPlayerManager.mediaPlayer != null) {
                Log.d("MusicPlayerViewModel", "Song $title is loaded but paused. Resuming playback.")
                resume()
            } else {
                Log.d("MusicPlayerViewModel", "Song $title is same as last, but player is null. Re-playing.")
                playActualSong(title, imageRes, audioRes)
            }
        } else {
            Log.d("MusicPlayerViewModel", "Playing new song: $title.")
            playActualSong(title, imageRes, audioRes)
        }
    }

    // Hàm này dùng để buộc phát một bài hát mới từ đầu (có thể gọi từ bên ngoài)
    fun play(title: String, imageRes: Int, audioRes: Int) { // Tên hàm 'play' để rõ ràng
        playActualSong(title, imageRes, audioRes)
    }

    // Hàm nội bộ thực sự gọi MusicPlayerManager.play
    private fun playActualSong(title: String, imageRes: Int, audioRes: Int) {
        // Sử dụng getApplication<Application>().applicationContext để lấy Context an toàn
        MusicPlayerManager.play(getApplication<Application>().applicationContext, title, imageRes, audioRes)
    }

    fun pause() {
        Log.d("MusicPlayerViewModel", "Calling MusicPlayerManager.pause()")
        MusicPlayerManager.pause()
    }

    fun resume() {
        Log.d("MusicPlayerViewModel", "Calling MusicPlayerManager.resume()")
        MusicPlayerManager.resume()
    }

    fun seekTo(position: Int) { // Đổi tên tham số để nhất quán
        Log.d("MusicPlayerViewModel", "Calling MusicPlayerManager.seekTo($position)")
        MusicPlayerManager.seekTo(position)
    }
}