package com.example.first

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.first.adapter.UserAdapter
import com.example.first.databinding.ActivityFollowListBinding
import com.example.first.model.User
import com.example.first.viewmodel.UserViewModel

/**
 * 关注列表页面Activity
 */
class FollowListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFollowListBinding
    private lateinit var viewModel: UserViewModel
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFollowListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 设置沉浸式边缘
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) {
            v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 初始化ViewModel
        viewModel = ViewModelProvider(this)[UserViewModel::class.java]

        // 初始化适配器
        adapter = UserAdapter(
            onRemarkClick = { user -> showRemarkDialog(user) },
            onMoreClick = { user -> showMoreOptionsDialog(user) }
        )
        
        // 初始化RecyclerView
        binding.userRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.userRecyclerView.adapter = adapter

        // 设置下拉刷新
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadAllUsers()
        }

        // 观察数据变化
        observeData()

        // 初始化数据
        viewModel.initMockData()
        loadUsers()
    }

    private fun setupRecyclerView() {
        // 初始空列表
        adapter = UserAdapter(
            onRemarkClick = { user -> showRemarkDialog(user) },
            onMoreClick = { user -> showMoreOptionsDialog(user) }
        )

        binding.userRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@FollowListActivity)
            adapter = this@FollowListActivity.adapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadUsers()
        }
    }

    private fun observeData() {
        // 观察用户列表数据
        viewModel.usersLiveData.observe(this) { users ->
            binding.swipeRefreshLayout.isRefreshing = false
            
            // 更新适配器数据
            adapter.updateData(users)

            // 显示或隐藏空状态
            updateEmptyState(users.isEmpty())
        }

        // 观察加载状态
        viewModel.loadingLiveData.observe(this) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
        
        // 观察错误信息
        viewModel.errorLiveData.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }
        
        // 观察刷新状态
        viewModel.isRefreshing.observe(this) {
            binding.swipeRefreshLayout.isRefreshing = it
        }
    }

    private fun loadUsers() {
        viewModel.loadAllUsers()
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.userRecyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    // 显示备注对话框
    private fun showRemarkDialog(user: User) {
        // 创建输入框
        val input = EditText(this)
        input.hint = "请输入备注信息"
        input.setText(user.remark)
        input.setPadding(16, 16, 16, 16)
        
        // 创建对话框
        AlertDialog.Builder(this)
            .setTitle("设置备注")
            .setView(input)
            .setPositiveButton("确定") { dialog, _ ->
                val remark = input.text.toString().trim()
                viewModel.setUserRemark(user.id, remark)
                Toast.makeText(
                    this,
                    if (remark.isEmpty()) "已清除备注" else "备注设置成功",
                    Toast.LENGTH_SHORT
                ).show()
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .create()
            .show()
    }

    // 显示更多选项对话框
    private fun showMoreOptionsDialog(user: User) {
        val items = arrayOf(
            if (user.isSpecialFollowed) "取消特别关注" else "设为特别关注",
            "取关"
        )
        
        AlertDialog.Builder(this)
            .setTitle("操作选项")
            .setItems(items) { dialog, which ->
                when (which) {
                    0 -> {
                        // 设置/取消特别关注
                        viewModel.setSpecialFollowed(user.id, !user.isSpecialFollowed)
                        Toast.makeText(
                            this,
                            if (user.isSpecialFollowed) "已取消特别关注" else "已设为特别关注",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    1 -> {
                        // 显示取关确认对话框
                        showUnfollowConfirmDialog(user)
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .create()
            .show()
    }
    
    // 显示取关确认对话框
    private fun showUnfollowConfirmDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("确认取关")
            .setMessage("确定要取关 ${user.username} 吗？")
            .setPositiveButton("确定") { dialog, _ ->
                viewModel.deleteUser(user.id)
                Toast.makeText(this, "已取关 ${user.username}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .create()
            .show()
    }
}
