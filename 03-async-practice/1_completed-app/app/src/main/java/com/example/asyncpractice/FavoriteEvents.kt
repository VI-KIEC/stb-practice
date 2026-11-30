package com.example.asyncpractice

import com.jakewharton.rxrelay3.BehaviorRelay
import com.jakewharton.rxrelay3.PublishRelay
import io.reactivex.rxjava3.core.Observable

object FavoriteEvents {

    private val countRelay = BehaviorRelay.createDefault(0)
    private val eventRelay = PublishRelay.create<String>()

    val count: Observable<Int> = countRelay.hide()
    val lastEvent: Observable<String> = eventRelay.hide()

    fun increment() {
        val next = countRelay.value!! + 1
        countRelay.accept(next)
        eventRelay.accept("${next}回目のお気に入り")
    }
}
