package com.dakuo.rutasks.task.objective.mm

import com.dakuo.rutasks.task.objective.Dependency
import com.dakuo.rutasks.task.objective.IObjective
import ink.ptms.um.event.MobDeathEvent
import org.bukkit.entity.Player

@Dependency("MythicMobs")
object IMythicKill : IObjective<MobDeathEvent>() {

    override val name: String = "mythic kill"
    override val event: Class<MobDeathEvent> = MobDeathEvent::class.java


    init {
        handler {
            it.killer as? Player
        }
        addCondition("id") { event, taskObjective ->
            event.mob.id == taskObjective.getConditionString("id")
        }

        addGoalVariable("amount", GoalVariableFun(init = {
            0
        }, check = { _, value, option ->
            value.toString().toInt() >= option.objective.goals.get("amount").toString().toInt()
        }) { _, value ->
            value.toString().toInt() + 1
        })
    }
}