package com.dakuo.rutasks.task.data

import com.dakuo.rutasks.task.TaskManager
import com.dakuo.rutasks.task.bean.Task
import com.dakuo.rutasks.task.bean.TaskObjective
import com.dakuo.rutasks.task.objective.IObjective
import org.bukkit.ChatColor
import taboolib.common.platform.function.warning
import taboolib.module.chat.ComponentText
import taboolib.module.chat.Components
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ConcurrentHashMap

data class PlayerTaskData(
    val uuid: String,
    val tasks: ConcurrentHashMap<String, MutableList<TaskData>>,
    private val taskCache: ConcurrentHashMap<String, Task?> = ConcurrentHashMap()  // 缓存任务数据
) {

    fun startTask(taskId: String) {
        val task = TaskManager.getTaskFromId(taskId) ?: run { warning("没有找到id为 $taskId 的任务");return }
        task.objectives.map {
            it.objective
        }


        val taskData = TaskData(null, uuid.toString(), taskId, TaskStatus.INCOMPLETE, Date().time, null, null)

        tasks.getOrPut(taskId){
            mutableListOf()
        }.add(taskData)

    }

    // 根据任务 ID 获取任务数据
    fun getDataByTaskId(id: String): List<TaskData>? {
        return tasks[id]
    }


    // 根据目标获取任务数据和相关的 Objective 对象
    fun getTasksFromObjective(objective: IObjective<*>): List<Pair<TaskData, TaskObjective>> {
        val cachedTasks = mutableListOf<Pair<TaskData, TaskObjective>>()

        tasks.forEach { (taskId, taskList) ->
            // 只处理 INCOMPLETE 状态的任务
            taskList.filter { it.status == TaskStatus.INCOMPLETE }
                .forEach { taskData ->
                    // 使用缓存避免重复调用 TaskManager.getTaskFromId
                    val task = taskCache.computeIfAbsent(taskId) {
                        TaskManager.getTaskFromId(taskId)
                    }
                    // 如果任务对象存在并且任务包含该 objective，则获取相关 Objective
                    task?.objectives?.filter { it.objective == objective }?.forEach { taskObjective ->
                        cachedTasks.add(Pair(taskData, taskObjective))  // 返回 TaskData 和对应的 Objective 的配对
                    }
                }
        }
        return cachedTasks
    }

    fun generateTaskInfoInline(): ComponentText {
        val text = Components.empty()

        tasks.forEach { (taskId, taskList) ->
            taskList.forEach { taskData ->
                // 获取任务的基本信息
                val task = TaskManager.getTaskFromId(taskId) ?: return@forEach // 如果缓存中没有该任务，则跳过

                val taskName = task.displayName
                val status = taskData.status
                val startAt = taskData.startAt
                val completeAt = taskData.completeAt ?: "未完成"
                val goalData = taskData.goalData

                // 构建任务信息
                val taskInfo = buildString {
                    append("任务ID: ").append(taskId).append("\n")
                    append("任务名称: ").append(taskName).append("\n")
                    append("状态: ").append(status).append("\n")
                    append("开始时间: ").append(formatTime(startAt)).append("\n")
                    append("完成时间: ").append(completeAt).append("\n")

                    // 任务目标
                    goalData?.let {
                        append("任务目标:\n")
                        it.forEach { (key, goal) ->
                            append("  - ").append(key).append(": ").append(goal.toString()).append("\n")
                        }
                    }
                }

                // 拼接任务信息文本，使用不同颜色来增强可读性
                text.append(
                    Components.empty()
                        .append(ChatColor.GREEN.toString() + "任务ID: " + ChatColor.YELLOW + taskId + " | ")
                        .append(ChatColor.GREEN.toString() + "任务名称: " + ChatColor.AQUA + taskName + " | ")
                        .append(ChatColor.GREEN.toString() + "状态: " + ChatColor.RED + status.name)
                        .hoverText(taskInfo.toString())
                ).append("\n")
            }
        }

        return text
    }


    fun PlayerTaskData.generateTaskInfo(): List<String> {
        val taskInfoList = mutableListOf<String>()

        tasks.forEach { (taskId, taskList) ->
            taskList.forEach { taskData ->
                // 获取任务的基本信息
                val task = TaskManager.getTaskFromId(taskId) ?: return@forEach // 如果缓存中没有该任务，则跳过

                val taskName = task.displayName
                val status = taskData.status
                val startAt = taskData.startAt
                val completeAt = taskData.completeAt ?: "未完成"
                val goalData = taskData.goalData

                // 基本任务信息
                val taskInfo = buildString {
                    append("${ChatColor.GREEN}任务ID: ${ChatColor.YELLOW}$taskId\n")
                    append("${ChatColor.GREEN}任务名称: ${ChatColor.AQUA}$taskName\n")
                    append("${ChatColor.GREEN}状态: ${ChatColor.RED}$status\n")
                    append("${ChatColor.GREEN}开始时间: ${ChatColor.YELLOW}${formatTime(startAt)}\n")
                    append("${ChatColor.GREEN}完成时间: ${ChatColor.YELLOW}$completeAt\n")

                    // 任务目标
                    goalData?.let {
                        append("${ChatColor.GREEN}任务目标:\n")
                        it.forEach { (key, goal) ->
                            append("  ${ChatColor.YELLOW}- ${ChatColor.WHITE}$key: ${ChatColor.GOLD}$goal\n")
                        }
                    }
                }

                // 将该任务信息添加到结果列表
                taskInfoList.add(taskInfo)
            }
        }

        return taskInfoList
    }

    private fun formatTime(time: Long): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date(time))
    }
}
