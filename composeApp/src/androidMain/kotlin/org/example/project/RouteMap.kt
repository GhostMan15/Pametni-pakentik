package org.example.project

import android.content.Context
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private val client = OkHttpClient()

private fun readLocations(context: Context): Map<Int, Point> {
    val array = JSONArray(context.assets.open("locations.json").bufferedReader().use { it.readText() })
    return (0 until array.length()).associate {
        val location = array.getJSONObject(it)
        location.getInt("id") to Point.fromLngLat(location.getDouble("lon"), location.getDouble("lat"))
    }
}

// trasa po cestah, po kosih s po eno skupno točko
private fun fetchRoadRoute(points: List<Point>): List<Point> =
    points.windowed(25, 24, partialWindows = true).filter { it.size > 1 }.flatMap { chunk ->
        val coords = chunk.joinToString(";") { "${it.longitude()},${it.latitude()}" }
        val url = "https://router.project-osrm.org/route/v1/driving/$coords?overview=full&geometries=geojson"
        val request = Request.Builder().url(url).header("User-Agent", "PametniPaketnik").build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "OSRM napaka ${response.code}" }
            val line = JSONObject(response.body.string()).getJSONArray("routes")
                .getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates")
            (0 until line.length()).map {
                Point.fromLngLat(line.getJSONArray(it).getDouble(0), line.getJSONArray(it).getDouble(1))
            }
        }
    }

@Composable
fun RouteMap(order: List<Int>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val stops = remember(order) { readLocations(context).let { all -> order.map { all.getValue(it) } } }
    var route by remember(order) { mutableStateOf<List<Point>?>(null) }
    var failed by remember(order) { mutableStateOf(false) }

    LaunchedEffect(order) {
        runCatching { withContext(Dispatchers.IO) { fetchRoadRoute(stops) } }
            .onSuccess { route = it }
            .onFailure { failed = true }
    }

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context).apply {
            onCreate(null)
            // premikanje zemljevida naj ne drsi seznama
            setOnTouchListener { view, event ->
                if (event.action == MotionEvent.ACTION_DOWN) view.parent.requestDisallowInterceptTouchEvent(true)
                false
            }
        }
    }
    DisposableEffect(mapView) {
        mapView.onStart()
        mapView.onResume()
        onDispose { mapView.onPause(); mapView.onStop(); mapView.onDestroy() }
    }

    LaunchedEffect(route) {
        val line = route ?: return@LaunchedEffect
        mapView.getMapAsync { map ->
            map.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/liberty")) { style ->
                style.addSource(GeoJsonSource("route", Feature.fromGeometry(LineString.fromLngLats(line))))
                style.addLayer(LineLayer("route-line", "route").withProperties(
                    lineColor("#06B6D4"), lineWidth(4f)))

                val markers = stops.dropLast(1).mapIndexed { i, point ->
                    Feature.fromGeometry(point).apply { addStringProperty("number", "${i + 1}") }
                }
                style.addSource(GeoJsonSource("stops", FeatureCollection.fromFeatures(markers)))
                style.addLayer(CircleLayer("circles", "stops").withProperties(
                    circleRadius(11f),
                    circleColor(Expression.match(
                        Expression.get("number"), Expression.literal("#0F172A"),
                        Expression.stop("1", "#F59E0B")))))
                style.addLayer(SymbolLayer("numbers", "stops").withProperties(
                    textField(Expression.get("number")), textSize(11f), textColor("#FFFFFF"),
                    textFont(arrayOf("Noto Sans Bold"))))

                val bounds = LatLngBounds.Builder()
                line.forEach { bounds.include(LatLng(it.latitude(), it.longitude())) }
                mapView.post { map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 60)) }
            }
        }
    }

    Box(modifier) {
        AndroidView(factory = { mapView })
        if (failed) Text("Trase ni bilo mogoče naložiti.", color = Color.Red)
    }
}