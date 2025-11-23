package com.example.first.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.first.databinding.ItemUserBinding
import com.example.first.model.User

/**
 * 用户列表适配器
 */
class UserAdapter(
    private val onRemarkClick: (User) -> Unit,
    private val onMoreClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root)
    
    // 使用DiffUtil来优化列表更新
    private var users: List<User> = emptyList()
    
    inner class UserDiffCallback(private val oldList: List<User>, private val newList: List<User>) : androidx.recyclerview.widget.DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size
        
        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].id == newList[newItemPosition].id
        }
        
        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemUserBinding.inflate(layoutInflater, parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        
        // 设置用户名
        holder.binding.userNickname.text = user.nickname
        
        // 设置特别关注标记
        if (user.isSpecialFollowed) {
            holder.binding.specialFollowTag.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.specialFollowTag.visibility = android.view.View.GONE
        }
        
        // 设置备注
        if (user.remark.isNotEmpty()) {
            holder.binding.userRemark.text = user.remark
            holder.binding.userRemark.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.userRemark.visibility = android.view.View.GONE
        }
        
        // 设置在线状态
        if (user.isOnline) {
            holder.binding.onlineIndicator.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.onlineIndicator.visibility = android.view.View.GONE
        }
        
        // 设置关注时长
        holder.binding.followDuration.text = user.followDuration
        
        // 设置点击事件
        holder.binding.remarkButton.setOnClickListener {
            onRemarkClick(user)
        }
        
        holder.binding.moreButton.setOnClickListener {
            onMoreClick(user)
        }
    }

    override fun getItemCount(): Int {
        return users.size
    }

    // 使用DiffUtil更新数据，优化性能
    fun updateData(newUsers: List<User>) {
        val diffCallback = UserDiffCallback(users, newUsers)
        val diffResult = androidx.recyclerview.widget.DiffUtil.calculateDiff(diffCallback)
        this.users = newUsers
        diffResult.dispatchUpdatesTo(this)
    }
}