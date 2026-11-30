package com.example.mvpmvi

import io.reactivex.rxjava3.core.Single

data class Program(val id: Int, val title: String)

interface ProgramRepository {
    fun load(): Single<List<Program>>
}

object FakeProgramRepository : ProgramRepository {

    var shouldFail: Boolean = false

    private val programs = listOf(
        Program(1, "朝のニュース"),
        Program(2, "世界の天気"),
        Program(3, "映画: 夜明け前"),
        Program(4, "料理の時間"),
        Program(5, "スポーツ中継"),
        Program(6, "音楽ライブ"),
        Program(7, "ドキュメンタリー"),
        Program(8, "アニメ劇場")
    )

    override fun load(): Single<List<Program>> =
        Single.fromCallable {
            Thread.sleep(800)
            if (shouldFail) throw IllegalStateException("取得に失敗しました")
            programs
        }
}
