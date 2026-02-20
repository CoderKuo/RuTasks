package com.dakuo.rutasks

import taboolib.common.platform.Plugin
import taboolib.common.platform.function.info
import taboolib.module.configuration.Config
import taboolib.module.configuration.Configuration

object RuTasks : Plugin() {

    @Config
    lateinit var config:Configuration

    override fun onEnable() {
        info("Successfully running RuTasks!")
    }
}