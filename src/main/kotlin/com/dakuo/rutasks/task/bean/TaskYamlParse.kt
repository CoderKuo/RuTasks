package com.dakuo.rutasks.task.bean

import com.dakuo.rutasks.task.bean.agent.ITaskAgent
import com.dakuo.rutasks.task.bean.reward.ITaskReward
import com.dakuo.rutasks.task.objective.ObjectiveManager
import taboolib.common.platform.function.warning
import taboolib.library.configuration.ConfigurationSection
import taboolib.module.configuration.ConfigSection
import taboolib.module.configuration.Configuration
import taboolib.module.configuration.util.getMap
import taboolib.module.configuration.util.getStringColored

object TaskYamlParse {


    fun parse(config: ConfigurationSection): Task {
        val objectives = (config.get("task") as ConfigSection).getKeys(false).mapNotNull {
            (config.get("task.$it") as ConfigSection).let {
                val objective = it.getString("objective")?.let {
                    ObjectiveManager.getObjective(it)?.also {
                        it.using = true

                    }
                } ?: run {
                    warning("没有找到名为 ${it.getString("objective")} 的任务目标")
                    return@mapNotNull null
                }
                val condition = it.getMap<String, String>("condition")
                val goal = it.getMap<String, String>("goal")
                TaskObjective(objective, goal, condition)
            }
        }
        val rewards = config.getMapList("rewards").mapNotNull {
            val section = Configuration.fromMap(it)
            ITaskReward.build(section)
        }
        val agent = config.getMapList("agent").mapNotNull {
            val section = Configuration.fromMap(it)
            ITaskAgent.build(section)
        }
        val repeatable = config.getBoolean("repeatable")
        val displayName = config.getStringColored("display_name") ?: config.name
        return Task(objectives, rewards, agent, repeatable,displayName)
    }

}