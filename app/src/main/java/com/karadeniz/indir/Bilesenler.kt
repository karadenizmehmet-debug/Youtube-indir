package com.karadeniz.indir

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// iOS tarzı bileşenler — Mehmet Karadeniz, 2026-2027

data class Renkler(
    val zemin: Color,
    val isik: List<Color>,
    val kart: Color,
    val dolgu: Color,
    val secili: Color,
    val yazi: Color,
    val soluk: Color,
    val cizgi: Color,
    val cubuk: Color,
    val kenar: Color,
    val vurgu: Color,
    val dugme: Brush,
)

private val DugmeRenkleri = listOf(Color(0xFFD9265F), Color(0xFFC2410C))
private val DugmeRengi = Brush.linearGradient(DugmeRenkleri)

// Cam görünüm: paneller yarı saydam, arkalarında renkli ışıklar var
val Gunduz = Renkler(
    zemin = Color(0xFFFCEFF1), isik = listOf(Color(0xFFFF9DB8), Color(0xFFFFC58F), Color(0xFFCDB4FF)),
    kart = Color(0xA6FFFFFF), dolgu = Color(0x99FFFFFF), secili = Color.White,
    yazi = Color(0xFF2A0A14), soluk = Color(0xFF6B4650), cizgi = Color(0x24501020), cubuk = Color(0xEBFFF7F8),
    kenar = Color(0xE6FFFFFF), vurgu = Color(0xFFB3164A), dugme = DugmeRengi,
)
val Gece = Renkler(
    zemin = Color(0xFF14060C), isik = listOf(Color(0xFF8E1743), Color(0xFF8A3A0C), Color(0xFF47237F)),
    kart = Color(0x1FFFFFFF), dolgu = Color(0x24FFFFFF), secili = Color(0x4DFFFFFF),
    yazi = Color(0xFFFFF3F5), soluk = Color(0xFFD9B4BF), cizgi = Color(0x26FFFFFF), cubuk = Color(0xE62A121B),
    kenar = Color(0x38FFFFFF), vurgu = Color(0xFFFF8FAE), dugme = DugmeRengi,
)

/** Işıklı zemin: köşelerden yayılan üç renk. */
fun Modifier.isikliZemin(r: Renkler) = background(r.zemin).drawBehind {
    fun isik(renk: Color, x: Float, y: Float, cap: Float) {
        val o = Offset(size.width * x, size.height * y)
        drawCircle(Brush.radialGradient(listOf(renk, renk.copy(alpha = 0f)), o, size.width * cap), size.width * cap, o)
    }
    isik(r.isik[0], 0.02f, 0.06f, 1.05f)
    isik(r.isik[1], 1.05f, 0.34f, 0.95f)
    isik(r.isik[2], 0.15f, 1.0f, 1.0f)
}

/** Buzlu cam yüzey: yarı saydam dolgu ve ışık alan ince kenar. */
fun Modifier.cam(r: Renkler, kose: Int) = clip(RoundedCornerShape(kose.dp)).background(r.kart)
    .border(1.dp, Brush.verticalGradient(listOf(r.kenar, r.kenar.copy(alpha = r.kenar.alpha * 0.35f))), RoundedCornerShape(kose.dp))

val LocalRenk = staticCompositionLocalOf { Gunduz }

@Composable
fun Kart(modifier: Modifier = Modifier, icerik: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().cam(LocalRenk.current, 26), content = icerik)
}

@Composable
fun Cizgi(girinti: Int = 16) {
    Box(Modifier.padding(start = girinti.dp).fillMaxWidth().height(0.7.dp).background(LocalRenk.current.cizgi))
}

@Composable
fun Bolum(ad: String) {
    Text(ad, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = LocalRenk.current.yazi,
        modifier = Modifier.padding(start = 4.dp, top = 10.dp))
}

@Composable
fun YuvarlakDugme(@DrawableRes ikon: Int, aciklama: String, onClick: () -> Unit) {
    val r = LocalRenk.current
    Box(
        Modifier.size(44.dp).cam(r, 22).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(painterResource(ikon), aciklama, tint = r.vurgu, modifier = Modifier.size(22.dp)) }
}

