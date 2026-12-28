package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

private val modra = Color(0xFF06B6D4)
private val svetla = Color(0xFF67E8F9)
private val siva = Color(0xFFCBD5E1)
private val temna = Color(0xFF0F172A)
private val rumena = Color(0xFFFCD38D)
private val kartica = Color(0xFF233249)

internal fun zapisRazdalje(metri: Double): String {
    val km = String.format(Locale.ROOT, "%.3f", metri / 1000.0)
    return km.trimEnd('0').trimEnd('.').replace('.', ',') + " km"
}

internal fun zapisCasa(sekunde: Double): String {
    val skupaj = sekunde.roundToLong()
    val ure = skupaj / 3600
    val minute = skupaj / 60 % 60
    val preostanek = skupaj % 60
    return when {
        ure > 0 -> "$ure h $minute min $preostanek s"
        minute > 0 -> "$minute min $preostanek s"
        else -> "$preostanek s"
    }
}

@Composable
fun RouteResultScreen(
    paketniki: Array<String>,
    idji: List<Int>,
    nastavitve: NastavitvePoti,
    rezultat: RezultatPoti?,
    test: Boolean,
    racuna: Boolean,
    steviloResitev: Int,
    napaka: String?,
    zemljevid: (@Composable (List<Int>, Modifier) -> Unit)?,
    onBack: () -> Unit
) {
    val poRazdalji = nastavitve.merilo == MeriloPoti.RAZDALJA
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(temna, Color(0xFF1E293B))))
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                if (test) {
                    Text("PREIZKUS  ·  IZMIŠLJENI PODATKI", color = rumena, fontSize = 12.sp)
                }
                Text(
                    nastavitve.merilo.naslov,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color.White
                )
                Text("Število paketnikov  ·  ${idji.size}", color = siva, fontSize = 14.sp)
            }
            if (napaka != null) {
                item { Text(napaka, color = Color(0xFFFDA4AF)) }
            } else {
                if (racuna) {
                    item {
                        Text("Iskanje poti …", color = svetla)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = modra)
                    }
                }
                if (rezultat != null) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(kartica, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Podatek("Skupna razdalja", zapisRazdalje(rezultat.metri), poRazdalji, Modifier.weight(1f))
                            Podatek("Čas vožnje", zapisCasa(rezultat.sekunde), !poRazdalji, Modifier.weight(1f))
                        }
                    }
                    item {
                        if (!test && !racuna && zemljevid != null) {

                            zemljevid(rezultat.vrstniRed, Modifier.fillMaxWidth().height(300.dp))
                        } else if (!test && racuna) {
                            // sprotni prikaz poti na zemljevidu
                            SprotniZemljevid(rezultat.vrstniRed)
                        } else if (test) {
                            ShemaObiskov(idji, rezultat.vrstniRed, test)
                        } else {
                            Text("Zemljevid še ni povezan.", color = rumena)
                        }
                    }
                    item {
                        val opis = if (idji.size == 2) {
                            "Pri dveh paketnikih je možen en krog."
                        } else {
                            "Izboljšave po prvi rešitvi  ·  ${(steviloResitev - 1).coerceAtLeast(0)}"
                        }
                        Text(opis, color = siva, fontSize = 13.sp)
                        Text(
                            "Vrstni red obiskov",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                    itemsIndexed(rezultat.vrstniRed) { indeks, id ->
                        val konec = indeks == rezultat.vrstniRed.lastIndex
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(kartica, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (konec) "↩" else (indeks + 1).toString(),
                                modifier = Modifier.width(40.dp),
                                color = if (konec || indeks == 0) rumena else svetla,
                                fontWeight = FontWeight.Bold
                            )
                            Column {
                                if (indeks == 0 || konec) {
                                    Text(
                                        if (konec) "Vrnitev na izhodišče" else "Izhodišče",
                                        color = rumena,
                                        fontSize = 12.sp
                                    )
                                }
                                // prikaz kraja in naslova
                                val naslov = paketniki[id]

                                Text(
                                    text = naslov.substringBefore('\n'),
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                if ('\n' in naslov) {
                                    Text(
                                        text = naslov.substringAfter('\n'),
                                        color = siva,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onBack,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = modra,
                contentColor = temna
            )
        ) {
            Text(
                when {
                    racuna -> "Prekliči"
                    napaka != null -> "Nazaj na izbiro"
                    else -> "Nov izračun"
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun Podatek(naslov: String, vrednost: String, poudari: Boolean, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(naslov, fontSize = 13.sp, color = siva)
        Text(
            vrednost,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = if (poudari) svetla else Color.White
        )
    }
}

// tocke ohranijo polozaj ko se vrstni red spremeni
@Composable
private fun ShemaObiskov(idji: List<Int>, pot: List<Int>, test: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(kartica, RoundedCornerShape(16.dp)).padding(14.dp)
    ) {
        Text("Shema obiskov", color = Color.White, fontWeight = FontWeight.SemiBold)
        Canvas(Modifier.fillMaxWidth().height(156.dp).padding(10.dp)) {
            val tocke = idji.mapIndexed { i, id ->
                val kot = 2 * PI * i / idji.size - PI / 2
                val tocka = if (test && idji.size > 10) {
                    Offset(size.width * TestniPodatki.x(id).toFloat(), size.height * TestniPodatki.y(id).toFloat())
                } else {
                    Offset(center.x + center.x * cos(kot).toFloat(), center.y + center.y * sin(kot).toFloat())
                }
                id to tocka
            }.toMap()
            val malo = idji.size <= 10
            for (i in 1 until pot.size) {
                val od = tocke.getValue(pot[i - 1])
                val doTocke = tocke.getValue(pot[i])
                drawLine(modra, od, doTocke, if (malo) 2.dp.toPx() else 1.dp.toPx())
                if (malo && pot.size > 3) {
                    val sredina = (od + doTocke) / 2f
                    val smer = (doTocke - od) / (doTocke - od).getDistance().coerceAtLeast(1f)
                    val rob = Offset(-smer.y, smer.x) * 4.dp.toPx()
                    val rep = sredina - smer * 8.dp.toPx()
                    drawLine(svetla, rep + rob, sredina, 2.dp.toPx())
                    drawLine(svetla, rep - rob, sredina, 2.dp.toPx())
                }
            }
            for ((id, polozaj) in tocke) {
                val start = id == pot.first()
                val polmer = if (start) 7.dp else if (malo) 5.dp else 2.dp
                drawCircle(if (start) rumena else Color.White, polmer.toPx(), polozaj)
            }
        }
        Text("Rumena točka označuje izhodišče. Črte prikazujejo vrstni red obiskov.", color = siva, fontSize = 12.sp)
    }
}

// predogled uporablja pricakovani rezultat iz plana
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RouteResultScreenPreview() {
    RouteResultScreen(
        paketniki = stringArrayResource(R.array.paketniki),
        idji = TestniPodatki.primer,
        nastavitve = NastavitvePoti(),
        rezultat = RezultatPoti(listOf(8, 117, 122, 8), 3500.0, 510.0),
        test = true,
        racuna = false,
        steviloResitev = 1,
        napaka = null,
        zemljevid = null,
        onBack = {}
    )
}
