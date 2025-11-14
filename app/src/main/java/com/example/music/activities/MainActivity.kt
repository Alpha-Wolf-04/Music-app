package com.example.music.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import android.widget.Toolbar

import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.get
import com.example.music.R
import com.example.music.fragments.HomeFragment
import com.example.music.fragments.LibraryFragment
import com.example.music.fragments.PlayerMusicFragment
import com.example.music.fragments.SplashFlagment
import com.example.music.manager.MusicPlayerManager
import com.example.music.viewmodel.PlayerMusicViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.auth.FirebaseUser
import java.util.Stack


class MainActivity : AppCompatActivity(), FragmentNavigator{

    private lateinit var auth: FirebaseAuth
    private lateinit var authStateListener: AuthStateListener
    private lateinit var miniPlayerRoot: View //Root mini_player
    private lateinit var miniPlayerContainer:FrameLayout
    private lateinit var mainToolbar: androidx.appcompat.widget.Toolbar
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var avatarImage: ImageView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navAvatar: NavigationView
    private lateinit var mini_img: ImageView
    private lateinit var miniTitle:TextView
    private lateinit var artist:TextView
    private lateinit var mini_Play_Pause:ImageView
    private lateinit var viewmodel: PlayerMusicViewModel
    private lateinit var toolbarTitle:TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // gán View
        mainToolbar = findViewById(R.id.toolbar)
        toolbarTitle = findViewById(R.id.toolbar_title)

        avatarImage = findViewById(R.id.avatarImage)
        miniPlayerContainer =findViewById(R.id.mini_player_container)
        miniPlayerRoot = findViewById(R.id.mini_player_root)
        bottomNav = findViewById(R.id.bottom_nav)

        drawerLayout = findViewById(R.id.drawer_Layout)
        navAvatar = findViewById(R.id.nav_View)
        mini_Play_Pause = findViewById(R.id.mini_play_pause)
        viewmodel = ViewModelProvider(this).get(PlayerMusicViewModel::class.java)


        if(savedInstanceState == null){
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()

        }

        // splash welcome
        if(savedInstanceState == null){
            replaceFragment(SplashFlagment(), false)
        }
        /**
        * Fragment Lifecycle Callbacks( đồng bộ hiển thị mini_player)
        * */
        supportFragmentManager.registerFragmentLifecycleCallbacks(object : FragmentManager.FragmentLifecycleCallbacks() {
            // Phương thức này được gọi ngay sau khi view của một Fragment được tạo và đã sẵn sàng.
            override fun onFragmentViewCreated(fm: FragmentManager, f: Fragment, v: View, savedInstanceState: Bundle?) {
                super.onFragmentViewCreated(fm, f, v, savedInstanceState)

                updateMiniPlayer()
                if (f is HomeFragment) {
                    showAvatar()
                } else if (f is LibraryFragment) {
                    hideAvatar()
                }
            }
        }, false)


        /**
         ĐANG SỬA XÁC THỰC ĐĂNG NHẬP
         * */
        auth = FirebaseAuth.getInstance()

        authStateListener = AuthStateListener { firebaseAuth ->
            val user: FirebaseUser? = firebaseAuth.currentUser
            if (user == null) {
                Log.d("MainActivity", "Người dùng đã đăng xuất/xóa. Chuyển hướng về Login.")
               // val intent = Intent(this@MainActivity, AuthActivity::class.java) // AuthActivity chứa LoginFragment
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                Log.d("MainActivity", "Người dùng vẫn đang đăng nhập: ${user.uid}")
                // Nếu người dùng đã đăng nhập và đây là MainActivity, không cần làm gì thêm ở đây
                // vì SplashFragment (hoặc AuthStateListener trong SplashFragment)
                // đã điều hướng đến Home rồi, hoặc HomeFragment đã được tải.
            }
        }


