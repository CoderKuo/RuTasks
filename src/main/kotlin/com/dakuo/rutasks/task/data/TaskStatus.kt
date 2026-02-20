package com.dakuo.rutasks.task.data

enum class TaskStatus(val statusCode: Int) {
    INCOMPLETE(0),  // 未完成
    COMPLETE(1),    // 完成
    FAILED(2),      // 失败
    CANCELED(3);    // 取消

    // 根据状态值获取对应的枚举实例
    companion object {
        fun fromStatusCode(statusCode: Int): TaskStatus {
            return values().find { it.statusCode == statusCode }
                ?: throw IllegalArgumentException("Unknown status code: $statusCode")
        }
    }

    // 重写toString方法，提供中文显示
    override fun toString(): String {
        return when (this) {
            INCOMPLETE -> "未完成"
            COMPLETE -> "完成"
            FAILED -> "失败"
            CANCELED -> "取消"
        }
    }
}
