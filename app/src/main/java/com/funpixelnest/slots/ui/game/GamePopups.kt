package com.funpixelnest.slots.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.funpixelnest.slots.ui.common.CoinIcon
import com.funpixelnest.slots.ui.common.formatCompact
import com.funpixelnest.slots.ui.skin.Skin
import com.funpixelnest.slots.ui.flow.RewardClaimDialog
import com.funpixelnest.slots.ui.skin.SkinButton
import com.funpixelnest.slots.ui.skin.SkinDialog
import com.funpixelnest.slots.ui.skin.SkinTone
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.funpixelnest.slots.data.AppGraph
import com.funpixelnest.slots.data.ThemeAssets
import com.funpixelnest.slots.engine.Features
import com.funpixelnest.slots.engine.PayLineDef
import com.funpixelnest.slots.engine.PlayerRules
import com.funpixelnest.slots.engine.ThemeConfig
import com.funpixelnest.slots.engine.WinTier
import com.funpixelnest.slots.ui.common.AssetImage
import com.funpixelnest.slots.ui.common.formatCoins
import com.funpixelnest.slots.ui.common.outlinedText
import com.funpixelnest.slots.ui.common.themeFont
import kotlinx.coroutines.delay

@Composable
fun GamePopups(graph: AppGraph, vm: GameViewModel, assets: ThemeAssets) {
    val font = themeFont(assets.config.id)
    when (val p = vm.popup) {
        null -> Unit
        is Popup.BigWin -> {
            val title = when (p.tier) {
                WinTier.HUGE -> "HUGE WIN!"
                WinTier.MEGA -> "MEGA WIN!"
                else -> "BIG WIN!"
            }
            // every Nth close of a big win popup shows an interstitial (Remote Config)
            val close = remember(p) { { vm.dismissPopup(); graph.interstitials.onBigWinClose() } }
            LaunchedEffect(p) { graph.analytics.log("big_win", "tier" to p.tier.name, "coins" to p.coins) }
            AutoDismiss(3500, close)
            PopupFrame(title, close, tone = SkinTone.Gold, sunburst = true) {
                com.funpixelnest.slots.ui.skin.BigCoin(Modifier.size(64.dp))
                CountingGold(p.coins, 46.sp)
                Text("COINS", style = outlinedText(14.sp, Skin.TextSoft).copy(letterSpacing = 3.sp))
            }
        }
        is Popup.Jackpot -> RewardClaimDialog(
            graph, "${p.win.tier.label} Jackpot", "Congratulations!", p.win.coins, alreadyGranted = true,
        ) { vm.syncCoins(); vm.dismissPopup() }
        is Popup.BonusWin -> RewardClaimDialog(graph, p.title, "Bonus complete", p.coins, alreadyGranted = true) {
            vm.syncCoins(); vm.dismissPopup()
        }
        is Popup.FreeSpins -> {
            AutoDismiss(3000, vm::dismissPopup)
            PopupFrame("Free Spins", vm::dismissPopup, tone = SkinTone.Green, sunburst = true) {
                com.funpixelnest.slots.ui.skin.GoldDisplay("${p.count}", 84.sp)
                Text("FREE GAMES WON", style = outlinedText(14.sp, Skin.Gold).copy(shadow = null, letterSpacing = 2.sp))
            }
        }
        is Popup.FreeSpinsDone -> {
            // every Nth close of the free spins win popup shows an interstitial (Remote Config)
            val close = remember(p) { { vm.dismissPopup(); graph.interstitials.onFreeSpinsWinClose() } }
            LaunchedEffect(p) { graph.analytics.log("free_spins_win", "coins" to p.coins) }
            AutoDismiss(4000, close)
            PopupFrame("Free Spins Over", close, tone = SkinTone.Green, sunburst = true) {
                Text("You won", style = outlinedText(14.sp, Skin.TextSoft).copy(shadow = null))
                com.funpixelnest.slots.ui.skin.BigCoin(Modifier.size(56.dp))
                CountingGold(p.coins, 40.sp)
                SkinButton("CONTINUE", Modifier.fillMaxWidth().height(48.dp), tone = SkinTone.Gold) { close() }
            }
        }
        is Popup.LevelUp -> RewardClaimDialog(
            graph, "Level Up!", "You reached level ${p.level}", p.reward, alreadyGranted = true,
            extra = {
                if (p.betUnlocked) Text("Higher bets unlocked", style = outlinedText(13.sp, Skin.Sapphire).copy(shadow = null))
                p.machines.forEach { Text("New machine: $it", style = outlinedText(13.sp, Skin.Emerald).copy(shadow = null)) }
            },
        ) { granted ->
            vm.syncCoins(); vm.dismissPopup()
            // every Nth close of the level-up popup shows an interstitial (not right after a rewarded video)
            graph.interstitials.onLevelUpClose(watchedVideo = granted > p.reward)
            graph.analytics.log("level_up", "level" to p.level)
        }
        Popup.NoCoins -> {
            // free refill once every few hours; otherwise only with a video (or the store)
            val now = remember { System.currentTimeMillis() }
            val free = remember { graph.player.freeRefillReady(now) }
            RewardClaimDialog(
                graph, "Out of Coins",
                if (free) "Here's a refill to keep playing" else "Watch a video for a refill",
                com.funpixelnest.slots.engine.Economy.refill(graph.player.level),
                freeCollect = free,
                extra = {
                    Spacer(Modifier.height(10.dp))
                    SkinButton("VISIT STORE", Modifier.fillMaxWidth().height(42.dp), tone = SkinTone.Glass, textSize = 13.sp) {
                        vm.dismissPopup(); graph.openStore()
                    }
                },
            ) { granted ->
                if (free && granted > 0) graph.player.lastFreeRefillAt = now
                vm.syncCoins(); vm.dismissPopup()
            }
        }
        Popup.Info -> PayTablePopup(assets, vm.session::coinsFor, vm.totalBet, vm.session.linesCount, vm::dismissPopup)
        Popup.Settings -> SettingsPopup(graph, assets, null, vm::dismissPopup)
    }
}