        avatarImage.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        /**button  */
        /**
         * bottomNav
         * */
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId){
                R.id.nav_home -> {
                    toolbarTitle.text = "Home"
                    replaceFragment(HomeFragment(), false)
                    true
                }
                R.id.nav_library -> {
                    toolbarTitle.text = "Library"
                    avatarImage.visibility = View.GONE
                    replaceFragment(LibraryFragment(),false)
                    true
                }
                else -> false
            }
        }
        /**
         * navSetting< avatar, setting, logout
         * */
        navAvatar.setNavigationItemSelectedListener { item ->
            when (item.itemId){
                R.id.menu_profile ->Toast.makeText(this, "Hồ sơ", Toast.LENGTH_SHORT).show()
                R.id.menu_setting ->Toast.makeText(this, "Setting", Toast.LENGTH_SHORT).show()
                R.id.menu_logout -> {
                    Toast.makeText(this, "Log Out", Toast.LENGTH_SHORT).show()
                    performLogout()
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
        bottomNav.selectedItemId = R.id.nav_home
        /**
         * Hide n show mini_player
         **/
        viewmodel.isPlayingLiveData.observe(this){ isPlaying ->
            if (isPlaying) {
                updateMiniPlayer()
                mini_Play_Pause.setImageResource(R.drawable.ic_pause)
            }else{
                updateMiniPlayer()
                mini_Play_Pause.setImageResource(R.drawable.ic_play)
            }
        }

        /**
         *
         * */
        mini_Play_Pause.setOnClickListener {
            if(viewmodel.isPlayingLiveData.value == true){
                viewmodel.pause()
            }else{
                viewmodel.resume()
            }
        }

//        miniPlayerRoot.setOnClickListener{
//            val currentTitle = viewmodel.currentTitleLiveData.value ?: "None"
//            val currentImageRes = viewmodel.currentImageResLiveData.value ?: R.drawable.ic_music
//            val currentAudioRes = viewmodel.currentAudioResLiveData
//
//            if (currentAudioRes != null) {
//                val playerFragment = PlayerMusicFragment.newInstance(currentTitle, currentImageRes, currentAudioRes)
//                supportFragmentManager.beginTransaction()
//                    .replace(R.id.fragment_container, playerFragment)
//                    .addToBackStack(null)
//                    .commit()
//            } else {
//                // Có thể hiển thị thông báo nếu không có bài hát nào đang phát
//                Log.w("MainActivity", "Mini-player clicked but no song is currently loaded.")
//            }
//        }
    }


    // Không dùng
    private fun showPopUpMenu(v: View){
        val popup = PopupMenu(this, v)
        popup.menuInflater.inflate(R.menu.menu_setting, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId){
                R.id.menu_profile -> {
                    Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.menu_setting ->{
                    Toast.makeText(this, "Setting", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.menu_logout -> {
                    Toast.makeText(this, "Log out", Toast.LENGTH_SHORT).show()
                    performLogout()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun performLogout(){
        auth.signOut()
        Toast.makeText(this, "Log out success!", Toast.LENGTH_SHORT).show()
        Log.d("MainActivity", "User logged out. Navigating to Login.")
        navigateToLogin()
    }

    fun replaceFragment(fragment: Fragment, addToBackStack: Boolean){
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_container,fragment)
        if(addToBackStack){
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }

    /**
     *  triển khai các hàm interface FragmentNavigator
     */
    override fun navigateToLogin(){
        replaceFragment(com.example.music.fragments.LoginFragment(), false)
    }

    override fun navigateToRegister() {
        replaceFragment(com.example.music.fragments.SignUpFragment(),true)
    }

    override fun navigateToHome() {
        replaceFragment(com.example.music.fragments.HomeFragment(),false)
    }
    // Xử lý nút Back của hệ thống
    override fun onBackPressed() {
        // Nếu có Fragment trong Back Stack, pop nó ra
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            // Nếu không còn Fragment nào trong Back Stack, để hệ thống xử lý (thoát ứng dụng)
            super.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        updateMiniPlayer()
    }

    private fun updateMiniPlayer(){
        val isPlaying = MusicPlayerManager.currentAudioRes != null
        val isPlayerFragment = supportFragmentManager.findFragmentById(R.id.fragment_container) is PlayerMusicFragment
         if (isPlaying == !isPlayerFragment) {
             miniPlayerContainer.visibility = View.VISIBLE
         }else{
             miniPlayerContainer.visibility = View.GONE
         }
    }

    fun showMiniPlayer (show: Boolean){ miniPlayerContainer.visibility = if(show) View.VISIBLE else View.GONE }
    fun hideMainToolbar(){ mainToolbar.visibility = View.GONE }
    fun showMainToolbar(){ mainToolbar.visibility = View.VISIBLE }
    fun hideAvatar() {avatarImage.visibility = View.GONE}
    fun showAvatar (){avatarImage.visibility = View.VISIBLE}
    fun hideBottomNav(){ bottomNav.visibility = View.GONE }
    fun showBottomNav(){ bottomNav.visibility = View.VISIBLE }

}
