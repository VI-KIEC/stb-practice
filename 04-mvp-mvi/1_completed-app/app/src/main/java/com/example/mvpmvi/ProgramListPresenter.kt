package com.example.mvpmvi

import io.reactivex.rxjava3.core.Scheduler
import io.reactivex.rxjava3.disposables.CompositeDisposable

interface ProgramListView {
    fun showLoading()
    fun showPrograms(list: List<Program>)
    fun showError(message: String)
    fun showSelected(program: Program)
}

class ProgramListPresenter(
    private val repo: ProgramRepository,
    private val ioScheduler: Scheduler,
    private val uiScheduler: Scheduler
) {
    private var view: ProgramListView? = null
    private val disposables = CompositeDisposable()

    fun attach(view: ProgramListView) {
        this.view = view
    }

    fun detach() {
        disposables.clear()
        view = null
    }

    fun onLoad() {
        view?.showLoading()
        disposables.add(
            repo.load()
                .subscribeOn(ioScheduler)
                .observeOn(uiScheduler)
                .subscribe(
                    { list -> view?.showPrograms(list) },
                    { e -> view?.showError(e.message ?: "エラー") }
                )
        )
    }

    fun onProgramSelected(program: Program) {
        view?.showSelected(program)
    }
}
