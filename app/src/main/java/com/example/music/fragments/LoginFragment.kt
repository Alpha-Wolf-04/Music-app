package com.example.music.fragments

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.music.R
import com.example.music.activities.FragmentNavigator
import com.example.music.activities.MainActivity
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var auth: FirebaseAuth
    private lateinit var editTextEmail: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSignUp: TextView
    private var navigator: FragmentNavigator? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is FragmentNavigator) {
            navigator = context
        } else {
            throw RuntimeException("$context must implement FragmentNavigator")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        editTextEmail =view.findViewById(R.id.editTextEmailAddress);
        editTextPassword = view.findViewById(R.id.editTextPassword);
        btnLogin = view.findViewById(R.id.btnLogin)
        btnSignUp = view.findViewById(R.id.btnSignUp)
        progressBar = view.findViewById(R.id.progress_bar)


        val activity = activity as? MainActivity
        activity?.hideMainToolbar()
        activity?.hideBottomNav()

        btnLogin.setOnClickListener {
            performLogin()
        }
        btnSignUp.setOnClickListener{
            navigator?.navigateToRegister()
        }

    }

    private fun performLogin(){
        val email = editTextEmail.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        if (email.isEmpty()){
            editTextEmail.error = "Email không được để trống"
            editTextEmail.requestFocus()
            return
        }

        if (password.isEmpty()){
            editTextPassword.error = "Password không được để trống"
            editTextPassword.requestFocus()
            return
        }

        if(password.length < 6 ){
            editTextPassword.error = "Mật khẩu phải có ít nhất 6 kí tự"
            editTextPassword.requestFocus()
            return
        }


        progressBar.visibility = View.VISIBLE
        btnLogin.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()){ task->
                progressBar.visibility = View.GONE
                btnLogin.isEnabled = true

                if (task.isSuccessful){
                    Toast.makeText(requireContext(), "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                    navigator?.navigateToHome()
                }else{
                    val errorMessage = task.exception?.message?: "Lỗi"
                    Toast.makeText(requireContext(), "Đăng nhập thất bại : $errorMessage",Toast.LENGTH_SHORT).show()
                }
            }
    }

    override fun onDetach() {
        super.onDetach()
        navigator = null
    }
}
