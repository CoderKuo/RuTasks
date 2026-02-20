package com.dakuo.rutasks.task.bean

import com.dakuo.rutasks.task.objective.IObjective

data class TaskObjective(val objective: IObjective<Any>, val goal: Map<String, Any>, val condition: Map<String, Any>) {

    fun getConditionString(key: String): String? {
        return condition[key]?.toString()
    }

}