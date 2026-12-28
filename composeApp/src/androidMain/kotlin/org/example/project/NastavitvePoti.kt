package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.Serializable

enum class MeriloPoti(val naslov: String) {
    RAZDALJA("Najkrajša pot"),
    CAS("Najhitrejša pot")
}

// privzete nastavitve genetskega algoritma
data class NastavitvePoti(
    val merilo: MeriloPoti = MeriloPoti.RAZDALJA,
    val populacija: Int = 100,
    val krizanje: Double = 0.8,
    val mutacija: Double = 0.1
) : Serializable

private val poudarek = Color(0xFF06B6D4)
private val ozadje = Color(0xFF0F172A)
private val povrsina = Color(0xFF1E293B)

@Composable
fun IzbiraPoti(
    nastavitve: NastavitvePoti,
    obSpremembi: (NastavitvePoti) -> Unit
) {
    var prikaziOkno by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // izbira razdalje ali casa
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ozadje)
                .padding(4.dp)
                .selectableGroup()
        ) {
            MeriloPoti.entries.forEach { merilo ->
                val izbrano = nastavitve.merilo == merilo
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (izbrano) Color(0xFF164155)
                            else Color.Transparent
                        )
                        .selectable(
                            selected = izbrano,
                            role = Role.RadioButton,
                            onClick = { obSpremembi(nastavitve.copy(merilo = merilo)) }
                        )
                        .heightIn(min = 48.dp)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = merilo.naslov,
                        color = if (izbrano)
                            Color(0xFF67E8F9)
                        else
                            Color(0xFFCBD5E1),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // pregled nastavitev
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Parametri algoritma", color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    text = "Populacija ${nastavitve.populacija} · " +
                        "Križanje ${decimalniZapis(nastavitve.krizanje)} · " +
                        "Mutacija ${decimalniZapis(nastavitve.mutacija)}",
                    fontSize = 13.sp,
                    color = Color(0xFFCBD5E1)
                )
            }
            TextButton(onClick = { prikaziOkno = true }) {
                Text("Uredi", color = poudarek, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (prikaziOkno) {
        OknoZaParametre(
            nastavitve = nastavitve,
            obPreklicu = { prikaziOkno = false },
            obShranitvi = {
                obSpremembi(it)
                prikaziOkno = false
            }
        )
    }
}

private fun decimalniZapis(vrednost: Double) = vrednost.toString().replace('.', ',')

// sprejmi vejico ali piko
private fun preberiVerjetnost(vnos: String): Double? {
    return vnos.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..1.0 }
}

@Composable
private fun OknoZaParametre(
    nastavitve: NastavitvePoti,
    obPreklicu: () -> Unit,
    obShranitvi: (NastavitvePoti) -> Unit
) {
    // spremembe se uporabijo ob shranjevanju
    var velikost by rememberSaveable { mutableStateOf(nastavitve.populacija.toString()) }
    var krizanje by rememberSaveable { mutableStateOf(decimalniZapis(nastavitve.krizanje)) }
    var mutacija by rememberSaveable { mutableStateOf(decimalniZapis(nastavitve.mutacija)) }

    // pri dveh osebkih se lahko izbira starsev zatakne
    val p = velikost.trim().toIntOrNull()?.takeIf { it >= 3 }
    val cr = preberiVerjetnost(krizanje)
    val pm = preberiVerjetnost(mutacija)
    val veljavno = p != null && cr != null && pm != null

    MaterialTheme(colorScheme = darkColorScheme(primary = poudarek, surface = povrsina)) {
        AlertDialog(
            onDismissRequest = obPreklicu,
            containerColor = povrsina,
            title = { Text("Genetski algoritem") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = velikost,
                        onValueChange = { velikost = it },
                        label = { Text("Velikost populacije") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = p == null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = krizanje,
                        onValueChange = { krizanje = it },
                        label = { Text("Verjetnost križanja") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = cr == null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mutacija,
                        onValueChange = { mutacija = it },
                        label = { Text("Verjetnost mutacije") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = pm == null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Vnesi vsaj 3 osebke in verjetnosti med 0 in 1.",
                        color = if (veljavno) Color.LightGray else MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = veljavno,
                    onClick = {
                        if (p != null && cr != null && pm != null) {
                            obShranitvi(nastavitve.copy(populacija = p, krizanje = cr, mutacija = pm))
                        }
                    }
                ) { Text("Shrani") }
            },
            dismissButton = {
                TextButton(onClick = obPreklicu) { Text("Prekliči") }
            }
        )
    }
}

// predogled izbire poti
@Preview(showBackground = true, backgroundColor = 0xFF1E293B, widthDp = 360)
@Composable
private fun PredogledIzbirePoti() {
    var nastavitve by remember { mutableStateOf(NastavitvePoti()) }
    Box(modifier = Modifier.padding(16.dp)) {
        IzbiraPoti(nastavitve) { nastavitve = it }
    }
}
