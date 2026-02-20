package com.dakuo.rutasks.utils

object LangUtils {


}

/**
 * 替换字符串中的变量
 * "你好 %name%"
 * 如果%前有\则不替换
 */
fun String.replaceArgs(args: Map<String, String>): String {
    val regex = """(?<!\\)%(\w+)%""".toRegex()  // 这个正则表达式确保不匹配前有反斜杠的%变量%
    return this.replace(regex) { matchResult ->
        val key = matchResult.groupValues[1]
        args[key] ?: matchResult.value  // 如果args中没有对应的key，就保持原样
    }
}

fun String.replaceArgs(vararg pairs:Pair<String,String>):String{
    return this.replaceArgs(pairs.toMap())
}
