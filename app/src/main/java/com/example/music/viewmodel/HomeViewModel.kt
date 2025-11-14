package com.example.music.viewmodel

import androidx.lifecycle.ViewModel
import com.example.music.R
import com.example.music.model.Song

class HomeViewModel : ViewModel(){
    val songs = listOf(
        Song("Phép Màu","MAYDAYs", R.drawable.ic_music, R.raw.phep_mau),
        Song("test","Ca sĩ 2", R.drawable.ic_music, R.raw.test),
        Song("Bầu trời mới","Da LAB và Minh Tốc & Lam", R.drawable.ic_music, R.raw.bau_troi_moi)
    )
}