package com.example.music.fragments

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import com.example.music.R
import com.example.music.activities.FragmentNavigator
import com.example.music.activities.MainActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.auth.FirebaseUser

class SplashFlagment : Fragment(R.layout.fragment_splash) {
    private lateinit var auth: FirebaseAuth
    private var navigator: FragmentNavigator? = null
    private lateinit var authStateListener: AuthStateListener

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is FragmentNavigator) {
            navigator = context
        } else {
            throw RuntimeException("$context must implement FragmentNavigator")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()

        authStateListener = AuthStateListener { firebaseAuth ->
            val user: FirebaseUser? = firebaseAuth.currentUser
            if (isAdded && navigator != null) { // Đảm bảo Fragment vẫn còn hợp lệ
                if (user != null) {
                    Log.d("SplashFragment", "User already logged in: ${user.uid}. Navigating to Home.")
                    navigator?.navigateToHome()
                } else {
                    Log.d("SplashFragment", "No user logged in. Navigating to Login.")
                    navigator?.navigateToLogin()
                }
            } else {
                Log.d("SplashFragment", "Listener triggered but Fragment not attached or navigator is null.")
            }
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        val activity = activity as? MainActivity
        activity?.supportActionBar?.hide()
        activity?.hideMainToolbar()
        activity?.hideBottomNav()


        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded && activity != null) {
                // **QUAN TRỌNG:** Ở đây chỉ điều hướng, không show lại UI.
                // UI sẽ được show lại bởi Fragment đích (HomeFragment/LoginFragment).
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    navigator?.navigateToHome()
                } else {
                    navigator?.navigateToLogin()
                }
            }
        }, 2000) //
    }

    override fun onStart() {
        super.onStart()
        auth.addAuthStateListener(authStateListener)
    }

    override fun onStop() {
        super.onStop()
        auth.removeAuthStateListener(authStateListener)
    }

    override fun onDetach() {
        super.onDetach()
        navigator = null
    }
}