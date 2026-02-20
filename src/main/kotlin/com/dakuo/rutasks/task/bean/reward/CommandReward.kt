package com.dakuo.rutasks.task.bean.reward

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import taboolib.expansion.dispatchCommandAsOp
import taboolib.library.configuration.ConfigurationSection
import taboolib.module.chat.colored
import taboolib.module.configuration.util.getStringListColored
import taboolib.platform.compat.replacePlaceholder

class CommandReward(override val option: ConfigurationSection) : ITaskReward {

    private val commands = option.getStringListColored("cmd").map {
        Command(it)
    }

    override fun send(player: Player) {
        commands.forEach {
            it.execute(player)
        }
    }


    class Command(rawCmd: String) {
        private var mode: CommandMode
        private var cmd: String

        init {
            val matchResult = regex.find(rawCmd.trim())
            if (matchResult != null) {
                mode = CommandMode.valueOf(matchResult.groupValues[1].uppercase())
                cmd = matchResult.groupValues[2]
            } else {
                mode = CommandMode.PLAYER
                cmd = rawCmd.trim()
            }
        }

        fun execute(player: Player) {
            mode.execute(player, cmd.replace("{player}", player.name).replacePlaceholder(player).colored())
        }

        companion object {
            @JvmStatic
            val regex = "\\[(.*?)\\]\\s*(.*)".toRegex()
        }
    }

    interface CommandExecutor {
        fun execute(player: Player, cmd: String)
    }

    enum class CommandMode : CommandExecutor {
        PLAYER {
            override fun execute(player: Player, cmd: String) {
                player.performCommand(cmd)
            }
        },
        OP {
            override fun execute(player: Player, cmd: String) {
                player.dispatchCommandAsOp(cmd)
            }
        },
        CONSOLE {
            override fun execute(player: Player, cmd: String) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd)
            }
        };
    }
}