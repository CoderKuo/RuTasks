package com.dakuo.rutasks.task.bean.reward

import org.bukkit.entity.Player
import taboolib.common.platform.function.warning
import taboolib.library.configuration.ConfigurationSection

interface ITaskReward {
    val option: ConfigurationSection

    fun send(player: Player)


    companion object {
        @JvmStatic
        fun build(option: ConfigurationSection): ITaskReward? {
            return when (option.getString("type")) {
                "command", "cmd" -> CommandReward(option)
                else -> {
                    warning("奖励配置错误 ${option.name}")
                    null
                }
            }
        }

    }
}