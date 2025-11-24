package com.lsh.information.activity

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.lsh.information.R
import com.lsh.information.data.sp.PrefUtil

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val ivAvatar = findViewById<ImageView>(R.id.iv_avatar)
        val tvName = findViewById<TextView>(R.id.tv_name)
        val tvSig = findViewById<TextView>(R.id.tv_sig)

        // 头像请自行替换资源，这里使用项目内的默认 launcher，建议替换为圆形图片资源或使用 Glide/Coil 做圆角处理
        // 示例： ivAvatar.setImageResource(R.drawable.your_avatar)
        ivAvatar.setImageResource(R.mipmap.ic_launcher_round)

        val name = PrefUtil.getName(this)
        tvName.text = if (name.isBlank()) "用户名" else name
        tvSig.text = PrefUtil.getSignature(this)

        // 每个条目整条点击
        findViewById<LinearLayout>(R.id.item_profile_info).setOnClickListener {
            Toast.makeText(this, "点击：个人信息", Toast.LENGTH_SHORT).show()
        }
        findViewById<LinearLayout>(R.id.item_history).setOnClickListener {
            Toast.makeText(this, "点击：浏览历史", Toast.LENGTH_SHORT).show()
        }
        findViewById<LinearLayout>(R.id.item_settings).setOnClickListener {
            Toast.makeText(this, "点击：设置", Toast.LENGTH_SHORT).show()
        }
        findViewById<LinearLayout>(R.id.item_about).setOnClickListener {
            Toast.makeText(this, "点击：关于我们", Toast.LENGTH_SHORT).show()
        }

        // 可点击头像编辑签名示例（未实现输入框，这里只是示例 Toast）
        ivAvatar.setOnClickListener {
            Toast.makeText(this, "头像点击（请替换为编辑签名或更换头像逻辑）", Toast.LENGTH_SHORT).show()
        }
    }
}