@Composable
private fun AutoDismiss(ms: Long, onDismiss: () -> Unit) {
    LaunchedEffect(Unit) { delay(ms); onDismiss() }
}

@Composable
private fun CountingText(target: Long, style: androidx.compose.ui.text.TextStyle) {
    var shown by remember { mutableLongStateOf(0L) }
    LaunchedEffect(target) {
        val steps = 40
        for (i in 1..steps) { shown = target * i / steps; delay(30) }
    }
    Text(formatCoins(shown), style = style)
}

@Composable
private fun CountingGold(target: Long, size: androidx.compose.ui.unit.TextUnit) {
    var shown by remember { mutableLongStateOf(0L) }
    LaunchedEffect(target) {
        val steps = 40
        for (i in 1..steps) { shown = target * i / steps; delay(30) }
    }
    com.funpixelnest.slots.ui.skin.GoldDisplay(formatCoins(shown), size)
}

/** Dimmed backdrop + skin dialog that pops in with a spring. */
@Composable
fun PopupFrame(
    title: String,
    onDismiss: () -> Unit,
    tone: SkinTone = SkinTone.Red,
    sunburst: Boolean = false,
    widthFraction: Float = 0.9f,
    heightFraction: Float? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scale = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0x8C3C28A0), Color(0xE604041E))))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        SkinDialog(
            title,
            Modifier.fillMaxWidth(widthFraction)
                .let { if (heightFraction != null) it.fillMaxHeight(heightFraction) else it }
                .scale(scale.value)
                .clickable(remember { MutableInteractionSource() }, null) { /* swallow */ },
            tone = tone, sunburst = sunburst, onClose = onDismiss,
        ) {
            Column(
                Modifier.then(if (heightFraction != null) Modifier.fillMaxHeight() else Modifier),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun PayTablePopup(assets: ThemeAssets, coinsFor: (Long) -> Long, totalBet: Long, lines: Int, onDismiss: () -> Unit) {
    val cfg = assets.config
    PopupFrame("PAYTABLE", onDismiss, tone = SkinTone.Purple, widthFraction = 0.94f, heightFraction = 0.82f) {
        Text("$lines ways · pays left to right · total bet ${formatCoins(totalBet)}", style = outlinedText(12.sp, Skin.TextSoft))
        Features.forTheme(cfg.id)?.let { f ->
            Column(
                Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp)).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("★ ${f.title.uppercase()} ★", style = outlinedText(15.sp, Color(0xFF7CF29A)))
                Text(f.blurb, style = outlinedText(12.sp, Skin.TextSoft))
            }
        }
        val rows = payRows(cfg)
        LazyVerticalGrid(
            GridCells.Fixed(2), Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(rows) { r ->
                Row(
                    Modifier.background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp)).padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AssetImage(assets, cfg.symbols[r.symbol].image, Modifier.size(58.dp))
                    Column(Modifier.padding(start = 6.dp)) {
                        r.pays.forEach { (count, pay) ->
                            Row {
                                Text("$count× ", style = outlinedText(13.sp, Skin.TextSoft))
                                Text(formatCompact(coinsFor(pay.toLong())), style = outlinedText(13.sp, Skin.GoldLight))
                            }
                        }
                    }
                }
            }
        }
        val rules = buildList {
            if (cfg.wildId >= 0) add("WILD substitutes for all symbols except scatter (not on reel 1).")
            cfg.scatterPays.forEach { s ->
                add("${s.count} SCATTERS anywhere: " + listOfNotNull(
                    s.freeSpins.takeIf { it > 0 }?.let { "$it free spins" },
                    s.pay.takeIf { it > 0 }?.let { "${formatCoins(coinsFor(it.toLong()))} coins" },
                ).joinToString(" + "))
            }
        }
        rules.forEach { Text(it, style = outlinedText(12.sp, Skin.GoldLight)) }
    }
}

