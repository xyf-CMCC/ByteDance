package com.example.first.viewmodel

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.first.data.UserRepository
import com.example.first.model.User

/**
 * 用户ViewModel
 * 连接UI和数据层，处理用户数据的业务逻辑
 */
class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UserRepository = UserRepository(application)
    private val handler = Handler(Looper.getMainLooper())
    
    // 用户列表LiveData
    val usersLiveData: MutableLiveData<List<User>> = MutableLiveData()
    
    // 加载状态LiveData
    val loadingLiveData: MutableLiveData<Boolean> = MutableLiveData(false)
    
    // 错误信息LiveData
    val errorLiveData: MutableLiveData<String> = MutableLiveData()
    
    // 刷新状态LiveData
    val isRefreshing: MutableLiveData<Boolean> = MutableLiveData(false)
    
    /**
     * 加载所有用户
     */
    fun loadAllUsers() {
        loadingLiveData.value = true
        isRefreshing.value = true
        
        Thread {
            try {
                val users = repository.getAllUsers()
                // 先按特别关注状态排序，再按关注时间排序
                val sortedUsers = users.sortedWith(compareBy(
                    { !it.isSpecialFollowed },  // 特别关注排在前面
                    { -it.followTime }           // 关注时间倒序
                ))
                
                handler.post {
                    usersLiveData.value = sortedUsers
                    loadingLiveData.value = false
                    isRefreshing.value = false
                }
            } catch (e: Exception) {
                handler.post {
                    errorLiveData.value = "加载用户列表失败: ${e.message}"
                    loadingLiveData.value = false
                    isRefreshing.value = false
                }
            }
        }.start()
    }
    
    /**
     * 添加用户
     */
    fun addUser(user: User) {
        Thread {
            try {
                repository.addUser(user)
                handler.post {
                    loadAllUsers()  // 重新加载列表
                }
            } catch (e: Exception) {
                handler.post {
                    errorLiveData.value = "添加用户失败: ${e.message}"
                }
            }
        }.start()
    }
    
    /**
     * 删除用户（取关）
     */
    fun deleteUser(id: String) {
        Thread {
            try {
                repository.deleteUser(id)
                handler.post {
                    loadAllUsers()  // 重新加载列表
                }
            } catch (e: Exception) {
                handler.post {
                    errorLiveData.value = "删除用户失败: ${e.message}"
                }
            }
        }.start()
    }
    
    /**
     * 设置特别关注
     */
    fun setSpecialFollowed(id: String, isSpecialFollowed: Boolean) {
        Thread {
            try {
                repository.setSpecialFollowed(id, isSpecialFollowed)
                handler.post {
                    loadAllUsers()  // 重新加载列表
                }
            } catch (e: Exception) {
                handler.post {
                    errorLiveData.value = "设置特别关注失败: ${e.message}"
                }
            }
        }.start()
    }
    
    /**
     * 设置用户备注
     */
    fun setUserRemark(id: String, remark: String) {
        Thread {
            try {
                repository.setUserRemark(id, remark)
                handler.post {
                    loadAllUsers()  // 重新加载列表
                }
            } catch (e: Exception) {
                handler.post {
                    errorLiveData.value = "设置备注失败: ${e.message}"
                }
            }
        }.start()
    }
    
    /**
     * 初始化模拟数据
     */
    fun initMockData() {
        Thread {
            try {
                // 先检查是否已有数据
                val existingUsers = repository.getAllUsers()
                if (existingUsers.isEmpty()) {
                    repository.addMockData(getApplication())
                    handler.post {
                        loadAllUsers()  // 加载模拟数据
                    }
                }
            } catch (e: Exception) {
                handler.post {
                    errorLiveData.value = "初始化数据失败: ${e.message}"
                }
            }
        }.start()
    }
}
