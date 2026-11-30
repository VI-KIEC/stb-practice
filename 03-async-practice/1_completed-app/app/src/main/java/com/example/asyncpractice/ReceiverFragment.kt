package com.example.asyncpractice

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.asyncpractice.databinding.FragmentReceiverBinding
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable

class ReceiverFragment : Fragment(R.layout.fragment_receiver) {

    private val disposables = CompositeDisposable()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentReceiverBinding.bind(view)

        disposables.add(
            FavoriteEvents.count
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe { binding.countText.text = "お気に入り数: $it" }
        )
        disposables.add(
            FavoriteEvents.lastEvent
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe { binding.lastEventText.text = it }
        )
    }

    override fun onDestroyView() {
        disposables.clear()
        super.onDestroyView()
    }
}