private data class PayRow(val symbol: Int, val pays: List<Pair<Int, Int>>)

/** "N of a kind" pays per symbol from the base pay table (left-aligned runs of one symbol). */
private fun payRows(cfg: ThemeConfig): List<PayRow> {
    val bySymbol = HashMap<Int, MutableList<Pair<Int, Int>>>()
    for (p: PayLineDef in cfg.payTable) {
        val s = p.line.firstOrNull() ?: continue
        if (s < 0) continue
        val run = p.line.takeWhile { it == s }.size
        if (p.line.drop(run).any { it >= 0 }) continue
        bySymbol.getOrPut(s) { ArrayList() }.add(run to p.pay)
    }
    return bySymbol.entries.sortedByDescending { e -> e.value.maxOf { it.second } }
        .map { PayRow(it.key, it.value.sortedByDescending { p -> p.first }) }
}

/** Sound / music toggles; used in the lobby and in every machine. */
@Composable
fun SettingsPopup(graph: AppGraph, @Suppress("UNUSED_PARAMETER") assets: ThemeAssets, @Suppress("UNUSED_PARAMETER") art: String?, onDismiss: () -> Unit) {
    var sound by remember { mutableStateOf(graph.player.soundOn) }
    var music by remember { mutableStateOf(graph.player.musicOn) }
    var haptics by remember { mutableStateOf(graph.player.hapticsOn) }
    PopupFrame("SETTINGS", onDismiss, tone = SkinTone.Purple, widthFraction = 0.82f) {
        Toggle("Sound", sound) { sound = it; graph.sound.setSound(it) }
        Toggle("Music", music) { music = it; graph.sound.setMusic(it) }
        Toggle("Vibration", haptics) { haptics = it; graph.player.hapticsOn = it; if (it) graph.haptics.play(com.funpixelnest.slots.audio.Haptic.Medium) }
        Spacer(Modifier.height(4.dp))
        val ctx = androidx.compose.ui.platform.LocalContext.current
        fun open(url: String) = runCatching {
            ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkinButton("PRIVACY POLICY", Modifier.weight(1f).height(40.dp), tone = SkinTone.Blue, textSize = 12.sp) { open(com.funpixelnest.slots.data.Links.PRIVACY) }
            SkinButton("TERMS", Modifier.weight(1f).height(40.dp), tone = SkinTone.Blue, textSize = 12.sp) { open(com.funpixelnest.slots.data.Links.TERMS) }
        }
        if (graph.adManager.privacyOptionsRequired) {
            SkinButton("AD PRIVACY OPTIONS", Modifier.fillMaxWidth().height(40.dp), tone = SkinTone.Purple, textSize = 12.sp) { graph.adManager.showPrivacyOptions() }
        }
        SkinButton("DONE", Modifier.width(160.dp).height(46.dp), tone = SkinTone.Green, onClick = onDismiss)
        Text("FunPixel Slots ${com.funpixelnest.slots.BuildConfig.VERSION_NAME} · For entertainment only · No real money gambling", style = outlinedText(10.sp, Skin.TextSoft).copy(shadow = null))
    }
}

/** Pill switch in the skin colours. */
@Composable
private fun Toggle(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    val knob by animateFloatAsState(if (on) 1f else 0f, label = "knob")
    Row(
        Modifier.clickable { onChange(!on) }.padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = outlinedText(18.sp), modifier = Modifier.width(110.dp))
        Box(
            Modifier.width(64.dp).height(32.dp)
                .background(Skin.goldBorder, RoundedCornerShape(50))
                .padding(2.dp)
                .background(if (on) Color(0xFF16A34A) else Color(0xFF3A1B5C), RoundedCornerShape(50))
                .padding(3.dp),
        ) {
            Box(
                Modifier.offset(x = 32.dp * knob).size(26.dp)
                    .background(Skin.goldFill, CircleShape)
            )
        }
        Text(if (on) "ON" else "OFF", style = outlinedText(15.sp, if (on) Skin.GoldLight else Color.Gray), modifier = Modifier.padding(start = 8.dp))
    }
}
