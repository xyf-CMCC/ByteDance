package com.example.first

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // 直接跳转到关注列表页面
        startActivity(Intent(this, FollowListActivity::class.java))
        finish() // 结束当前Activity，避免返回
    }
}