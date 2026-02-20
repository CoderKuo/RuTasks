package com.dakuo.rutasks.database

import com.dakuo.rutasks.RuTasks
import taboolib.module.database.ColumnTypeSQL
import taboolib.module.database.Table
import taboolib.module.database.getHost
import javax.sql.DataSource

class MysqlHandler : IDatabase {

    val host = RuTasks.config.getHost("database.mysql")

    override val playerTable: Table<*, *> = Table("t_player", host) {
        add {
            id()
        }
        add("player_uuid") {
            type(ColumnTypeSQL.VARCHAR, 36)
        }
        add("task_id") {
            type(ColumnTypeSQL.INT, 11)
        }
        // 0未完成 1完成 2失败 3取消
        add("status") {
            type(ColumnTypeSQL.INT, 1)
        }
        add("start_at") {
            type(ColumnTypeSQL.VARCHAR, 255)
        }
        add("complete_at") {
            type(ColumnTypeSQL.VARCHAR, 255)
        }
        index("idx_uuid", listOf("player_uuid"))
    }
    override val playerGoalTable: Table<*, *> = Table("t_player_goal", host) {
        add {
            id()
        }
        add("task_data_id") {
            type(ColumnTypeSQL.INT, 11)
        }
        add("objective") {
            type(ColumnTypeSQL.VARCHAR,255)
        }
        add("goal") {
            type(ColumnTypeSQL.VARCHAR, 255)
        }
        add("record") {
            type(ColumnTypeSQL.VARCHAR, 255)
        }
        index("idx_task_data_id", listOf("task_data_id"))
    }
    override val dataSource: DataSource = host.createDataSource().apply {
        playerTable.createTable(this)
        playerGoalTable.createTable(this)
    }

}