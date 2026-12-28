package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive

private data class ZahtevaPoti(
    val idji: List<Int>,
    val nastavitve: NastavitvePoti
)

// prikaz na dnu zaslona za nacrtovanje
@Composable
fun GumbiZaIzracun(
    paketniki: Array<String>,
    izbrani: List<Boolean>,
    nastavitve: NastavitvePoti,
    vir: VirPoti,
    zemljevid: (@Composable (List<Int>, Modifier) -> Unit)? = null
) {
    var zahteva by remember { mutableStateOf<ZahtevaPoti?>(null) }
    val test = vir === TestniPodatki
    val idji = izbrani.indices.filter { izbrani[it] }
    val poudarek = Color(0xFF06B6D4)
    val primerUstreza = test && TestniPodatki.primer.map {
        paketniki.getOrNull(it)?.substringBefore('\n')?.trim()
    } == listOf("Celje", "Velenje", "Žalec")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (test || idji.size < 2) {
            Text(
                text = when {
                    idji.size < 2 -> "Izberi vsaj dva paketnika."
                    !primerUstreza -> "Preveri vrstni red naslovov v testnem seznamu."
                    else -> "Preizkus z izmišljenimi razdaljami in časi"
                },
                color = Color(0xFFFCD38D),
                fontSize = 13.sp
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // gumb za izracun poti
            Button(
                onClick = {
                    zahteva = ZahtevaPoti(idji, nastavitve)
                },
                shape = MaterialTheme.shapes.large,
                enabled = idji.size >= 2 && (!test || primerUstreza),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                contentPadding = PaddingValues(
                    horizontal = 8.dp,
                    vertical = 6.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = poudarek,
                    contentColor = Color(0xFF0F172A),
                    disabledContainerColor = Color(0xFF334155),
                    disabledContentColor = Color(0xFFCBD5E1)
                )
            ) {
                Text(
                    text = "Izračunaj pot",
                    fontWeight = FontWeight.Bold
                )
            }
            if (test) {
                OutlinedButton(
                    onClick = { zahteva = ZahtevaPoti(TestniPodatki.primer, nastavitve) },
                    enabled = primerUstreza,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) { Text("Primer iz plana", color = poudarek) }
            }
        }
    }

    // zaslon ostane pod rezultatom in ohrani izbiro paketnikov
    zahteva?.let { podatki ->
        Dialog(
            onDismissRequest = { zahteva = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = false
            )
        ) {
            PotekIzracuna(podatki, paketniki, vir, zemljevid) { zahteva = null }
        }
    }
}

@Composable
private fun PotekIzracuna(
    zahteva: ZahtevaPoti,
    paketniki: Array<String>,
    vir: VirPoti,
    zemljevid: (@Composable (List<Int>, Modifier) -> Unit)?,
    nazaj: () -> Unit
) {
    var rezultat by remember { mutableStateOf<RezultatPoti?>(null) }
    var napaka by remember { mutableStateOf<String?>(null) }
    var racuna by remember { mutableStateOf(true) }
    var stevilo by remember { mutableStateOf(0) }

    LaunchedEffect(zahteva, vir) {
        try {
            coroutineScope {
                // vsako izboljsavo prikazemo v svoji slicici
                val izboljsave = Channel<RezultatPoti>(Channel.UNLIMITED)
                val opravilo = async(Dispatchers.Default) {
                    try {
                        izracunajPot(
                            idji = zahteva.idji,
                            nastavitve = zahteva.nastavitve,
                            vir = vir,
                            preveriPreklic = { ensureActive() },
                            obIzboljsavi = { izboljsave.trySend(it) }
                        )
                    } finally {
                        izboljsave.close()
                    }
                }
                for (boljsa in izboljsave) {
                    rezultat = boljsa
                    stevilo++
                    withFrameNanos { }
                }
                rezultat = opravilo.await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            napaka = e.message ?: "Izračun poti ni uspel."
        } finally {
            racuna = false
        }
    }

    RouteResultScreen(
        paketniki = paketniki,
        idji = zahteva.idji,
        nastavitve = zahteva.nastavitve,
        rezultat = rezultat,
        test = vir === TestniPodatki,
        racuna = racuna,
        steviloResitev = stevilo,
        napaka = napaka,
        zemljevid = zemljevid,
        onBack = nazaj
    )
}
