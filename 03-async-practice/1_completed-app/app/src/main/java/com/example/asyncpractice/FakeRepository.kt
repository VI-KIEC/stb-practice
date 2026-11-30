package com.example.asyncpractice

import kotlinx.coroutines.delay

object FakeRepository {

    private val titles = listOf(
        "朝のニュース", "世界の天気", "映画: 夜明け前", "料理の時間",
        "スポーツ中継", "音楽ライブ", "ドキュメンタリー", "アニメ劇場"
    )

    fun loadBlocking(shouldFail: Boolean): List<String> {
        Thread.sleep(1000)
        if (shouldFail) throw IllegalStateException("取得に失敗しました")
        return titles
    }

    suspend fun loadSuspend(shouldFail: Boolean): List<String> {
        delay(1000)
        if (shouldFail) throw IllegalStateException("取得に失敗しました")
        return titles
    }

    fun searchBlocking(query: String): List<String> {
        Thread.sleep(500)
        return titles.filter { it.contains(query) }
    }
}
