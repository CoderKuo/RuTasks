package com.dakuo.rutasks.task.bean

import com.dakuo.rutasks.task.bean.agent.ITaskAgent
import com.dakuo.rutasks.task.bean.reward.ITaskReward
import org.bukkit.entity.Player

data class Task(
    val objectives: List<TaskObjective>,
    val rewards: List<ITaskReward>,
    val agent: List<ITaskAgent>,
    val repeatable: Boolean,
    val displayName:String
) {

    fun sendReward(player: Player) {
        rewards.forEach {
            it.send(player)
        }
    }


}
