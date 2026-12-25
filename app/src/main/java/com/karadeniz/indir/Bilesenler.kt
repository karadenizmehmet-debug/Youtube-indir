package com.karadeniz.indir

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.draw.shadow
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
    val kart: Color,
    val dolgu: Color,
    val secili: Color,
    val yazi: Color,
    val soluk: Color,
    val cizgi: Color,
    val cubuk: Color,
    val vurgu: Color,
)

val Gunduz = Renkler(
    zemin = Color(0xFFF2F2F7), kart = Color.White, dolgu = Color(0xFFE3E3E9), secili = Color.White,
    yazi = Color(0xFF000000), soluk = Color(0xFF6A6A70), cizgi = Color(0xFFD9D9DE), cubuk = Color(0xFFF9F9FB),
    vurgu = Color(0xFFE0284F),
)
val Gece = Renkler(
    zemin = Color(0xFF000000), kart = Color(0xFF1C1C1E), dolgu = Color(0xFF2C2C2E), secili = Color(0xFF636366),
    yazi = Color(0xFFFFFFFF), soluk = Color(0xFF9D9DA4), cizgi = Color(0xFF38383A), cubuk = Color(0xFF161618),
    vurgu = Color(0xFFFF375F),
)
val LocalRenk = staticCompositionLocalOf { Gunduz }

@Composable
fun Kart(modifier: Modifier = Modifier, icerik: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(LocalRenk.current.kart), content = icerik)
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
        Modifier.size(44.dp).clip(CircleShape).background(r.kart).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(painterResource(ikon), aciklama, tint = r.vurgu, modifier = Modifier.size(22.dp)) }
}

/** Kayan seçimli bölmeli denetim. */
@Composable
fun Bolmeli(secenekler: List<String>, secili: Int, etkin: Boolean = true, onSec: (Int) -> Unit) {
    val r = LocalRenk.current
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(44.dp).alpha(if (etkin) 1f else 0.5f)
            .clip(RoundedCornerShape(13.dp)).background(r.dolgu).padding(3.dp)
    ) {
        val en = maxWidth / secenekler.size
        val x by animateDpAsState(en * secili, label = "kayma")
        Box(
            Modifier.offset(x = x).width(en).fillMaxHeight()
                .shadow(2.dp, RoundedCornerShape(10.dp)).background(r.secili, RoundedCornerShape(10.dp))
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

/** Link alanı: boşken büyük "Yapıştır", doluyken temizleme düğmesi. */
@Composable
fun LinkAlani(deger: String, ipucu: String, etkin: Boolean, onDegis: (String) -> Unit, onYapistir: () -> Unit, onGit: () -> Unit) {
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
        if (etkin && deger.isEmpty()) {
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

/** Ekranın altındaki ana düğme. İş sürerken kendisi ilerleme çubuğuna döner. */
@Composable
fun AnaDugme(yazi: String, etkin: Boolean, suruyor: Boolean, ilerleme: Float, onClick: () -> Unit, onIptal: (() -> Unit)? = null) {
    val r = LocalRenk.current
    val kaynak = remember { MutableInteractionSource() }
    val basili by kaynak.collectIsPressedAsState()
    val olcek by animateFloatAsState(if (basili && etkin) 0.97f else 1f, label = "bas")
    val dolu by animateFloatAsState(if (suruyor && ilerleme >= 0f) ilerleme.coerceIn(0f, 1f) else 0f, label = "dolu")
    val zemin by animateColorAsState(if (suruyor || !etkin) r.dolgu else r.vurgu, label = "zemin")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.weight(1f).height(56.dp).scale(olcek).clip(RoundedCornerShape(18.dp)).background(zemin)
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
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(r.dolgu).clickable(role = Role.Button, onClick = onIptal),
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
