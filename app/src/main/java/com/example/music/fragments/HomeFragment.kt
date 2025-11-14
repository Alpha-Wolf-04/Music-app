package com.example.music.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.R
import com.example.music.activities.MainActivity
import com.example.music.adapter.SongAdapter
import com.example.music.model.Song
import com.example.music.viewmodel.HomeViewModel


class HomeFragment : Fragment(R.layout.fragment_home) {
    private lateinit var viewmodel: HomeViewModel
    private lateinit var recyclerView: RecyclerView


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = activity as? MainActivity
        activity?.showMainToolbar()
        activity?.showBottomNav()

        Log.d("HomeFragment", "onViewCreated gọi thành công")
        Toast.makeText(requireContext(), "Đã load fragment", Toast.LENGTH_SHORT).show()
        viewmodel = ViewModelProvider(this).get(HomeViewModel::class.java)

        recyclerView = view.findViewById(R.id.recyclerViewSongs)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        recyclerView.adapter = SongAdapter(viewmodel.songs){song ->
            //Open PlayerFragment when click
            val fragment = PlayerMusicFragment.newInstance(
                song.title, song.imageResId, song.audioResID
            )
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
    }




}