/** Kayan seçimli bölmeli denetim. */
@Composable
fun Bolmeli(secenekler: List<String>, secili: Int, etkin: Boolean = true, onSec: (Int) -> Unit) {
    val r = LocalRenk.current
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(44.dp).alpha(if (etkin) 1f else 0.5f)
            .cam(r, 22).padding(3.dp)
    ) {
        val en = maxWidth / secenekler.size
        val x by animateDpAsState(en * secili, label = "kayma")
        Box(
            Modifier.offset(x = x).width(en).fillMaxHeight().background(r.secili, RoundedCornerShape(19.dp))
        )
        Row(Modifier.fillMaxSize()) {
            secenekler.forEachIndexed { i, ad ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().semantics { selected = i == secili }
                        .clickable(remember { MutableInteractionSource() }, null, enabled = etkin, role = Role.Tab) { onSec(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(ad, fontSize = 15.sp, color = r.yazi, maxLines = 1,
                        fontWeight = if (i == secili) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

/** Link alanı: [onYapistir] verilirse boşken "Yapıştır" satırı, doluyken temizleme düğmesi. */
@Composable
fun LinkAlani(deger: String, ipucu: String, etkin: Boolean, onDegis: (String) -> Unit, onYapistir: (() -> Unit)?, onGit: () -> Unit) {
    val r = LocalRenk.current
    val odak = LocalFocusManager.current
    Kart {
        Row(Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                if (deger.isEmpty()) Text(ipucu, color = r.soluk, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                BasicTextField(
                    value = deger, onValueChange = onDegis, singleLine = true, enabled = etkin,
                    textStyle = TextStyle(color = r.yazi, fontSize = 17.sp), cursorBrush = SolidColor(r.vurgu),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { odak.clearFocus(); onGit() }),
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = ipucu }
                )
            }
            if (deger.isNotEmpty() && etkin) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button) { onDegis("") }, contentAlignment = Alignment.Center) {
                    Box(Modifier.size(22.dp).clip(CircleShape).background(r.dolgu), contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.ios_kapat), "Linki temizle", tint = r.soluk, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        if (etkin && deger.isEmpty() && onYapistir != null) {
            Cizgi()
            Row(
                Modifier.fillMaxWidth().height(52.dp).clickable(role = Role.Button, onClick = onYapistir).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ios_pano), null, tint = r.vurgu, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(12.dp))
                Text("Kopyalanan linki yapıştır", color = r.vurgu, fontSize = 17.sp)
            }
        }
    }
}

/**
 * Video ekranının tek büyük düğmesi. Alan boşsa kopyalanan linki alır ve indirir; iş sürerken
 * çevresindeki halka ilerlemeyi gösterir, dokununca iptal eder.
 */
@Composable
fun BuyukDugme(yazi: String, alt: String, etkin: Boolean, suruyor: Boolean, ilerleme: Float, onClick: () -> Unit, onIptal: () -> Unit) {
    val r = LocalRenk.current
    val kaynak = remember { MutableInteractionSource() }
    val basili by kaynak.collectIsPressedAsState()
    val olcek by animateFloatAsState(if (basili) 0.95f else 1f, label = "bas")
    val dolu by animateFloatAsState(if (suruyor && ilerleme >= 0f) ilerleme.coerceIn(0f, 1f) else 0f, label = "halka")
    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(224.dp).scale(olcek).cam(r, 112).semantics(mergeDescendants = true) {}
                .clickable(kaynak, null, enabled = etkin || suruyor, onClickLabel = if (suruyor) "İptal et" else yazi, role = Role.Button) {
                    if (suruyor) onIptal() else onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            if (suruyor && ilerleme < 0f) CircularProgressIndicator(Modifier.fillMaxSize().padding(8.dp), color = r.vurgu, strokeWidth = 8.dp)
            else Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                val kalem = Stroke(8.dp.toPx(), cap = StrokeCap.Round)
                drawArc(r.dolgu, 0f, 360f, false, Offset.Zero, Size(size.width, size.height), style = kalem)
                if (suruyor) drawArc(r.dugme, -90f, 360f * dolu, false, Offset.Zero, Size(size.width, size.height), style = kalem)
            }
            Column(
                Modifier.size(172.dp).drawBehind {
                    if (!suruyor) drawCircle(
                        Brush.linearGradient(DugmeRenkleri, Offset.Zero, Offset(size.width, size.height)), alpha = if (etkin) 1f else 0.6f
                    )
                },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                if (suruyor) {
                    Text(if (ilerleme >= 0f) "%${(ilerleme * 100).toInt()}" else "Hazırlanıyor", color = r.yazi,
                        fontSize = if (ilerleme >= 0f) 44.sp else 20.sp, fontWeight = FontWeight.Bold)
                    Text("Durdurmak için dokun", color = r.soluk, fontSize = 13.sp)
                } else {
                    Icon(painterResource(R.drawable.ios_indir), null, tint = Color.White, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(yazi, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(alt, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

/** Ekranın altındaki ana düğme. İş sürerken kendisi ilerleme çubuğuna döner. */
@Composable
fun AnaDugme(yazi: String, etkin: Boolean, suruyor: Boolean, ilerleme: Float, onClick: () -> Unit, onIptal: (() -> Unit)? = null) {
    val r = LocalRenk.current
    val kaynak = remember { MutableInteractionSource() }
    val basili by kaynak.collectIsPressedAsState()
    val olcek by animateFloatAsState(if (basili && etkin) 0.97f else 1f, label = "bas")
    val dolu by animateFloatAsState(if (suruyor && ilerleme >= 0f) ilerleme.coerceIn(0f, 1f) else 0f, label = "dolu")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.weight(1f).height(56.dp).scale(olcek).clip(RoundedCornerShape(28.dp))
                .then(if (suruyor || !etkin) Modifier.background(r.dolgu) else Modifier.background(r.dugme))
                .clickable(kaynak, null, enabled = etkin && !suruyor, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (suruyor) Box(Modifier.align(Alignment.CenterStart).fillMaxHeight().fillMaxWidth(dolu).background(r.vurgu.copy(alpha = 0.45f)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (suruyor && ilerleme < 0f) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = r.yazi, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    if (suruyor) (if (ilerleme >= 0f) "%${(ilerleme * 100).toInt()}" else "Hazırlanıyor") else yazi,
                    color = if (suruyor) r.yazi else if (etkin) Color.White else r.soluk,
                    fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (suruyor && onIptal != null) {
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(56.dp).cam(r, 28).clickable(role = Role.Button, onClick = onIptal),
                contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ios_kapat), "İptal et", tint = r.yazi, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
fun YaziDugme(yazi: String, etkin: Boolean = true, onClick: () -> Unit) {
    val r = LocalRenk.current
    Box(Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp)).clickable(enabled = etkin, role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center) {
        Text(yazi, color = if (etkin) r.vurgu else r.soluk, fontSize = 16.sp)
    }
}

@Composable
fun DurumYazisi(yazi: String, hata: Boolean) {
    if (yazi.isEmpty()) return
    Text(yazi, fontSize = 14.sp, lineHeight = 19.sp,
        color = if (hata) LocalRenk.current.vurgu else LocalRenk.current.soluk, modifier = Modifier.padding(horizontal = 4.dp))
}

/** İndirilen dosya satırı: satıra dokununca açılır, sağdaki simge paylaşır. */
@Composable
fun DosyaSatiri(d: Done, onOpen: (Done) -> Unit, onShare: (Done) -> Unit) {
    val r = LocalRenk.current
    val (ikon, renk) = when {
        d.mime.startsWith("audio") -> R.drawable.ios_nota to Color(0xFFAF52DE)
        d.mime.startsWith("video") -> R.drawable.ios_video to Color(0xFF007AFF)
        else -> R.drawable.ios_foto to Color(0xFFE8850C)
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(role = Role.Button) { onOpen(d) }.padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(renk), contentAlignment = Alignment.Center) {
            Icon(painterResource(ikon), null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(d.title, Modifier.weight(1f), color = r.yazi, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { onShare(d) }, contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ios_paylas), "Dosyayı paylaş", tint = r.vurgu, modifier = Modifier.size(22.dp))
        }
    }
}
