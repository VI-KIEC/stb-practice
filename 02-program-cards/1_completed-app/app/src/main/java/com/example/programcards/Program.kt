package com.example.programcards

data class Program(
    val id: Int,
    val title: String,
    val channel: Int,
    val time: String,
    val progress: Float,
    val description: String
)

object DummyData {
    private val titles = listOf(
        "朝のニュース", "世界の天気", "映画: 夜明け前", "料理の時間", "スポーツ中継",
        "音楽ライブ", "ドキュメンタリー", "アニメ劇場", "クイズ番組", "旅の記録"
    )

    val programs: List<Program> = List(20) { index ->
        Program(
            id = index + 1,
            title = "${titles[index % titles.size]} #${index + 1}",
            channel = (index % 8) + 1,
            time = "%02d:00".format((index + 6) % 24),
            progress = (index % 5) / 4f,
            description = "これは番組 ${index + 1} のダミー説明文です。"
        )
    }

    fun findById(id: Int): Program? = programs.firstOrNull { it.id == id }
}
