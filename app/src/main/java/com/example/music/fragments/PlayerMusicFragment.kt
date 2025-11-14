package com.example.music.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.music.R
import com.example.music.activities.MainActivity
import com.example.music.manager.MusicPlayerManager
import com.example.music.viewmodel.PlayerMusicViewModel
import java.util.concurrent.TimeUnit

class PlayerMusicFragment : Fragment(R.layout.fragment_music_player){

    private lateinit var btnBack: ImageView
    private lateinit var txtSongTitleToolbar: TextView
    private lateinit var btnMoreOptions: ImageView
    private lateinit var imageAlbum: ImageView
    private lateinit var txtSongTitle: TextView
    private lateinit var seekBar2: SeekBar
    private lateinit var txtCurrentTime: TextView
    private lateinit var txtTotalTime: TextView
    private lateinit var btnPlayPause: ImageView
    private lateinit var btnShuffle: ImageView
    private lateinit var btnPrevious: ImageView
    private lateinit var btnNext: ImageView
    private lateinit var btnRepeat: ImageView

    private lateinit var viewmodel: PlayerMusicViewModel


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = activity as? MainActivity
        activity?.hideMainToolbar()
        activity?.hideBottomNav()

        // Gán view
        btnBack = view.findViewById(R.id.btnBack)
        txtSongTitle = view.findViewById(R.id.txtSongTitle)


        imageAlbum = view.findViewById(R.id.imageAlbum)
        seekBar2 = view.findViewById(R.id.seekBar2)
        txtCurrentTime = view.findViewById(R.id.txtCurrentTime)
        txtTotalTime = view.findViewById(R.id.txtTotalTime)
        btnPlayPause = view.findViewById(R.id.btnPlayPause)

        viewmodel = ViewModelProvider(this).get(PlayerMusicViewModel::class.java)


        val title = arguments?.getString("title")?: "None"
        val imageRes = arguments?.getInt("image")?: R.drawable.ic_music
        val audioRes = arguments?.getInt("audio")?: R.raw.phep_mau

        //Hiện thị tiêu đề và ảnh
        txtSongTitle.text = title
        imageAlbum.setImageResource(imageRes)

//Phát nhạc
        viewmodel.run(title, imageRes, audioRes)

        viewmodel.currentPositionLiveData.observe(viewLifecycleOwner) { position ->
            // Luôn kiểm tra view == null để đảm bảo an toàn khi Fragment đã bị hủy View
            if (view == null ) return@observe
            seekBar2.progress = position
            txtCurrentTime.text = formatTime(position)
        }


        // Quan sát tổng thời gian để cập nhật SeekBar.max và txtTotalTime
        viewmodel.totalTimeLiveData.observe(viewLifecycleOwner) { totalTime ->
            // Luôn kiểm tra view == null để đảm bảo an toàn
            if (view== null) return@observe
            seekBar2.max = totalTime
            txtTotalTime.text = formatTime(totalTime)
        }


        // SEEKBAR change
        seekBar2.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser){
                    viewmodel.seekTo(progress)
                    txtCurrentTime.text = formatTime(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Status tracking
        viewmodel.isPlayingLiveData.observe(viewLifecycleOwner){ isPlaying->
            Log.d("PlayerMusicFragment", "isPlayingLiveData changed to: $isPlaying. Updating Play/Pause button icon")
            if (isPlaying) {
                btnPlayPause.setImageResource(R.drawable.ic_pause)
            } else {
                btnPlayPause.setImageResource(R.drawable.ic_play)
            }

        }

        //Play/pause
        btnPlayPause.setOnClickListener{
            if (viewmodel.isPlayingLiveData.value == true){
                viewmodel.pause()
            }else if (viewmodel.currentPositionLiveData != null){
                viewmodel.resume()
            }else{
                viewmodel.run(title, imageRes, audioRes)
            }
        }


        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.showMainToolbar()
    }


    private fun formatTime(ms:Int):String{
        val minutes = TimeUnit.MILLISECONDS.toMinutes(ms.toLong())
        val seconds = TimeUnit.MILLISECONDS.toSeconds(ms.toLong()) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }


    companion object{
        fun newInstance(title: String, imageRes: Int, audioRes:Int): PlayerMusicFragment {
            val fragment = PlayerMusicFragment()
            val args = Bundle()
            args.putString("title", title)
            args.putInt("image", imageRes)
            args.putInt("audio", audioRes)
            fragment.arguments =args
            return fragment
        }
    }
}

