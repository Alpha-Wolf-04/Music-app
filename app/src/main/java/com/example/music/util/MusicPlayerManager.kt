package com.example.music.manager

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object MusicPlayerManager {

    var mediaPlayer: MediaPlayer? = null
    var currentTitle: String? = null
    var currentImageRes: Int? = null
    var currentAudioRes: Int? = null

    // LiveData để thông báo trạng thái phát nhạc (đang phát hay tạm dừng).
    // _isPlayingLiveData là MutableLiveData (có thể thay đổi giá trị nội bộ)
    // isPlayingLiveData là LiveData công khai (chỉ đọc) để các observer không thể sửa đổi trực tiếp giá trị.
    private val _isPlayingLiveData = MutableLiveData<Boolean>()
    val isPlayingLiveData: LiveData<Boolean> get() = _isPlayingLiveData

    // LiveData để thông báo vị trí hiện tại của nhạc (SeekBar).
    private val _currentPositionLiveData = MutableLiveData<Int>()
    val currentPositionLiveData: LiveData<Int> get() = _currentPositionLiveData

    // LiveData để thông báo tổng thời gian của nhạc.
    private val _totalTimeLiveData = MutableLiveData<Int>()
    val totalTimeLiveData: LiveData<Int> get() = _totalTimeLiveData

    private val _currentTitleLiveData = MutableLiveData<String>() // <-- Thêm LiveData cho tiêu đề
    val currentTitleLiveData: LiveData<String> = _currentTitleLiveData

    private val _currentImageResLiveData = MutableLiveData<Int>() // <-- Thêm LiveData cho ảnh
    val currentImageResLiveData: LiveData<Int> = _currentImageResLiveData

    private val _currentAudioResLiveData = MutableLiveData<Int?>()
    val currentAudioResLiveData: LiveData<Int?> = _currentAudioResLiveData

    // Handler và Runnable để cập nhật vị trí nhạc theo thời gian.
    // Handler được khởi tạo với Looper.getMainLooper() để đảm bảo Runnable chạy trên luồng UI chính.
    private val handler = Handler(Looper.getMainLooper())
    private val updatePositionRunnable = object : Runnable {
        // Phương thức run() sẽ được thực thi bởi Handler.
        override fun run() {
            // Sử dụng scope function 'let' với 'mediaPlayer?' để chỉ thực thi khối code
            // nếu mediaPlayer không phải là null. Điều này tránh NullPointerException.
            mediaPlayer?.let { player ->
                // Nếu MediaPlayer đang phát nhạc
                if (player.isPlaying) {
                    // Cập nhật giá trị của _currentPositionLiveData.
                    // postValue() được dùng vì nó có thể được gọi từ bất kỳ luồng nào;
                    // nó sẽ tự động chuyển cập nhật lên luồng chính.
                    _currentPositionLiveData.postValue(player.currentPosition)
                    // Lên lịch chạy lại Runnable này sau 500ms (0.5 giây).
                    handler.postDelayed(this, 500)
                } else {
                    // Nếu nhạc dừng (tạm dừng hoặc kết thúc), đảm bảo cập nhật trạng thái cuối cùng
                    // và dừng Runnable để tránh chạy không cần thiết.
                    _currentPositionLiveData.postValue(player.currentPosition)
                    _isPlayingLiveData.postValue(false)
                    handler.removeCallbacks(this) // Gỡ bỏ Runnable khỏi Handler
                }
            }
        }
    }

    // Listener cho sự kiện hoàn thành bài hát.
    // Khi MediaPlayer phát hết bài, callback này sẽ được gọi.
    private val onCompletionListener = MediaPlayer.OnCompletionListener { mp ->
        _isPlayingLiveData.postValue(false) // Cập nhật trạng thái thành không phát
        _currentPositionLiveData.postValue(mp.duration) // Đặt vị trí về cuối bài
        handler.removeCallbacks(updatePositionRunnable) // Dừng cập nhật vị trí
        // Bạn có thể thêm logic để tự động phát bài tiếp theo ở đây, ví dụ: nextSong()
    }

    /**
     * Phương thức chính để bắt đầu phát một bài hát mới.
     * @param context Context cần thiết để tạo MediaPlayer.
     * @param title Tiêu đề bài hát.
     * @param imageRes Resource ID của ảnh album.
     * @param audioRes Resource ID của file âm thanh (raw).
     */
    fun play(context: Context, title: String, imageRes: Int, audioRes: Int) {
        if (currentAudioRes == audioRes && mediaPlayer?.isPlaying == true) {
            return
        }
        if (currentAudioRes == audioRes && mediaPlayer != null && !mediaPlayer!!.isPlaying) {
            resume() // Gọi hàm resume() để tiếp tục phát
            return
        }

        release()

        // Tạo một MediaPlayer mới với Context và Resource ID của âm thanh.
        mediaPlayer = MediaPlayer.create(context, audioRes).apply {
            setOnCompletionListener(onCompletionListener) // Đặt listener cho sự kiện kết thúc bài
            start() // Bắt đầu phát nhạc
        }

        // Cập nhật thông tin bài hát hiện tại.
        currentTitle = title
        currentImageRes = imageRes
        currentAudioRes = audioRes

        // Cập nhật LiveData để thông báo trạng thái mới cho các observer.
        _isPlayingLiveData.postValue(true) // Đang phát
        _totalTimeLiveData.postValue(mediaPlayer?.duration ?: 0) // Cập nhật tổng thời gian (nếu mediaPlayer không null)
        handler.post(updatePositionRunnable) // Bắt đầu cập nhật vị trí seekbar
    }

    /**
     * Tạm dừng phát nhạc.
     */
    fun pause() {
        mediaPlayer?.pause() // Tạm dừng MediaPlayer (nếu không null)
        _isPlayingLiveData.postValue(false) // Cập nhật trạng thái LiveData
        handler.removeCallbacks(updatePositionRunnable) // Dừng cập nhật vị trí khi tạm dừng
    }

    /**
     * Tiếp tục phát nhạc từ vị trí đã tạm dừng.
     */
    fun resume() {
        mediaPlayer?.start() // Bắt đầu lại MediaPlayer (nếu không null)
        _isPlayingLiveData.postValue(true) // Cập nhật trạng thái LiveData
        handler.post(updatePositionRunnable) // Tiếp tục cập nhật vị trí
    }

    /**
     * Di chuyển đến một vị trí cụ thể trong bài hát.
     * @param position Vị trí muốn seek đến (tính bằng milliseconds).
     */
    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position) // Yêu cầu MediaPlayer di chuyển đến vị trí
        _currentPositionLiveData.postValue(position) // Cập nhật LiveData ngay lập tức để UI phản hồi nhanh
    }

    /**
     * Giải phóng tài nguyên của MediaPlayer.
     * RẤT QUAN TRỌNG để gọi khi không còn sử dụng MediaPlayer nữa
     * để tránh rò rỉ bộ nhớ và crash.
     */
    fun release() {
        // Chỉ thực hiện nếu mediaPlayer không phải là null
        mediaPlayer?.let {
            try {
                // Thử dừng MediaPlayer nếu nó đang phát.
                // Bao quanh bằng try-catch để phòng trường hợp IllegalStateException
                // nếu MediaPlayer chưa start() hoặc đang ở trạng thái không hợp lệ.
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (_: IllegalStateException) {
                // Bỏ qua lỗi nếu stop() được gọi ở trạng thái không hợp lệ.
                // '_' đại diện cho một biến không sử dụng.
            }
            it.release() // Giải phóng tất cả tài nguyên của MediaPlayer
        }
        mediaPlayer = null // Đặt mediaPlayer về null để biểu thị rằng không có gì đang được phát
        _isPlayingLiveData.postValue(false) // Cập nhật trạng thái LiveData
        _currentPositionLiveData.postValue(0) // Đặt vị trí về 0
        _totalTimeLiveData.postValue(0) // Đặt tổng thời gian về 0
        handler.removeCallbacks(updatePositionRunnable) // Đảm bảo dừng handler khi giải phóng tài nguyên
    }
}


