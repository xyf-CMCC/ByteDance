package com.example.first.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.first.model.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 用户数据仓库
 * 负责用户数据的本地存储和管理
 */
class UserRepository(context: Context) {
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val USERS_KEY = "followed_users"

    /**
     * 获取所有关注的用户列表
     */
    fun getAllUsers(): List<User> {
        val usersJson = sharedPreferences.getString(USERS_KEY, "[]")
        val type = object : TypeToken<List<User>>() {}.type
        return gson.fromJson(usersJson, type) ?: emptyList()
    }

    /**
     * 根据ID获取用户
     */
    fun getUserById(id: String): User? {
        val users = getAllUsers()
        return users.find { it.id == id }
    }

    /**
     * 添加用户
     */
    fun addUser(user: User) {
        val users = getAllUsers().toMutableList()
        // 检查是否已存在
        if (users.none { it.id == user.id }) {
            users.add(user)
            saveUsers(users)
        }
    }

    /**
     * 更新用户信息
     */
    fun updateUser(user: User) {
        val users = getAllUsers().toMutableList()
        val index = users.indexOfFirst { it.id == user.id }
        if (index != -1) {
            users[index] = user
            saveUsers(users)
        }
    }

    /**
     * 删除用户（取关）
     */
    fun deleteUser(id: String) {
        val users = getAllUsers().toMutableList()
        users.removeAll { it.id == id }
        saveUsers(users)
    }

    /**
     * 设置特别关注状态
     */
    fun setSpecialFollowed(id: String, isSpecialFollowed: Boolean) {
        val user = getUserById(id)
        if (user != null) {
            val updatedUser = user.copy(isSpecialFollowed = isSpecialFollowed)
            updateUser(updatedUser)
        }
    }

    /**
     * 设置用户备注
     */
    fun setUserRemark(id: String, remark: String) {
        val user = getUserById(id)
        if (user != null) {
            val updatedUser = user.copy(remark = remark)
            updateUser(updatedUser)
        }
    }

    /**
     * 保存用户列表到SharedPreferences
     */
    private fun saveUsers(users: List<User>) {
        val usersJson = gson.toJson(users)
        sharedPreferences.edit {
            putString(USERS_KEY, usersJson)
        }
    }

    /**
     * 添加模拟数据
     */
    fun addMockData(context: Context) {
        val users = mutableListOf<User>()
        val currentTime = System.currentTimeMillis()
        
        // 创建模拟用户数据
        users.add(User("1", "user1", "张三", 0, "老同学", true, currentTime - 600000, true)) // 特别关注+在线
        users.add(User("2", "user2", "李四", 0, "同事", true, currentTime - 1800000, false)) // 特别关注
        users.add(User("3", "user3", "王五", 0, "", false, currentTime - 3600000, true)) // 在线
        users.add(User("4", "user4", "赵六", 0, "好朋友", false, currentTime - 86400000, true)) // 在线
        users.add(User("5", "user5", "陈七", 0, "邻居", false, currentTime - 172800000, false))
        users.add(User("6", "user6", "林八", 0, "导师", true, currentTime - 259200000, false)) // 特别关注
        users.add(User("7", "user7", "黄九", 0, "客户", false, currentTime - 345600000, true)) // 在线
        users.add(User("8", "user8", "郑十", 0, "合作伙伴", false, currentTime - 432000000, false))
        users.add(User("9", "user9", "吴十一", 0, "家人", true, currentTime - 518400000, true)) // 特别关注+在线
        users.add(User("10", "user10", "郑十二", 0, "朋友", false, currentTime - 604800000, false))
        
        saveUsers(users)
    }
}
