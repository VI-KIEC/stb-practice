package com.example.asyncpractice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.example.asyncpractice.databinding.ActivityRxBinding
import com.jakewharton.rxrelay3.PublishRelay
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.concurrent.TimeUnit

class RxActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRxBinding
    private val disposables = CompositeDisposable()
    private val queryRelay = PublishRelay.create<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRxBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loadButton.setOnClickListener { load() }
        binding.searchEdit.doAfterTextChanged { text ->
            queryRelay.accept(text?.toString().orEmpty())
        }

        disposables.add(
            queryRelay
                .debounce(300, TimeUnit.MILLISECONDS)
                .distinctUntilChanged()
                .switchMap { query ->
                    Single.fromCallable { FakeRepository.searchBlocking(query) }
                        .subscribeOn(Schedulers.io())
                        .toObservable()
                }
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { list -> binding.searchResultText.text = "検索結果:\n" + list.joinToString("\n") },
                    { e -> binding.searchResultText.text = "エラー: ${e.message}" }
                )
        )
        binding.loadButton.requestFocus()
    }

    private fun load() {
        val shouldFail = binding.failCheck.isChecked
        binding.progress.isVisible = true
        binding.resultText.text = ""
        disposables.add(
            Single.fromCallable { FakeRepository.loadBlocking(shouldFail) }
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { list ->
                        binding.progress.isVisible = false
                        binding.resultText.text = list.joinToString("\n")
                    },
                    { e ->
                        binding.progress.isVisible = false
                        binding.resultText.text = "エラー: ${e.message}"
                    }
                )
        )
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
    }
}
