package com.example.mvpmvi

import com.jakewharton.rxrelay3.BehaviorRelay
import com.jakewharton.rxrelay3.PublishRelay
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Scheduler
import io.reactivex.rxjava3.disposables.CompositeDisposable

data class ProgramListState(
    val loading: Boolean = false,
    val programs: List<Program> = emptyList(),
    val error: String? = null
)

sealed class ProgramListAction {
    object Load : ProgramListAction()
    data class Select(val program: Program) : ProgramListAction()
}

sealed class ProgramListEffect {
    data class ShowSelected(val program: Program) : ProgramListEffect()
}

class ProgramListStore(
    private val repo: ProgramRepository,
    private val ioScheduler: Scheduler,
    private val uiScheduler: Scheduler
) {
    private val stateRelay = BehaviorRelay.createDefault(ProgramListState())
    private val effectRelay = PublishRelay.create<ProgramListEffect>()
    private val disposables = CompositeDisposable()

    val state: Observable<ProgramListState> = stateRelay.hide()
    val effect: Observable<ProgramListEffect> = effectRelay.hide()

    fun dispatch(action: ProgramListAction) {
        when (action) {
            is ProgramListAction.Load -> load()
            is ProgramListAction.Select ->
                effectRelay.accept(ProgramListEffect.ShowSelected(action.program))
        }
    }

    private fun load() {
        updateState { it.copy(loading = true, error = null) }
        disposables.add(
            repo.load()
                .subscribeOn(ioScheduler)
                .observeOn(uiScheduler)
                .subscribe(
                    { list -> updateState { it.copy(loading = false, programs = list) } },
                    { e -> updateState { it.copy(loading = false, error = e.message ?: "エラー") } }
                )
        )
    }

    private fun updateState(reducer: (ProgramListState) -> ProgramListState) {
        stateRelay.accept(reducer(stateRelay.value!!))
    }

    fun clear() {
        disposables.clear()
    }
}
