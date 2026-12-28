package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
@Composable
fun RoutePlannerScreen(
    onBack: () -> Unit
) {
    // pridobivanje seznama paketnikov
    val paketniki = stringArrayResource(R.array.paketniki)

    val context = androidx.compose.ui.platform.LocalContext.current
    val source = remember { VirIzDatotek(context) }

// privzeto so izbrani vsi paketniki
    val izbrani = remember {
        List(paketniki.size) { true }.toMutableStateList()
    }
    // adapter za prikaz paketnikov
    val paketnikAdapter = remember {
        PaketnikAdapter(paketniki, izbrani)
    }

// stevilo izbranih paketnikov
    val steviloIzbranih = izbrani.count { it }
    // shranjevanje nastavitev poti
    val nastavitve = rememberSaveable {
        mutableStateOf(NastavitvePoti())
    }

    // izbira ali odstranitev vseh paketnikov
    fun nastaviIzbiro(izberi: Boolean) {
        izbrani.fill(izberi)
        paketnikAdapter.notifyItemRangeChanged(0, paketniki.size)
    }
    // ozadje zaslona
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(20.dp)
    ) {

        // gumb za vrnitev in naslov
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.semantics {
                    contentDescription = "Nazaj"
                }
            ) {
                Canvas(Modifier.size(24.dp)) {
                    val barva = Color(0xFF67E8F9)
                    val konica = Offset(4.dp.toPx(), center.y)
                    val sirina = 2.dp.toPx()

                    drawLine(
                        barva, konica,
                        Offset(20.dp.toPx(), center.y),
                        sirina, StrokeCap.Round
                    )
                    drawLine(
                        barva, konica,
                        Offset(center.x, 4.dp.toPx()),
                        sirina, StrokeCap.Round
                    )
                    drawLine(
                        barva, konica,
                        Offset(center.x, 20.dp.toPx()),
                        sirina, StrokeCap.Round
                    )
                }
            }

            Text(
                text = "Načrtovanje poti",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(16.dp))

// stevilo izbranih paketnikov
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Izbrani paketniki",
                modifier = Modifier.weight(1f),
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "$steviloIzbranih / ${paketniki.size}",
                modifier = Modifier
                    .background(
                        Color(0xFF14384C),
                        MaterialTheme.shapes.medium
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                color = Color(0xFF67E8F9),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

// seznam paketnikov
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E293B)
            )
        ) {
            // gumba za upravljanje izbire
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { nastaviIzbiro(true) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Izberi vse",
                        color = Color(0xFF67E8F9)
                    )
                }

                VerticalDivider(
                    modifier = Modifier.height(18.dp),
                    color = Color(0xFF475569)
                )

                TextButton(
                    onClick = { nastaviIzbiro(false) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Počisti izbor",
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            HorizontalDivider(
                color = Color(0xFF334155)
            )

            // prikaz seznama paketnikov
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                factory = { context ->
                    RecyclerView(context).apply {
                        layoutManager = LinearLayoutManager(context)
                        adapter = paketnikAdapter
                    }
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        // izbira poti in nastavitev algoritma
        IzbiraPoti(
            nastavitve = nastavitve.value,
            obSpremembi = { nastavitve.value = it }
        )

        Spacer(Modifier.height(12.dp))

        GumbiZaIzracun(
            paketniki = paketniki,
            izbrani = izbrani,
            nastavitve = nastavitve.value,
            vir = source,
            zemljevid = { order, modifier -> RouteMap(order, modifier) }
        )
    }
}

//preview
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RoutePlannerScreenPreview() {
    RoutePlannerScreen(
        onBack = {}
    )
}