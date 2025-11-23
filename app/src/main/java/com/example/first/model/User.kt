package com.example.first.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * 用户数据模型类
 * 包含用户基本信息、关注状态、特别关注状态等
 */
@Parcelize
data class User(
    // 用户唯一ID
    val id: String = UUID.randomUUID().toString(),
    // 用户名
    val username: String,
    // 用户昵称
    val nickname: String,
    // 头像资源ID（本地资源）
    val avatarResId: Int,
    // 备注信息
    var remark: String = "",
    // 是否特别关注
    var isSpecialFollowed: Boolean = false,
    // 关注时间（时间戳）
    val followTime: Long = System.currentTimeMillis(),
    // 是否在线
    var isOnline: Boolean = false,
    // 关注时长描述（用于UI展示）
    val followDuration: String = "刚刚关注"
) : Parcelable
