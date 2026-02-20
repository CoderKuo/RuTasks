package com.dakuo.rutasks.task.bean.agent

import taboolib.library.configuration.ConfigurationSection

interface ITaskAgent {


    companion object{

        @JvmStatic
        fun build(option:ConfigurationSection):ITaskAgent?{
            return when(option.getString("type")){
                else->{
                    null
                }
            }
        }

    }

}