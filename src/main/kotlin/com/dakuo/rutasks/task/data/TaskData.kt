package com.dakuo.rutasks.task.data

import java.util.concurrent.ConcurrentHashMap

data class TaskData(
    val id: Int? = null,
    val uuid: String,
    val taskId: String,
    var status: TaskStatus,
    val startAt: Long,
    var completeAt: Long?,
    var goalData: ConcurrentHashMap<String, TaskGoalData>?
)
