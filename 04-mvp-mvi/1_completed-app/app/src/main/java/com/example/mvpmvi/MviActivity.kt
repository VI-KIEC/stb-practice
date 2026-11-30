package com.example.mvpmvi

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mvpmvi.databinding.ActivityProgramListBinding
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers

class MviActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgramListBinding
    private val store = ProgramListStore(
        FakeProgramRepository,
        Schedulers.io(),
        AndroidSchedulers.mainThread()
    )
    private val adapter = ProgramAdapter { program ->
        store.dispatch(ProgramListAction.Select(program))
    }
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgramListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.titleText.text = "MVI版"
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.reloadButton.setOnClickListener { store.dispatch(ProgramListAction.Load) }

        disposables.add(store.state.subscribe { state -> render(state) })
        disposables.add(
            store.effect.subscribe { effect ->
                when (effect) {
                    is ProgramListEffect.ShowSelected ->
                        Toast.makeText(this, "選択: ${effect.program.title}", Toast.LENGTH_SHORT).show()
                }
            }
        )
        store.dispatch(ProgramListAction.Load)
    }

    private fun render(state: ProgramListState) {
        binding.progress.isVisible = state.loading
        binding.errorText.isVisible = state.error != null
        binding.errorText.text = "エラー: ${state.error.orEmpty()}"
        adapter.submitList(state.programs)
    }

    override fun onDestroy() {
        disposables.clear()
        store.clear()
        super.onDestroy()
    }
}
