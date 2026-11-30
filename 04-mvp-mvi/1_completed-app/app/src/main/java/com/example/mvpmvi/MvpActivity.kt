package com.example.mvpmvi

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mvpmvi.databinding.ActivityProgramListBinding
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.schedulers.Schedulers

class MvpActivity : AppCompatActivity(), ProgramListView {

    private lateinit var binding: ActivityProgramListBinding
    private val presenter = ProgramListPresenter(
        FakeProgramRepository,
        Schedulers.io(),
        AndroidSchedulers.mainThread()
    )
    private val adapter = ProgramAdapter { program -> presenter.onProgramSelected(program) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgramListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.titleText.text = "MVP版"
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.reloadButton.setOnClickListener { presenter.onLoad() }

        presenter.attach(this)
        presenter.onLoad()
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    override fun showLoading() {
        binding.progress.isVisible = true
        binding.errorText.isVisible = false
    }

    override fun showPrograms(list: List<Program>) {
        binding.progress.isVisible = false
        binding.errorText.isVisible = false
        adapter.submitList(list)
    }

    override fun showError(message: String) {
        binding.progress.isVisible = false
        binding.errorText.isVisible = true
        binding.errorText.text = "エラー: $message"
    }

    override fun showSelected(program: Program) {
        Toast.makeText(this, "選択: ${program.title}", Toast.LENGTH_SHORT).show()
    }
}
