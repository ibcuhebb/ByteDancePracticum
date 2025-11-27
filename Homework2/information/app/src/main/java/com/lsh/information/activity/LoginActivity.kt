package com.lsh.information.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.lsh.information.data.database.AppDatabase
import com.lsh.information.R
import com.lsh.information.data.sp.PrefUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = AppDatabase.getInstance(applicationContext)

        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)
        val btnWeChat = findViewById<Button>(R.id.btn_wechat)
        val btnApple = findViewById<Button>(R.id.btn_apple)

        btnWeChat.setOnClickListener {
            Toast.makeText(this, "微信登录（示例）", Toast.LENGTH_SHORT).show()
        }

        btnApple.setOnClickListener {
            Toast.makeText(this, "Apple 登录（示例）", Toast.LENGTH_SHORT).show()
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text?.toString().orEmpty().trim()
            val pwd = etPassword.text?.toString().orEmpty()

            if (email.isBlank() || pwd.isBlank()) {
                Toast.makeText(this, "请输入邮箱和密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 在后台线程查询数据库
            lifecycleScope.launch {
                val user = withContext(Dispatchers.IO) { db.userDao().findByUsername(email) }
                if (user == null) {
                    // 用户不存在
                    Toast.makeText(this@LoginActivity, "用户不存在", Toast.LENGTH_SHORT).show()
                } else if (user.password != pwd) {
                    Toast.makeText(this@LoginActivity, "密码错误", Toast.LENGTH_SHORT).show()
                } else {
                    // 登录成功：保存用户名到 SharedPreferences 并跳转
                    PrefUtil.setName(this@LoginActivity, user.username)
                    // 可以预置签名或保持原有
                    startActivity(Intent(this@LoginActivity, ProfileActivity::class.java))
                    finish()
                }
            }
        }
    }
}