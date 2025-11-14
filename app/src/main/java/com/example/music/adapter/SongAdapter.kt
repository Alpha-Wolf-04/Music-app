package com.example.music.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import com.example.music.R
import com.example.music.model.Song

class SongAdapter(
    private val songs: List<Song>,
    private val onClick:(Song) -> Unit
):
    RecyclerView.Adapter<SongAdapter.SongViewHolder>(){

        inner class SongViewHolder(view: View): RecyclerView.ViewHolder(view){
        val imgSong: ImageView = view.findViewById(R.id.imgSong)
        val txtSongTitle: TextView = view.findViewById(R.id.txtSongTitle)
        val txtArtist: TextView = view.findViewById(R.id.txtArtist)

        fun bind(song: Song){
            imgSong.setImageResource(song.imageResId)
            txtSongTitle.text = song.title
            txtArtist.text = song.artist
            itemView.setOnClickListener{onClick(song)}
        }
    }
// Tạo layout cho mỗi item
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_song, parent, false)
        return SongViewHolder(view)
    }
    // gán dữ liệu

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        holder.bind(songs[position])
    }
//Trả số lượng item
    override fun getItemCount(): Int = songs.size
}