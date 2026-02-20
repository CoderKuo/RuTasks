package com.dakuo.rutasks.database

import com.dakuo.rutasks.RuTasks
import com.dakuo.rutasks.task.data.PlayerTaskData
import org.bukkit.entity.Player

object DataManager {

    val handler by lazy {
        when (RuTasks.config.getString("database.type")?.lowercase()) {
            "sqlite" -> SQLiteHandler()
            "mysql" -> MysqlHandler()
            else -> SQLiteHandler()
        }
    }


    fun getPlayerData(player: Player): PlayerTaskData {
        return handler.getPlayerData(player)
    }

}