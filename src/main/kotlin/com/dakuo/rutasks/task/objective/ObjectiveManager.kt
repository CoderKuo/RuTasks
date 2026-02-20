package com.dakuo.rutasks.task.objective

import com.dakuo.rutasks.command.Reload
import com.dakuo.rutasks.command.ReloadFunction
import com.dakuo.rutasks.task.TaskManager
import com.dakuo.rutasks.task.data.TaskDataManager
import com.dakuo.rutasks.task.data.TaskStatus
import com.dakuo.rutasks.utils.replaceArgs
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import taboolib.common.LifeCycle
import taboolib.common.io.runningClassesWithoutLibrary
import taboolib.common.platform.Awake
import taboolib.common.platform.function.registerBukkitListener
import taboolib.common.platform.function.submit
import taboolib.library.reflex.ReflexClass
import taboolib.platform.util.asLangText
import java.util.*
import java.util.concurrent.ConcurrentHashMap

@Reload
object ObjectiveManager {

    private val map = ConcurrentHashMap<String, IObjective<Any>>()

    @Awake(LifeCycle.LOAD)
    @ReloadFunction(priority = -1)
    fun load() {
        map.clear()

        runningClassesWithoutLibrary.filter {
            it.superclass == ReflexClass.Companion.of(IObjective::class.java) && it.isSingleton()
        }.filter {
            !it.hasAnnotation(Dependency::class.java) || it.getAnnotation(Dependency::class.java).properties()
                .get("plugin").toString().let {
                    Bukkit.getPluginManager().getPlugin(it) != null
                }
        }.forEach {
            (it.getInstance() as? IObjective<Any>)?.also {
                it.using = false
                map.put(it.name, it)
            }
        }

    }

    fun getObjective(name: String): IObjective<Any>? {
        return map.get(name)
    }

    fun register(objective: IObjective<Any>) {
        if (objective.isListener) {
            registerBukkitListener(objective.event) {
                if (objective.using) {
                    objective.handler.apply(it)?.run {
                        if (objective.isAsync) {
                            submit(async = objective.isAsync) {
                                handlerEvent(this@run, it, objective)
                            }
                        } else {
                            handlerEvent(this@run, it, objective)
                        }
                    }
                }
            }
        } else {
            if (objective.isTickable) {
                submit(async = true, period = 1) {

                }
            }
        }
    }

    fun handlerEvent(player: Player, event: Any, objective: IObjective<Any>) {
        val tasksFromObjective = TaskDataManager.getData(player).getTasksFromObjective(objective)
        tasksFromObjective.forEach {
            val check = objective.check(event, it.first, it.second)
            if (check) {
                // 触发任务完毕
                it.first.status = TaskStatus.COMPLETE
                it.first.completeAt = Date().time
                val task = TaskManager.getTaskFromId(it.first.taskId) ?: return
                task.sendReward(player)

                player.asLangText("task.complete").replaceArgs("name" to task.displayName).also {
                    player.sendMessage(it)
                }


            }
        }
    }


}
