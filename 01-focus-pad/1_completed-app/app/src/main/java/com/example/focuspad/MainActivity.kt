package com.example.focuspad

import android.os.Bundle
import android.view.KeyEvent
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val pad = supportFragmentManager.findFragmentById(R.id.container) as? PadFragment
        pad?.showKey(keyCode)
        return super.onKeyDown(keyCode, event)
    }
}
