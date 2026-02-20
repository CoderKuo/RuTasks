package com.dakuo.rutasks.command

import taboolib.common.platform.command.*

@CommandHeader("rutask", aliases = ["rt","rtask"])
object CommandHandler {

    @CommandBody
    val main = mainCommand {
        createHelper()
    }

    @CommandBody(aliases = ["任务"])
    val task = subCommand {

        player("玩家名") {

            literal("info","信息"){

            }

        }

    }



}