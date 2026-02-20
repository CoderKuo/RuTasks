package com.dakuo.rutasks.task.data

import com.dakuo.rutasks.database.DataManager
import com.dakuo.rutasks.task.TaskManager
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object TaskDataManager {

    private val cache = ConcurrentHashMap<UUID, PlayerTaskData>()


    fun load() {

    }

    private fun initData(player: Player): PlayerTaskData {
        return DataManager.getPlayerData(player)
    }

    fun getData(player: Player): PlayerTaskData {
        return cache.computeIfAbsent(player.uniqueId) {
            initData(player)
        }
    }

    fun startTask(player: Player, taskId: String) {
        getData(player).tasks.put(taskId,TaskManager.getTaskFromId(taskId))
    }

    fun getTaskFromObjective(player: Player){

    }

    fun isStart(player: Player, taskId: String): Boolean {
        return !cache.get(player.uniqueId)?.getDataByTaskId(taskId)?.filter {
            it.status == TaskStatus.INCOMPLETE
        }.isNullOrEmpty()
    }

}