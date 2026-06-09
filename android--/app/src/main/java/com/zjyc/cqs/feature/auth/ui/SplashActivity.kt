package com.zjyc.cqs.feature.auth.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.zjyc.cqs.core.datastore.TokenDataStore
import com.zjyc.cqs.databinding.ActivitySplashBinding
import com.zjyc.cqs.feature.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    @Inject lateinit var tokenDataStore: TokenDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivLogo.animate()
            .scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(800)
            .withEndAction {
                lifecycleScope.launch {
                    delay(500)
                    val dest = if (tokenDataStore.getToken() != null) MainActivity::class.java else LoginActivity::class.java
                    startActivity(Intent(this@SplashActivity, dest))
                    finish()
                }
            }.start()
    }
}
