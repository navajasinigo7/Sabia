package com.navajas.sabia.data

import android.content.Context
import androidx.core.content.edit

class ProgresoLocalRepository(context: Context) {
    private val preferences = context.getSharedPreferences(
        "sabia_progreso",
        Context.MODE_PRIVATE
    )

    fun getCompletedLessonIds(): Set<String> =
        preferences.getStringSet("completed_lesson_ids", emptySet())
            ?.toSet()
            ?: emptySet()

    fun setCompletedLessonIds(ids: Set<String>) {
        preferences.edit {
            putStringSet("completed_lesson_ids", ids)
        }
    }

    fun getCoins(): Int =
        preferences.getInt("monedas", 0)

    fun setCoins(coins: Int) {
        preferences.edit {
            putInt("monedas", coins)
        }
    }

    fun getCompletedTestBlockIds(): Set<String> =
        preferences.getStringSet("completed_test_block_ids", emptySet())
            ?.toSet()
            ?: emptySet()

    fun setCompletedTestBlockIds(ids: Set<String>) {
        preferences.edit {
            putStringSet("completed_test_block_ids", ids)
        }
    }

    fun getBlockTestResult(blockId: Long): Pair<Int, Int>? {
        val aciertos = preferences.getInt("test_${blockId}_aciertos", -1)
        val total = preferences.getInt("test_${blockId}_total", -1)
        return if (aciertos >= 0 && total >= 0) aciertos to total else null
    }

    fun setBlockTestResult(blockId: Long, aciertos: Int, total: Int) {
        preferences.edit {
            putInt("test_${blockId}_aciertos", aciertos)
            putInt("test_${blockId}_total", total)
        }
    }
}
