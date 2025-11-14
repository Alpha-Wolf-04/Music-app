package com.example.music.model

data class DeezerResponse(
    val data: List<Song>
)

data class Song_online(
    val title: String,
    val preview: String,
    val artist: Artist,
    val album: Album
)

data class Artist(
    val name: String
)

data class Album(
    val cover: String
)
