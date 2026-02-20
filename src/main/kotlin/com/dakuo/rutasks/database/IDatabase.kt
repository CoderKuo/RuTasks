package com.dakuo.rutasks.database

import com.dakuo.rutasks.task.data.PlayerTaskData
import com.dakuo.rutasks.task.data.TaskData
import com.dakuo.rutasks.task.data.TaskGoalData
import com.dakuo.rutasks.task.data.TaskStatus
import org.bukkit.entity.Player
import taboolib.module.database.Table
import java.util.concurrent.ConcurrentHashMap
import javax.sql.DataSource

interface IDatabase {

    val playerTable: Table<*, *>

    val playerGoalTable: Table<*, *>

    val dataSource: DataSource


    fun getPlayerData(player: Player): PlayerTaskData {
        // 查询 player 表获取基本的任务数据
        val taskDataList = playerTable.select(dataSource) {
            where {
                "player_uuid" eq player.uniqueId.toString()
            }
        }.map {
            TaskData(
                getInt("id"),
                getString("player_uuid"),
                getString("task_id"),
                TaskStatus.fromStatusCode(getInt("status")),
                getString("start_at").toLong(),
                getString("complete_at").toLong(),
                null
            )
        }

        // 使用任务 ID 关联任务目标数据
        val taskGoalDataMap = taskDataList.map { taskData ->
            // 查询 player_goal 表获取任务目标数据
            val goals = playerGoalTable.select(dataSource) {
                where {
                    "task_data_id" eq taskData.id
                }
            }.map {
                getString("objective") to TaskGoalData(getString("goal"), getObject("record"))
            }.associate { it }.let { ConcurrentHashMap(it) }  // 使用 goal 作为 key

            // 将目标数据存入 TaskData 中
            taskData.goalData = goals

            taskData
        }

        // 按照 taskId 分组任务数据
        val groupedTasks = taskGoalDataMap.groupBy { it.taskId }.mapValues { it.value.toMutableList() }

        // 返回 PlayerTaskData，将任务数据按 taskId 分组放入 ConcurrentHashMap 中
        return PlayerTaskData(player.uniqueId.toString(), ConcurrentHashMap(groupedTasks))
    }


}