package com.zjyc.cqs.feature.schedule.ui

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.view.animation.ScaleAnimation
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.zjyc.cqs.MyApplication
import com.zjyc.cqs.R
import com.zjyc.cqs.databinding.ActivityMatchDetailBinding
import com.zjyc.cqs.domain.model.Match
import com.zjyc.cqs.domain.repository.NotificationRepository
import com.zjyc.cqs.feature.main.MainActivity
import com.zjyc.cqs.feature.message.ui.MessageActivity
import com.zjyc.cqs.feature.schedule.viewmodel.MatchDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MatchDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchDetailBinding
    private val viewModel: MatchDetailViewModel by viewModels()
    private val matchId by lazy { intent.getStringExtra("matchId")!! }
    private val dateFmt = SimpleDateFormat("MM月dd日 HH:mm", Locale.getDefault())

    @Inject lateinit var notificationRepository: NotificationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatchDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.recyclerTimeline.layoutManager = LinearLayoutManager(this)

        viewModel.loadMatch(matchId)
        viewModel.startScorePolling(matchId)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    state.match?.let { bindMatch(it) }
                    binding.fabFavorite.setImageResource(
                        if (state.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                    )
                }
            }
        }

        binding.fabFavorite.setOnClickListener { animateFab(); viewModel.toggleFavorite(matchId, "me") }
        binding.btnReserve.setOnClickListener { doReserve() }
    }

    private fun bindMatch(match: Match) {
        binding.collapsingToolbar.title = "${match.homeTeamName} vs ${match.awayTeamName}"
        binding.ivHomeTeam.load(match.homeTeamLogo) { crossfade(true); placeholder(R.drawable.ic_launcher_background) }
        binding.ivAwayTeam.load(match.awayTeamLogo) { crossfade(true); placeholder(R.drawable.ic_launcher_background) }
        when (match.status) {
            "finished" -> {
                binding.tvScore.text = "${match.homeScore} - ${match.awayScore}"
                binding.tvStatus.text = "✅ 已结束"
                binding.btnReserve.visibility = View.GONE
            }
            "ongoing" -> {
                binding.tvScore.text = "${match.homeScore} - ${match.awayScore}"
                binding.tvStatus.text = "🔴 进行中"
                binding.btnReserve.visibility = View.GONE
            }
            else -> {
                binding.tvScore.text = dateFmt.format(Date(match.startTime))
                binding.tvStatus.text = "🔵 未开始  📍 ${match.venueName}"
                binding.btnReserve.visibility = View.VISIBLE
            }
        }
    }

    private fun doReserve() {
        val match = viewModel.uiState.value.match ?: return
        val title = "预约成功"
        val content = "【吴越杯】${match.homeTeamName} vs ${match.awayTeamName}，${dateFmt.format(Date(match.startTime))}，${match.venueName}，请准时观赛！"

        lifecycleScope.launch {
            notificationRepository.addNotification(title, content, match.id)
        }

        showReservationNotification(match, content)
        Toast.makeText(this, "预约成功", Toast.LENGTH_SHORT).show()
        showReservationSuccessDialog(match, content)

        binding.btnReserve.isEnabled = false
        binding.btnReserve.text = "已预约"
    }

    private fun showReservationSuccessDialog(match: Match, content: String) {
        AlertDialog.Builder(this)
            .setTitle("预约成功")
            .setMessage(content)
            .setPositiveButton("更多操作") { _, _ ->
                showReservationMenu(match)
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    private fun showReservationMenu(match: Match) {
        PopupMenu(this, binding.btnReserve).apply {
            menu.add(Menu.NONE, 1, Menu.NONE, "查看消息")
            menu.add(Menu.NONE, 2, Menu.NONE, "继续浏览赛程")
            menu.add(Menu.NONE, 3, Menu.NONE, "返回首页")
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        startActivity(Intent(this@MatchDetailActivity, MessageActivity::class.java))
                        true
                    }
                    2 -> {
                        finish()
                        true
                    }
                    3 -> {
                        startActivity(Intent(this@MatchDetailActivity, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        })
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }

    private fun showReservationNotification(match: Match, content: String) {
        val intent = Intent(this, MatchDetailActivity::class.java).apply {
            putExtra("matchId", match.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            match.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, MyApplication.MATCH_REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("预约成功")
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(this).notify(match.id.hashCode(), notification)
        }
    }

    private fun animateFab() {
        val anim = ScaleAnimation(1f, 1.3f, 1f, 1.3f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f, ScaleAnimation.RELATIVE_TO_SELF, 0.5f).apply {
            duration = 150; repeatCount = 1; repeatMode = ScaleAnimation.REVERSE
        }
        binding.fabFavorite.startAnimation(anim)
    }

    override fun onSupportNavigateUp(): Boolean { onBackPressedDispatcher.onBackPressed(); return true }
}
