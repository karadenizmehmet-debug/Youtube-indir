package com.karadeniz.indir

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.AnimatedVisibility
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

data class Guncelleme(val asama: Guncelleyici.Asama = Guncelleyici.Asama.YOK, val mesaj: String = "", val yuzde: Int = 0)

// Mehmet Karadeniz, 2026-2027
class MainActivity : ComponentActivity() {
    private val vm: MainVm by viewModels()
    private val ivm: InstaVm by viewModels()
    private val igClient by lazy { Ig.Client(this) }
    private val tab = mutableIntStateOf(0)
    private var guncel by mutableStateOf(Guncelleme())
    private lateinit var guncelleyici: Guncelleyici

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleShare(intent)
        enableEdgeToEdge()
        guncelleyici = Guncelleyici(this) { a, m, y -> guncel = Guncelleme(a, m, y) }
        setContent {
            var girisAcik by remember { mutableStateOf(false) }
            LaunchedEffect(vm.dark) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !vm.dark
                    isAppearanceLightNavigationBars = !vm.dark
                }
            }
            // İndirme sürerken geri tuşu ekranı yok edip indirmeyi kesmesin
            BackHandler(vm.busy || ivm.busy) { moveTaskToBack(true) }
            LaunchedEffect(vm.busy) { if (vm.busy) bildirimIzni() }
            CompositionLocalProvider(LocalRenk provides if (vm.dark) Gece else Gunduz) {
                Ekran(
                    vm, ivm, igClient, tab.intValue, { tab.intValue = it }, guncel, guncelleyici::dokun,
                    ::shareApp, ::openFile, ::shareFile, { girisAcik = true }
                )
                if (girisAcik) LoginDialog { girisAcik = false; ivm.refreshLogin(igClient) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        guncelleyici.bak()
    }

    override fun onDestroy() {
        guncelleyici.kapat()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    /** Android 13+ bildirim izni bir kez sorulur; verilmese de indirme sürer. */
    private fun bildirimIzni() {
        val prefs = getSharedPreferences("ayar", MODE_PRIVATE)
        if (Build.VERSION.SDK_INT < 33 || prefs.getBoolean("bildirimSoruldu", false)) return
        prefs.edit().putBoolean("bildirimSoruldu", true).apply()
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
    }

    private fun handleShare(i: Intent?) {
        if (i?.action != Intent.ACTION_SEND) return
        val text = i.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val link = MainVm.extractUrl(text) ?: return
        // Instagram fotoğraf gönderisi (/p/) görsel sekmesine, diğerleri video sekmesine
        if (link.contains("instagram.com") && Regex("/p/").containsMatchIn(link)) {
            ivm.linkDegis(link); tab.intValue = 1
        } else {
            vm.url = link; tab.intValue = 0
        }
    }

    private fun shareApp() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "İndir — YouTube, Instagram ve daha fazlasından video indir:\n" +
                    "https://github.com/karadenizmehmet-debug/youtube-indir/releases/latest"
            )
        }
        startActivity(Intent.createChooser(send, "Uygulamayı paylaş"))
    }

    private fun openFile(d: Done) {
        val i = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(d.uri, d.mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { startActivity(i) }
    }

    private fun shareFile(d: Done) {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = d.mime
            putExtra(Intent.EXTRA_STREAM, d.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(i, "Paylaş"))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Ekran(
    vm: MainVm, ivm: InstaVm, ig: Ig.Client, tab: Int, onTab: (Int) -> Unit,
    guncel: Guncelleme, onGuncelle: () -> Unit,
    onShareApp: () -> Unit, onOpen: (Done) -> Unit, onShareFile: (Done) -> Unit, onGiris: () -> Unit,
) {
    val r = LocalRenk.current
    // İndirme sürerken ekran kapanmasın
    val view = LocalView.current
    SideEffect { view.keepScreenOn = vm.busy || ivm.busy }
    val clip = LocalClipboardManager.current
    fun panodan(): String { val t = clip.getText()?.text.orEmpty(); return MainVm.extractUrl(t) ?: t.trim() }

    Column(Modifier.fillMaxSize().isikliZemin(r).imePadding()) {
        Column(Modifier.weight(1f).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Baslik(vm, onGuncelle, onShareApp)
            GuncellemeSeridi(guncel, onGuncelle)
            if (tab == 0) {
                BuyukDugme(
                    if (vm.mode == Mode.VIDEO) "Videoyu indir" else "Sesi indir",
                    if (vm.url.isBlank()) "Kopyalanan linkten" else "Aşağıdaki linkten",
                    vm.engineReady && !vm.updating, vm.busy, vm.progress, { vm.tekDokunus(clip.getText()?.text.orEmpty()) }, vm::cancel
                )
                // İndirme sırasında motorun ham satırları yerine halka konuşur
                if (!vm.busy) Text(vm.status, Modifier.fillMaxWidth(), color = if (vm.error) r.vurgu else r.soluk, fontSize = 15.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                LinkAlani(vm.url, "ya da linki buraya yapıştır", !vm.busy, { vm.url = it }, null, vm::download)
                Bolmeli(listOf("Video", "Ses (MP3)"), if (vm.mode == Mode.VIDEO) 0 else 1, !vm.busy) {
                    vm.mode = if (it == 0) Mode.VIDEO else Mode.AUDIO
                }
                if (vm.mode == Mode.VIDEO) {
                    Bolmeli(QUALITIES.map { if (it == 0) "En iyi" else "${it}p" }, QUALITIES.indexOf(vm.quality).coerceAtLeast(0), !vm.busy) {
                        vm.pickQuality(QUALITIES[it])
                    }
                }
                if (vm.done.isNotEmpty()) {
                    Bolum("İndirilenler")
                    Kart { vm.done.forEachIndexed { i, d -> if (i > 0) Cizgi(66); DosyaSatiri(d, onOpen, onShareFile) } }
                }
                Motor(vm)
            } else {
                InstaTab(ivm, ig, { ivm.linkDegis(panodan()) }, onGiris, onOpen, onShareFile)
            }
            Text("Yalnızca indirme hakkın olan içerikler için kullan.\n© Mehmet Karadeniz, 2026-2027",
                fontSize = 13.sp, lineHeight = 18.sp, color = r.soluk, modifier = Modifier.padding(4.dp, 4.dp, 4.dp, 20.dp))
        }
        // Başparmağın ulaştığı yer: ana düğme ve sekmeler
        Column(Modifier.fillMaxWidth()) {
            if (tab == 1) Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 10.dp)) {
                if (ivm.items.isEmpty()) AnaDugme(
                    if (ivm.url.isBlank()) "Yapıştır ve getir" else "Görselleri getir", true, ivm.busy, ivm.progress,
                    { if (ivm.url.isBlank()) ivm.linkDegis(panodan()); ivm.fetch(ig) }
                ) else AnaDugme(
                    if (ivm.selected.isEmpty()) "İndirmek için seç" else "${ivm.selected.size} öğeyi ZIP indir",
                    ivm.selected.isNotEmpty() && ivm.zipName.isNotBlank(), ivm.busy, ivm.progress, ivm::downloadZip
                )
            }
            if (!WindowInsets.isImeVisible) Row(Modifier.navigationBarsPadding().padding(start = 54.dp, end = 54.dp, bottom = 8.dp).fillMaxWidth()
                .cam(r.copy(kart = r.cubuk), 32).padding(5.dp)) {
                Sekme("Video ve ses", R.drawable.ios_video, tab == 0, Modifier.weight(1f)) { onTab(0) }
                Sekme("Instagram", R.drawable.ios_foto, tab == 1, Modifier.weight(1f)) { onTab(1) }
            }
        }
    }
}

@Composable
private fun Sekme(ad: String, ikon: Int, secili: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val r = LocalRenk.current
    val renk = if (secili) r.vurgu else r.soluk
    Column(
        modifier.height(52.dp).clip(RoundedCornerShape(26.dp)).background(if (secili) r.dolgu else Color.Transparent).semantics { selected = secili }
            .clickable(remember { MutableInteractionSource() }, null, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(ikon), null, tint = renk, modifier = Modifier.size(25.dp))
        Text(ad, fontSize = 11.sp, color = renk, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Baslik(vm: MainVm, onSurum: () -> Unit, onShareApp: () -> Unit) {
    val r = LocalRenk.current
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("İndir", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = r.yazi)
        // Sürüme dokununca güncelleme denetlenir
        Box(Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClickLabel = "Güncellemeyi denetle", onClick = onSurum).padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center) {
            Text("v${BuildConfig.VERSION_NAME}", fontSize = 14.sp, color = r.soluk)
        }
        Spacer(Modifier.weight(1f))
        YuvarlakDugme(if (vm.dark) R.drawable.ios_gunes else R.drawable.ios_ay, if (vm.dark) "Gündüz moduna geç" else "Gece moduna geç", vm::toggleDark)
        Spacer(Modifier.width(10.dp))
        YuvarlakDugme(R.drawable.ios_paylas, "Uygulamayı paylaş", onShareApp)
    }
}

@Composable
private fun GuncellemeSeridi(g: Guncelleme, onClick: () -> Unit) {
    if (g.asama == Guncelleyici.Asama.YOK) return
    val r = LocalRenk.current
    val hazir = g.asama == Guncelleyici.Asama.HAZIR || g.asama == Guncelleyici.Asama.IZIN_GEREKLI
    Kart(Modifier.clickable(enabled = hazir || g.asama == Guncelleyici.Asama.HATA, role = Role.Button, onClick = onClick)) {
        Row(Modifier.heightIn(min = 58.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(if (g.asama == Guncelleyici.Asama.GUNCEL) R.drawable.ios_onay else R.drawable.ios_indir), null, tint = r.vurgu, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(g.mesaj, Modifier.weight(1f), color = r.yazi, fontSize = 15.sp, lineHeight = 20.sp)
            if (hazir) {
                Spacer(Modifier.width(10.dp))
                Text("Güncelle", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.background(r.dugme, RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp))
            }
        }
    }
}

/** Seyrek gereken bilgiler: dokununca açılır. */
@Composable
private fun Motor(vm: MainVm) {
    val r = LocalRenk.current
    var acik by remember { mutableStateOf(false) }
    Kart {
        Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { acik = !acik }.heightIn(min = 54.dp).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Motor ve klasörler", Modifier.weight(1f), color = r.yazi, fontSize = 16.sp)
            Text(if (acik) "Gizle" else "Göster", color = r.vurgu, fontSize = 15.sp)
        }
        AnimatedVisibility(acik) {
            Column {
                Cizgi()
                Row(Modifier.heightIn(min = 56.dp).padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("yt-dlp ${vm.engineVersion.ifEmpty { "hazırlanıyor" }}", Modifier.weight(1f), color = r.yazi, fontSize = 16.sp)
                    YaziDugme(if (vm.updating) "Yenileniyor" else "Yenile", vm.engineReady && !vm.busy && !vm.updating) { vm.updateEngine() }
                }
                Cizgi()
                Text("Dosyalar Filmler, Müzik ve İndirilenler içindeki İndir klasörüne kaydedilir.",
                    color = r.soluk, fontSize = 14.sp, lineHeight = 19.sp, modifier = Modifier.padding(18.dp, 12.dp))
            }
        }
    }
}
