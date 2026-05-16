package com.gramayatri.app.ui.screens.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.gramayatri.app.data.models.UserProfile
import com.gramayatri.app.ui.theme.*
import com.gramayatri.app.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onNavigateToAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val userProfile by authViewModel.userProfile.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEditSheet by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) },
                actions = {
                    IconButton(onClick = { showEditSheet = true }) {
                        Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Hero Header ──────────────────────────────────────────────────
            ProfileHeroCard(profile = userProfile)

            // ── Stats ────────────────────────────────────────────────────────
            Spacer(Modifier.height(16.dp))
            ContributionStatsCard(profile = userProfile)

            // ── Menu Items ────────────────────────────────────────────────────
            Spacer(Modifier.height(16.dp))
            if (userProfile?.isAdmin == true) {
                SectionTitle("Admin")
                ProfileMenuItem(Icons.Outlined.AdminPanelSettings, "Admin Portal", "Manage routes and community alerts") {
                    onNavigateToAdmin()
                }
                Spacer(Modifier.height(8.dp))
            }

            SectionTitle("Account")
            ProfileMenuItem(Icons.Outlined.Person, "Personal Information", "Name, phone, village") {}
            ProfileMenuItem(Icons.Outlined.Notifications, "Notification Preferences", "Alerts, route updates") {}
            ProfileMenuItem(Icons.Outlined.FavoriteBorder, "Saved Routes", "View your favourites") {}
            ProfileMenuItem(Icons.Outlined.DarkMode, "Dark Mode", "Adapt to night travel") {}

            Spacer(Modifier.height(8.dp))
            SectionTitle("Community")
            ProfileMenuItem(Icons.Outlined.Leaderboard, "Leaderboard", "Top community reporters") {}
            ProfileMenuItem(Icons.Outlined.Star, "My Badges", "View earned achievements") {}
            ProfileMenuItem(Icons.Outlined.History, "Report History", "Your past reports") {}

            Spacer(Modifier.height(8.dp))
            SectionTitle("App")
            ProfileMenuItem(Icons.Outlined.Language, "Language", "English / ಕನ್ನಡ / తెలుగు") {
                showLanguageDialog = true
            }
            ProfileMenuItem(Icons.Outlined.Help, "Help & Support", "FAQs and contact") {}
            ProfileMenuItem(Icons.Outlined.Info, "About Grama-Yatri", "v2.0 - Made for Rural India") {}

            Spacer(Modifier.height(16.dp))

            // ── Logout Button ────────────────────────────────────────────────
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.4f))
            ) {
                Icon(Icons.Filled.Logout, null, tint = AlertRed)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = AlertRed, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(32.dp))
        }

        // Logout dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                icon = { Icon(Icons.Filled.Logout, null, tint = AlertRed) },
                title = { Text("Sign Out?", fontWeight = FontWeight.Bold) },
                text = { Text("You'll need to sign in again to report bus locations.") },
                confirmButton = {
                    Button(
                        onClick = {
                            authViewModel.signOut()
                            showLogoutDialog = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                    ) { Text("Sign Out") }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
                }
            )
        }

        // Language dialog
        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = { Text("Select Language", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        val languages = listOf("en" to "English", "kn" to "ಕನ್ನಡ", "te" to "తెలుగు")
                        languages.forEach { (code, name) ->
                            TextButton(
                                onClick = {
                                    // Set app locale using AppCompatDelegate
                                    androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                                        androidx.core.os.LocaleListCompat.forLanguageTags(code)
                                    )
                                    showLanguageDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(name, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun ProfileHeroCard(profile: UserProfile?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(GreenPrimary, GreenLight, GreenSurface)))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (profile?.name?.firstOrNull() ?: "G").toString().uppercase(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                profile?.name ?: "Grama Yatri User",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                profile?.email ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            if (profile?.village?.isNotEmpty() == true) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Place, null, tint = AmberLight, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(profile.village, color = AmberLight, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Badge
            val badge = profile?.badge ?: "Newcomer"
            val badgeColor = when (badge) {
                "Champion"    -> AmberDark
                "Trusted"     -> Color(0xFF1565C0)
                "Contributor" -> GreenDark
                else          -> PassedGray
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    "⭐ $badge",
                    color = badgeColor,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ContributionStatsCard(profile: UserProfile?) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem("Reports", "${profile?.contributionCount ?: 0}", Icons.Filled.Campaign, AmberAccent)
            VerticalDivider()
            StatItem("Reputation", "${profile?.reputationScore ?: 100}", Icons.Filled.Star, GreenPrimary)
            VerticalDivider()
            StatItem("Routes", "${profile?.favoriteRoutes?.size ?: 0}", Icons.Filled.Favorite, Color(0xFFE91E63))
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .height(48.dp)
            .width(1.dp)
            .background(Divider)
    )
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = PassedGray, modifier = Modifier.size(20.dp))
    }
    HorizontalDivider(modifier = Modifier.padding(start = 74.dp, end = 20.dp), color = Divider, thickness = 0.5.dp)
}
