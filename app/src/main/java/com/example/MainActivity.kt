package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Workspace
import com.example.ui.screens.*
import com.example.ui.theme.AstraTheme
import com.example.ui.theme.LocalAstraColors
import com.example.ui.viewmodel.AstraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val astraViewModel: AstraViewModel = viewModel()
            val userProfile by astraViewModel.userProfile.collectAsState()

            if (userProfile == null || userProfile?.isFirstLaunch == true) {
                // First launch welcome configuration wizard
                WelcomeWizard(
                    viewModel = astraViewModel,
                    onFinished = {
                        // Reload or navigation triggers are handled automatically via StateFlow
                    }
                )
            } else {
                // Astra OS Desktop/Mobile main environment
                AstraMainContainer(viewModel = astraViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstraMainContainer(viewModel: AstraViewModel) {
    val activeWorkspace by viewModel.currentWorkspace.collectAsState()
    val workspaces by viewModel.workspaces.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()

    // Determine current theme settings
    val activeTheme = activeWorkspace?.themeName ?: "Liquid Glass"
    val activeAccent = activeWorkspace?.accentColorHex ?: "#00D2FF"

    var showWorkspaceCreator by remember { mutableStateOf(false) }
    var newWorkspaceName by remember { mutableStateOf("") }
    var newWorkspaceIcon by remember { mutableStateOf("📚") }

    var showThemeCustomizer by remember { mutableStateOf(false) }

    AstraTheme(themeName = activeTheme, customAccentHex = activeAccent) {
        val colors = LocalAstraColors.current

        // Dynamic navigation tabs
        val navItems = listOf(
            NavigationItem("dashboard", "Dashboard", Icons.Filled.Dashboard),
            NavigationItem("planner", "Planner", Icons.Filled.CalendarMonth),
            NavigationItem("habits", "Habits", Icons.Filled.DirectionsRun),
            NavigationItem("academic", "Academics", Icons.Filled.School),
            NavigationItem("notes", "Notes Vault", Icons.Filled.Book),
            NavigationItem("analytics", "Analytics", Icons.Filled.Analytics),
            NavigationItem("garden", "Garden Room", Icons.Filled.LocalFlorist)
        )

        // Adaptive Navigation checking using BoxWithConstraints
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.backgroundBrush)
                .drawBehind {
                    if (activeTheme == "Artistic Flair") {
                        // Top-left radial glow (Blue)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x332563EB), Color.Transparent),
                                center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, -size.height * 0.1f),
                                radius = size.minDimension * 0.6f
                            ),
                            radius = size.minDimension * 0.6f,
                            center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, -size.height * 0.1f)
                        )
                        // Bottom-right radial glow (Purple)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x1F9333EA), Color.Transparent),
                                center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 1.1f),
                                radius = size.minDimension * 0.6f
                            ),
                            radius = size.minDimension * 0.6f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 1.1f)
                        )
                    }
                }
        ) {
            val isWideScreen = maxWidth > 650.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Left Navigation Rail for Foldables, Tablets, Desktop & Web
                if (isWideScreen) {
                    Column(
                        modifier = Modifier
                            .width(220.dp)
                            .fillMaxHeight()
                            .background(colors.cardBackground)
                            .border(
                                width = 1.dp,
                                color = colors.cardBorderColor,
                                shape = RoundedCornerShape(0.dp)
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Title / Logo Area
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "Astra OS",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textColor,
                                fontFamily = colors.fontFamily
                            )
                        }

                        // Nav buttons
                        navItems.forEach { item ->
                            val isSelected = currentScreen == item.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) colors.accentColor.copy(alpha = 0.12f) else Color.Transparent)
                                    .border(0.5.dp, if (isSelected) colors.accentColor else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.navigateTo(item.id) }
                                    .padding(vertical = 12.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) colors.accentColor else colors.textColorSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) colors.textColor else colors.textColorSecondary,
                                    fontFamily = colors.fontFamily
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Theme customizer launcher
                        Button(
                            onClick = { showThemeCustomizer = true },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentColor, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = "Theme", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Theme Engine", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = colors.fontFamily)
                        }
                    }
                }

                // Main Core Subsystem area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    // Top Bar Workspace controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Workspace Selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.cardBackground)
                                .border(0.5.dp, colors.cardBorderColor, RoundedCornerShape(12.dp))
                                .clickable { showWorkspaceCreator = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = activeWorkspace?.icon ?: "📚", fontSize = 16.sp)
                            Text(
                                text = activeWorkspace?.name ?: "Main Workspace",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textColor,
                                fontFamily = colors.fontFamily
                            )
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select", tint = colors.textColor, modifier = Modifier.size(16.dp))
                        }

                        // Mini icons launcher on compact screens
                        if (!isWideScreen) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = { showThemeCustomizer = true },
                                    modifier = Modifier.background(colors.cardBackground, CircleShape)
                                ) {
                                    Icon(Icons.Filled.Palette, contentDescription = "Themes", tint = colors.textColor, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Active screen content area
                    Box(modifier = Modifier.weight(1f)) {
                        when (currentScreen) {
                            "dashboard" -> DashboardScreen(viewModel = viewModel)
                            "planner" -> PlannerScreen(viewModel = viewModel)
                            "habits" -> HabitsScreen(viewModel = viewModel)
                            "academic" -> AcademicScreen(viewModel = viewModel)
                            "notes" -> NotesDiaryScreen(viewModel = viewModel)
                            "analytics" -> AnalyticsScreen(viewModel = viewModel)
                            "garden" -> GardenScreen(viewModel = viewModel)
                            else -> DashboardScreen(viewModel = viewModel)
                        }
                    }

                    // Bottom navigation for phone layouts
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = colors.cardBackground,
                            tonalElevation = 8.dp,
                            modifier = Modifier.border(0.5.dp, colors.cardBorderColor, RoundedCornerShape(0.dp))
                        ) {
                            navItems.forEach { item ->
                                val isSelected = currentScreen == item.id
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(item.id) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (isSelected) colors.accentColor else colors.textColorSecondary
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label.split(" ").first(),
                                            fontSize = 9.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) colors.textColor else colors.textColorSecondary,
                                            fontFamily = colors.fontFamily
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = colors.accentColor.copy(alpha = 0.15f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: WORKSPACE MANAGER & CREATOR ---
    if (showWorkspaceCreator) {
        AlertDialog(
            onDismissRequest = { showWorkspaceCreator = false },
            title = { Text("Select Workspace / Create", color = LocalAstraColors.current.textColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("CHOOSE ACTIVE SUBSYSTEM", fontSize = 11.sp, color = LocalAstraColors.current.textColorSecondary, fontWeight = FontWeight.Bold)
                    
                    // List existing workspaces
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState())
                    ) {
                        workspaces.forEach { ws ->
                            val isCurrent = ws.id == activeWorkspace?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCurrent) LocalAstraColors.current.accentColor.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.03f))
                                    .clickable {
                                        viewModel.selectWorkspace(ws)
                                        showWorkspaceCreator = false
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = ws.icon, fontSize = 16.sp)
                                Text(
                                    text = ws.name,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = LocalAstraColors.current.textColor
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (isCurrent) {
                                    Icon(Icons.Filled.Check, contentDescription = "Active", tint = LocalAstraColors.current.accentColor, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Divider(color = LocalAstraColors.current.textColorSecondary.copy(alpha = 0.1f))

                    Text("CREATE NEW WORKSPACE", fontSize = 11.sp, color = LocalAstraColors.current.textColorSecondary, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = newWorkspaceName,
                        onValueChange = { newWorkspaceName = it },
                        label = { Text("Workspace Name (e.g. Work, Gym)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newWorkspaceIcon,
                        onValueChange = { newWorkspaceIcon = it },
                        label = { Text("Icon Emoji (e.g. 🏋)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newWorkspaceName.isNotBlank()) {
                            viewModel.addWorkspace(newWorkspaceName, newWorkspaceIcon, activeTheme, activeAccent)
                            newWorkspaceName = ""
                            newWorkspaceIcon = "📚"
                            showWorkspaceCreator = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LocalAstraColors.current.accentColor, contentColor = Color.Black)
                ) {
                    Text("ADD WORKSPACE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWorkspaceCreator = false }) {
                    Text("CLOSE", color = LocalAstraColors.current.textColorSecondary)
                }
            },
            containerColor = LocalAstraColors.current.cardBackground
        )
    }

    // --- DIALOG: SYSTEM THEME & ACCENT ENGINE ---
    if (showThemeCustomizer) {
        val themes = listOf("Liquid Glass", "Cyberpunk", "Forest", "Minimal", "AMOLED", "Pastel", "Artistic Flair")
        val accents = listOf(
            "#00D2FF" to "Sky Cyan",
            "#FF007F" to "Neon Rose",
            "#81C784" to "Moss Green",
            "#FFB74D" to "Sunset Amber",
            "#E040FB" to "Orchid Purple",
            "#FF8A80" to "Pastel Coral"
        )

        AlertDialog(
            onDismissRequest = { showThemeCustomizer = false },
            title = { Text("Theme Customizer Engine", color = LocalAstraColors.current.textColor, fontFamily = LocalAstraColors.current.fontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("VISUAL STYLE DESIGN", fontSize = 11.sp, color = LocalAstraColors.current.textColorSecondary, fontWeight = FontWeight.Bold, fontFamily = LocalAstraColors.current.fontFamily)
                    
                    themes.chunked(3).forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowThemes.forEach { themeName ->
                                val isSelected = themeName == activeTheme
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) LocalAstraColors.current.accentColor.copy(alpha = 0.2f)
                                            else Color.White.copy(alpha = 0.05f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) LocalAstraColors.current.accentColor else Color.White.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.updateTheme(themeName, activeAccent) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = themeName,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) LocalAstraColors.current.accentColor else LocalAstraColors.current.textColor,
                                        fontFamily = LocalAstraColors.current.fontFamily
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ACCENT HIGHLIGHT", fontSize = 11.sp, color = LocalAstraColors.current.textColorSecondary, fontWeight = FontWeight.Bold, fontFamily = LocalAstraColors.current.fontFamily)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        accents.forEach { (hex, name) ->
                            val isSelected = hex == activeAccent
                            val color = Color(android.graphics.Color.parseColor(hex))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) LocalAstraColors.current.textColor else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateTheme(activeTheme, hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(LocalAstraColors.current.textColor)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showThemeCustomizer = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LocalAstraColors.current.accentColor, contentColor = Color.Black)
                ) {
                    Text("APPLY ENVIRONMENT")
                }
            },
            containerColor = LocalAstraColors.current.cardBackground
        )
    }
}

data class NavigationItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)
