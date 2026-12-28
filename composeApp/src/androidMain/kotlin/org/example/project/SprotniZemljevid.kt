package org.example.project

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.json.JSONArray
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import kotlin.math.cos

// oznake paketnikov ostanejo enake tudi pri izbiri dela seznama
private fun lokacijeZaPrikaz(context: Context): Map<Int, Point> {
    val podatki = context.assets.open("locations.json").bufferedReader().use { it.readText() }
    val seznam = JSONArray(podatki)
    return (0 until seznam.length()).associate { i ->
        val kraj = seznam.getJSONObject(i)
        kraj.getInt("id") to Point.fromLngLat(kraj.getDouble("lon"), kraj.getDouble("lat"))
    }
}

@Composable
fun SprotniZemljevid(vrstniRed: List<Int>) {
    val context = LocalContext.current
    val kraji = remember(context) { runCatching { lokacijeZaPrikaz(context) }.getOrNull() }
    val pot = remember(kraji, vrstniRed) { vrstniRed.mapNotNull { kraji?.get(it) } }
    if (pot.size != vrstniRed.size || pot.size < 3) {
        Text("Preveri koordinate izbranih paketnikov.", color = Color(0xFFFCD38D))
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.fillMaxWidth().height(270.dp)) {
            if (LocalInspectionMode.current) {
                SkicaLokacij(pot)
            } else {
                ZemljevidMedIskanjem(pot)
            }
        }
        Text(
            "Črte kažejo vrstni red obiskov. Cestna trasa sledi po izračunu.",
            color = Color(0xFFCBD5E1), fontSize = 12.sp
        )
    }
}

@Composable
private fun ZemljevidMedIskanjem(pot: List<Point>) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val pogled = remember(context, lifecycle) {
        MapLibre.getInstance(context)
        MapView(context).apply { onCreate(null) }
    }
    var vir by remember(pogled) { mutableStateOf<GeoJsonSource?>(null) }

    // zemljevid in oznake pripravimo samo enkrat za izbrani nabor
    DisposableEffect(pogled) {
        var aktiven = true
        val opazovalec = LifecycleEventObserver { _, dogodek ->
            when (dogodek) {
                Lifecycle.Event.ON_START -> pogled.onStart()
                Lifecycle.Event.ON_RESUME -> pogled.onResume()
                Lifecycle.Event.ON_PAUSE -> pogled.onPause()
                Lifecycle.Event.ON_STOP -> pogled.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(opazovalec)
        pogled.getMapAsync { mapa ->
            if (!aktiven) return@getMapAsync
            mapa.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/liberty")) { slog ->
                if (!aktiven) return@setStyle
                val crta = GeoJsonSource("ga-pot", Feature.fromGeometry(LineString.fromLngLats(pot)))
                slog.addSource(crta)
                slog.addLayer(LineLayer("ga-povezave", "ga-pot").withProperties(
                    lineColor("#007C99"), lineWidth(2f), lineOpacity(0.8f)
                ))

                // zadnja tocka je vrnitev na izhodisce
                val oznake = pot.dropLast(1).map { Feature.fromGeometry(it) }
                slog.addSource(GeoJsonSource("ga-kraji", FeatureCollection.fromFeatures(oznake)))
                slog.addLayer(CircleLayer("ga-tocke", "ga-kraji").withProperties(
                    circleRadius(3.5f), circleColor("#0F172A"),
                    circleStrokeWidth(1f), circleStrokeColor("#FFFFFF")
                ))
                slog.addSource(GeoJsonSource("ga-start", Feature.fromGeometry(pot.first())))
                slog.addLayer(CircleLayer("ga-izhodisce", "ga-start").withProperties(
                    circleRadius(6.5f), circleColor("#F59E0B"),
                    circleStrokeWidth(1.5f), circleStrokeColor("#FFFFFF")
                ))

                val meje = LatLngBounds.Builder()
                pot.forEach { meje.include(LatLng(it.latitude(), it.longitude())) }
                pogled.post {
                    if (aktiven && pogled.width > 0 && pogled.height > 0) {
                        val rob = (18 * context.resources.displayMetrics.density).toInt()
                        mapa.moveCamera(CameraUpdateFactory.newLatLngBounds(meje.build(), rob))
                        vir = crta
                    }
                }
            }
        }
        onDispose {
            aktiven = false
            lifecycle.removeObserver(opazovalec)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) pogled.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) pogled.onStop()
            pogled.onDestroy()
        }
    }

    // po vsaki izboljsavi posodobimo samo crto brez klica za cestno traso
    AndroidView(
        factory = { pogled },
        modifier = Modifier.fillMaxSize(),
        update = { vir?.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(pot))) }
    )
    if (vir == null) SkicaLokacij(pot)
}

// med nalaganjem podlage prikazemo postanke po geografskih koordinatah
@Composable
private fun SkicaLokacij(pot: List<Point>) {
    Canvas(Modifier.fillMaxSize().background(Color(0xFF233249)).padding(14.dp)) {
        val zahod = pot.minOf { it.longitude() }
        val vzhod = pot.maxOf { it.longitude() }
        val jug = pot.minOf { it.latitude() }
        val sever = pot.maxOf { it.latitude() }
        val lon = (zahod + vzhod) / 2
        val lat = (jug + sever) / 2
        val popravek = cos(Math.toRadians(lat))
        val merilo = minOf(
            size.width / ((vzhod - zahod) * popravek).coerceAtLeast(0.000001),
            size.height / (sever - jug).coerceAtLeast(0.000001)
        )
        val tocke = pot.map {
            Offset(
                center.x + ((it.longitude() - lon) * popravek * merilo).toFloat(),
                center.y + ((lat - it.latitude()) * merilo).toFloat()
            )
        }
        for (i in 1 until tocke.size) {
            drawLine(Color(0xFF06B6D4), tocke[i - 1], tocke[i], 1.dp.toPx())
        }
        tocke.forEach { drawCircle(Color.White, 2.dp.toPx(), it) }
        drawCircle(Color(0xFFF59E0B), 5.dp.toPx(), tocke.first())
    }
}
