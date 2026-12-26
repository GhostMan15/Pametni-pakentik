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

        // gumb za vrnitev
        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "Nazaj",
                color = Color(0xFF06B6D4),
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        // naslov
        Text(
            text = "Načrtovanje poti",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(Modifier.height(8.dp))

        // opis
        Text(
            text = "Izberi paketnike in nastavi parametre poti.",
            fontSize = 15.sp,
            color = Color.LightGray
        )

        Spacer(Modifier.height(24.dp))
        //TODO

        /// stevilo izbranih paketnikov
        Text(
            text = "Izbrani paketniki: $steviloIzbranih / ${paketniki.size}",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF06B6D4)
        )

        Spacer(Modifier.height(12.dp))

// gumba za upravljanje izbire
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // izbira vseh paketnikov
            Button(
                onClick = { nastaviIzbiro(true) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF06B6D4),
                    contentColor = Color(0xFF0F172A)
                )
            ) {
                Text(
                    text = "Izberi vse",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // odstranitev vseh izbir
            OutlinedButton(
                onClick = { nastaviIzbiro(false) },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Počisti izbor",
                    color = Color(0xFF06B6D4),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

// kartica za prikaz paketnikov
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E293B)
            ),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            // prikaz seznama paketnikov
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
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