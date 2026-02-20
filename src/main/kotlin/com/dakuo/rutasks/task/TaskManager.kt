package com.dakuo.rutasks.task

import com.dakuo.rutasks.command.Reload
import com.dakuo.rutasks.command.ReloadFunction
import com.dakuo.rutasks.task.bean.Task
import com.dakuo.rutasks.task.bean.TaskObjective
import com.dakuo.rutasks.task.bean.TaskYamlParse
import com.dakuo.rutasks.task.objective.IObjective
import com.dakuo.rutasks.task.objective.ObjectiveManager
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake
import taboolib.common.platform.function.debug
import taboolib.common.platform.function.getDataFolder
import taboolib.common.platform.function.info
import taboolib.common.platform.function.releaseResourceFile
import taboolib.module.configuration.Configuration
import taboolib.module.configuration.util.mapSection
import java.io.File
import java.util.concurrent.ConcurrentHashMap

@Reload
object TaskManager {

    private val map = ConcurrentHashMap<String, Task>()


    @Awake(LifeCycle.LOAD)
    @ReloadFunction
    fun load() {
        File(getDataFolder(), "tasks").apply {
            if (!exists()) {
                releaseResourceFile("tasks/Example.yml")
            }
        }.walk().filter { !it.isDirectory && it.extension == "yml" }.forEach { it ->
            map.putAll(Configuration.loadFromFile(it).mapSection {
                TaskYamlParse.parse(it)
            })
            info("任务文件 ${it.nameWithoutExtension} 已加载")
        }
        map.forEach {
            it.value.objectives.forEach {
                ObjectiveManager.register(it.objective)

            }
        }

    }

    fun getTaskFromId(id: String): Task? {
        return map.get(id)
    }

    fun getObjective(id: String, objective: IObjective<*>): List<TaskObjective>? {
        return map.get(id)?.objectives?.filter {
            it.objective == objective
        }
    }

}