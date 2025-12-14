package com.example.project3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.project3.data.entities.User
import com.example.project3.ui.theme.*
import com.example.project3.viewmodels.ProfileViewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

/**
 * Parent Home Screen - Dashboard for parent users.
 * Shows invite code, linked children, and their progress with charts.
 *
 * @param currentUser The logged-in parent user
 * @param profileViewModel ViewModel for profile data
 * @param onSettings Callback to open settings
 * @param onChildClick Callback when a child is clicked
 * @param onLogout Callback to log out
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentHomeScreen(
    currentUser: User,
    profileViewModel: ProfileViewModel,
    onSettings: () -> Unit,
    onChildClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val linkedChildren by profileViewModel.linkedChildren.collectAsStateWithLifecycle()
    val allProgress by profileViewModel.allChildrenProgress.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Load dashboard data
    LaunchedEffect(currentUser.id) {
        profileViewModel.loadParentDashboard(currentUser.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Parent Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Welcome, ${currentUser.firstName}!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SecondaryPurple,
                    titleContentColor = TextOnPrimary,
                    actionIconContentColor = TextOnPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Invite Code Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Your Invite Code",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Share this code with your children to link their accounts",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentUser.inviteCode ?: "N/A",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryPurple
                            )

                            IconButton(
                                onClick = {
                                    // Copy to clipboard functionality
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                                        as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText(
                                        "Invite Code",
                                        currentUser.inviteCode
                                    )
                                    clipboard.setPrimaryClip(clip)
                                }
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }

            // Linked Children Header
            item {
                Text(
                    text = "My Children (${linkedChildren.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Children List
            if (linkedChildren.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No children linked yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Share your invite code with your children to get started!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(linkedChildren) { child ->
                    ChildProgressCard(
                        child = child,
                        profileViewModel = profileViewModel,
                        onClick = { onChildClick(child.id) }
                    )
                }

                // Overall Progress Chart
                item {
                    if (linkedChildren.isNotEmpty() && allProgress.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Children Progress Overview",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Bar Chart showing each child's completed games
                                AndroidView(
                                    factory = { context ->
                                        BarChart(context).apply {
                                            description.isEnabled = false
                                            setDrawGridBackground(false)
                                            animateY(1000)

                                            // Configure X-axis
                                            xAxis.apply {
                                                position = XAxis.XAxisPosition.BOTTOM
                                                setDrawGridLines(false)
                                                granularity = 1f
                                                valueFormatter = IndexAxisValueFormatter(
                                                    linkedChildren.map { it.firstName }
                                                )
                                            }

                                            // Configure Y-axes
                                            axisLeft.axisMinimum = 0f
                                            axisRight.isEnabled = false
                                        }
                                    },
                                    update = { chart ->
                                        val entries = linkedChildren.mapIndexed { index, child ->
                                            val completed = allProgress
                                                .filter { it.kidId == child.id && it.completed }
                                                .size
                                            BarEntry(index.toFloat(), completed.toFloat())
                                        }

                                        val dataSet = BarDataSet(entries, "Games Completed").apply {
                                            color = android.graphics.Color.parseColor("#4A90E2")
                                            valueTextSize = 12f
                                        }

                                        chart.data = BarData(dataSet)
                                        chart.invalidate()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Card showing individual child's progress summary.
 */
@Composable
private fun ChildProgressCard(
    child: User,
    profileViewModel: ProfileViewModel,
    onClick: () -> Unit
) {
    val statistics = profileViewModel.getChildStatistics(child.id)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SecondaryPink.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = SecondaryPink
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${child.firstName} ${child.lastName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "@${child.username}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row {
                    Text(
                        text = "${statistics.totalCompleted} completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Avg: ${String.format("%.0f", statistics.averageScore)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryBlue
                    )
                }
            }
        }
    }
}
