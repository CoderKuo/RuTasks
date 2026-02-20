package com.dakuo.rutasks.task.objective

import com.dakuo.rutasks.task.bean.TaskObjective
import com.dakuo.rutasks.task.data.TaskData
import com.dakuo.rutasks.task.data.TaskGoalData
import org.bukkit.entity.Player
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Function

/**
 * 任务目标
 */
abstract class IObjective<E : Any> {

    var using = false

    abstract val name: String

    abstract val event: Class<E>


    open var isListener = true

    open val isAsync = false

    open val isTickable = false


    var handler: Function<E, Player?> = Function {
        null
    }
        private set

    val conditions = ConcurrentHashMap<String, ConditionFun<E>>()

    val goals = ConcurrentHashMap<String, GoalVariableFun<E, Any>>()

    fun handler(handle: Function<E, Player?>) {
        this.handler = handle
    }


    fun addCondition(
        name: String,
        func: (event: E, taskObjective: TaskObjective) -> Boolean
    ) {
        conditions[name] = ConditionFun<E> { e, any ->
            func(e, any)
        }
    }

    fun addGoalVariable(name: String, goalVariableFun: GoalVariableFun<E, Any>) {
        goals[name] = goalVariableFun
    }

    fun check(event: E, taskData: TaskData, taskObjective: TaskObjective): Boolean {
        return if (conditions.all {
                it.value.value(event, taskObjective)
            }) {
            goals.forEach {
                if (taskData.goalData?.containsKey(it.key) == true) {
                    taskData.goalData?.put(it.key, TaskGoalData(it.key, it.value.init(event)))
                }
                it.value.add(event, taskData.goalData?.get(it.key)?.record)
            }
            goals.all {
                it.value.check(event, taskData.goalData?.get(it.key)?.record, taskObjective)
            }
        } else {
            false
        }
    }


    data class ConditionFun<T : Any>(val value: (T, TaskObjective) -> Boolean)

    data class GoalVariableFun<T : Any, E : Any>(
        val init: (T) -> E?,
        val check: (T, E?, TaskObjective) -> Boolean,
        val add: (T, E?) -> E
    )
}