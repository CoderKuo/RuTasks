package com.dakuo.rutasks.task.objective.bukkit

import com.dakuo.rutasks.task.objective.IObjective
import org.bukkit.event.player.AsyncPlayerChatEvent
import taboolib.module.configuration.util.getStringColored

object IPlayerChat : IObjective<AsyncPlayerChatEvent>() {
    override val name: String = "player chat"
    override val event: Class<AsyncPlayerChatEvent> = AsyncPlayerChatEvent::class.java


    init {
        handler {
            it.player
        }
        addCondition("message") { event, option ->
            event.message == option.objective.conditions.get("message").toString()
        }
    }


}