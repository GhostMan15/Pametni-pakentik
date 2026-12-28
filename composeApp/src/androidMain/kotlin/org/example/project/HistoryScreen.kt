package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { OpeningLogRepository(context) }
    val scope = rememberCoroutineScope()

    var logs by remember { mutableStateOf<List<OpeningLog>>(emptyList()) }
    var stats by remember { mutableStateOf<Stats?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Naloži ob prvem prikazu
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            logs = repo.getAllLogsSync()
            stats = repo.getStats()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            TopAppBar(
                title = {
                    Text("Zgodovina odpiranj", color = Color.White, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Nazaj", color = Color(0xFF06B6D4), fontSize = 14.sp)
                    }
                },
                actions = {
                    TextButton(onClick = { showDeleteDialog = true }) {
                        Text("Izbriši vse", color = Color(0xFFFB7185), fontSize = 14.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )

            stats?.let { s -> StatisticsCard(s) }

            Spacer(Modifier.height(8.dp))

            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Ni zabeleženih odpiranj", color = Color.LightGray, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(logs) { log -> LogItem(log) }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFF1E293B),
            title = { Text("Izbriši zgodovino?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Vsi zapisi bodo trajno izbrisani.", color = Color.LightGray) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    scope.launch(Dispatchers.IO) {
                        repo.deleteAll()
                        val refreshed = repo.getAllLogsSync()
                        val refreshedStats = repo.getStats()
                        withContext(Dispatchers.Main) {
                            logs = refreshed
                            stats = refreshedStats
                        }
                    }
                }) {
                    Text("Izbriši", color = Color(0xFFFB7185), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Prekliči", color = Color(0xFF06B6D4))
                }
            }
        )
    }
}

@Composable
fun StatisticsCard(stats: Stats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Statistika", color = Color(0xFF06B6D4), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "Skupaj", value = "${stats.total}")
                StatItem(label = "Uspešno", value = "${stats.successful}")
                StatItem(
                    label = "Neuspešno",
                    value = "${stats.total - stats.successful}",
                    color = Color(0xFFFB7185)
                )
            }

            if (stats.mostUsedBoxId != null) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF334155))
                Spacer(Modifier.height(10.dp))
                Text(
                    "Najpogostejši paketnik: #${stats.mostUsedBoxId}",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }

            stats.lastLog?.let { last ->
                Spacer(Modifier.height(4.dp))
                Text(
                    "Zadnje odpiranje: ${formatTimestamp(last.timestamp)}",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color = Color(0xFF4ADE80)) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Text(label, color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
fun LogItem(log: OpeningLog) {
    val isSuccess = log.status == "uspesno"
    val statusColor = if (isSuccess) Color(0xFF4ADE80) else Color(0xFFFB7185)
    val statusText = if (isSuccess) "Uspešno" else "Neuspešno"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "Paketnik #${log.boxId}",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(formatTimestamp(log.timestamp), color = Color.LightGray, fontSize = 12.sp)
            }
            // prikaz stanja odpiranja
            Text(
                text = statusText,
                color = statusColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .background(
                        statusColor.copy(alpha = 0.1f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(
                        horizontal = 10.dp,
                        vertical = 5.dp
                    )
            )
        }
    }
}

fun formatTimestamp(ts: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(ts))
}