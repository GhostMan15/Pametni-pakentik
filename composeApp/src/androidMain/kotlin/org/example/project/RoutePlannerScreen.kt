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

@Composable
fun RoutePlannerScreen(
    onBack: () -> Unit
) {
    // pridobivanje seznama paketnikov
    val paketniki = stringArrayResource(R.array.paketniki)

// privzeto so izbrani vsi paketniki
    val izbrani = remember {
        List(paketniki.size) { true }.toMutableStateList()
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

        // stevilo izbranih paketnikov
        Text(
            text = "Izbrani paketniki: ${izbrani.count { it }} / ${paketniki.size}",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF06B6D4)
        )

        Spacer(Modifier.height(12.dp))

// prikaz seznama paketnikov
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { context ->
                RecyclerView(context).apply {
                    layoutManager = LinearLayoutManager(context)
                    adapter = PaketnikAdapter(paketniki, izbrani)
                }
            }
        )
        // nastavitve genetskega algoritma
        // izbira najkrajše ali najhitrejše poti
        // gumb za izračun poti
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