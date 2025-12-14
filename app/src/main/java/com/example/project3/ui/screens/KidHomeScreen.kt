package com.example.project3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.project3.data.entities.User
import com.example.project3.ui.theme.*
import com.example.project3.viewmodels.ProfileViewModel
import com.example.project3.viewmodels.LinkParentState
import java.text.SimpleDateFormat
import java.util.*

/**
 * Kid Home Screen - Dashboard for child users.
 * Shows progress, statistics, and options to play games.
 *
 * @param currentUser The logged-in child user
 * @param profileViewModel ViewModel for profile data
 * @param onPlayGame Callback to start playing games
 * @param onSettings Callback to open settings
 * @param onLogout Callback to log out
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KidHomeScreen(
    currentUser: User,
    profileViewModel: ProfileViewModel,
    onPlayGame: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val totalCompleted by profileViewModel.totalGamesCompleted.collectAsStateWithLifecycle()
    val averageScore by profileViewModel.averageScore.collectAsStateWithLifecycle()
    val level1Completion by profileViewModel.level1Completion.collectAsStateWithLifecycle()
    val level2Completion by profileViewModel.level2Completion.collectAsStateWithLifecycle()
    val linkedParent by profileViewModel.linkedParent.collectAsStateWithLifecycle()
    val kidProgress by profileViewModel.kidProgress.collectAsStateWithLifecycle()
    val linkDialogVisible by profileViewModel.linkParentDialogVisible.collectAsStateWithLifecycle()
    val inviteCodeInput by profileViewModel.linkParentInviteCode.collectAsStateWithLifecycle()
    val linkParentState by profileViewModel.linkParentState.collectAsStateWithLifecycle()

    // Load dashboard data on composition
    LaunchedEffect(currentUser.id) {
        profileViewModel.loadKidDashboard(currentUser.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Hello, ${currentUser.firstName}!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ready to learn?",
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
                    containerColor = PrimaryBlue,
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
            // Profile Card
            item {
                Card(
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
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = TextOnPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${currentUser.firstName} ${currentUser.lastName}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "@${currentUser.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            if (linkedParent != null) {
                                Text(
                                    text = "Linked to: ${linkedParent!!.firstName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryGreen
                                )
                            }
                        }
                    }
                }
            }

            // Statistics Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Your Progress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem("Games\nCompleted", totalCompleted.toString())
                            StatItem("Average\nScore", String.format("%.0f", averageScore))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Level Progress
                        Text(
                            text = "Level 1 (Easy)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            progress = { level1Completion / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SecondaryGreen,
                        )
                        Text(
                            text = "$level1Completion%",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Level 2 (Hard)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            progress = { level2Completion / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SecondaryPink,
                        )
                        Text(
                            text = "$level2Completion%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Play Button
            item {
                Button(
                    onClick = onPlayGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryGreen
                    )
                ) {
                    Text(
                        text = "🎮 Start Playing!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Link Parent Button
            if (linkedParent == null) {
                item {
                    OutlinedButton(
                        onClick = { profileViewModel.showLinkParentDialog() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Link to Parent Account")
                    }
                }
            }

            // Recent Activity
            item {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(kidProgress.take(5)) { progress ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (progress.completed) SuccessGreen.copy(alpha = 0.1f) else ErrorRed.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Level ${progress.level} - Game ${progress.gameNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (progress.completed) "Completed ✓" else "Attempted",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (progress.completed) SuccessGreen else ErrorRed
                            )
                            Text(
                                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                                    .format(Date(progress.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "Score: ${progress.score}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }
                }
            }
        }
    }

    // Link Parent Dialog
    if (linkDialogVisible) {
        AlertDialog(
            onDismissRequest = { profileViewModel.hideLinkParentDialog() },
            title = { Text("Link to Parent") },
            text = {
                Column {
                    Text("Enter your parent's invite code:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inviteCodeInput,
                        onValueChange = { profileViewModel.updateInviteCode(it) },
                        label = { Text("Invite Code") },
                        singleLine = true
                    )
                    if (linkParentState is LinkParentState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = (linkParentState as LinkParentState.Error).message,
                            color = ErrorRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        profileViewModel.linkToParent(currentUser)
                    }
                ) {
                    Text(if (linkParentState is LinkParentState.Loading) "Linking..." else "Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { profileViewModel.hideLinkParentDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
