package com.dakuo.rutasks.database

import taboolib.common.platform.function.getDataFolder
import taboolib.module.database.ColumnTypeSQLite
import taboolib.module.database.Table
import taboolib.module.database.getHost
import java.io.File
import javax.sql.DataSource

class SQLiteHandler : IDatabase {

    val host = File(getDataFolder(), "data.db").getHost()

    override val playerTable: Table<*, *> = Table("t_player", host) {
        add {
            id()
        }
        add("player_uuid") {
            type(ColumnTypeSQLite.TEXT)
        }
        add("task_id") {
            type(ColumnTypeSQLite.TEXT)
        }
        // 0未完成 1完成 2失败 3取消
        add("status") {
            type(ColumnTypeSQLite.INTEGER)
        }
        add("start_at") {
            type(ColumnTypeSQLite.TEXT)
        }
        add("complete_at") {
            type(ColumnTypeSQLite.TEXT)
        }
        index("idx_uuid", listOf("player_uuid"))
    }
    override val playerGoalTable: Table<*, *> = Table("t_player_goal", host) {
        add {
            id()
        }
        add("task_data_id") {
            type(ColumnTypeSQLite.INTEGER)
        }
        add("objective") {
            type(ColumnTypeSQLite.TEXT)
        }
        add("goal") {
            type(ColumnTypeSQLite.TEXT)
        }
        add("record") {
            type(ColumnTypeSQLite.TEXT)
        }
        index("idx_task_data_id", listOf("task_data_id"))
    }
    override val dataSource: DataSource = host.createDataSource().apply {
        playerTable.createTable(this)
        playerGoalTable.createTable(this)
    }
}