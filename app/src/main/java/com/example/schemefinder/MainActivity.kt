package com.example.schemefinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.schemefinder.ui.theme.SchemeFinderTheme

// 🔥 Translation Engine
object Translator {
    fun get(key: String, lang: String): String {
        val dictionary = mapOf(
            "English" to mapOf(
                "app_name_1" to "Smart Scheme",
                "app_name_2" to "FINDER",
                "subtitle" to "Discover government benefits tailored just for you. Apply instantly.",
                "ai_match" to "🤖 AI Match",
                "quick_apply" to "⚡ Quick Apply",
                "get_started" to "Get Started",
                "dev_mode" to "Developer Mode: Test Live API",
                "who_are_you" to "Who are you?",
                "select_category" to "Select your category to customize your feed.",
                "settings" to "Settings"
            ),
            "हिंदी (Hindi)" to mapOf(
                "app_name_1" to "स्मार्ट योजना",
                "app_name_2" to "खोजक",
                "subtitle" to "सिर्फ आपके लिए बनी सरकारी योजनाएं खोजें और तुरंत आवेदन करें।",
                "ai_match" to "🤖 AI मैच",
                "quick_apply" to "⚡ तुरंत अप्लाई",
                "get_started" to "शुरू करें",
                "dev_mode" to "डेवलपर मोड: लाइव API टेस्ट",
                "who_are_you" to "आप कौन हैं?",
                "select_category" to "अपनी फीड को कस्टमाइज़ करने के लिए अपनी श्रेणी चुनें।",
                "settings" to "सेटिंग्स"
            ),
            "ગુજરાતી (Gujarati)" to mapOf(
                "app_name_1" to "સ્માર્ટ યોજના",
                "app_name_2" to "શોધક",
                "subtitle" to "ફક્ત તમારા માટે બનાવેલ સરકારી યોજનાઓ શોધો અને તરત જ અરજી કરો.",
                "ai_match" to "🤖 AI મેચ",
                "quick_apply" to "⚡ ઝડપી અરજી",
                "get_started" to "શરૂ કરો",
                "dev_mode" to "ડેવલપર મોડ: લાઇવ API ટેસ્ટ",
                "who_are_you" to "તમે કોણ છો?",
                "select_category" to "તમારી ફીડને કસ્ટમાઇઝ કરવા માટે તમારી શ્રેણી પસંદ કરો.",
                "settings" to "સેટિંગ્સ"
            )
        )
        return dictionary[lang]?.get(key) ?: key
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkMode by remember { mutableStateOf(false) }
            // 🔥 Global Language State
            var currentLanguage by remember { mutableStateOf("English") }

            SchemeFinderTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        isDarkMode = isDarkMode,
                        onDarkModeChange = { isDarkMode = it },
                        currentLanguage = currentLanguage,
                        onLanguageChange = { currentLanguage = it }
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    isDarkMode: Boolean, onDarkModeChange: (Boolean) -> Unit,
    currentLanguage: String, onLanguageChange: (String) -> Unit
) {
    val navController = rememberNavController()

    // 🔥 MEMORY WAPAS ADD KI HAI (Profile data ke liye)
    var globalUserName by remember { mutableStateOf("User Name") }
    var globalUserState by remember { mutableStateOf("State, India") }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                currentLanguage = currentLanguage,
                onGetStartedClick = { navController.navigate("selection") },
                onTestApiClick = { navController.navigate("api_test") }
            )
        }

        composable("api_test") { ApiTestScreen() }

        composable("selection") {
            SelectionScreen(navController = navController, currentLanguage = currentLanguage)
        }

        composable("login") { LoginScreen(navController = navController) }

        composable("signup/{categoryName}") { backStackEntry ->
            val category = backStackEntry.arguments?.getString("categoryName") ?: "User"
            SignUpScreen(navController = navController, categoryName = category)
        }

        composable("profile/{categoryName}") { backStackEntry ->
            val category = backStackEntry.arguments?.getString("categoryName") ?: "User"
            ProfileSetupScreen(
                navController = navController,
                categoryName = category,
                onSaveProfile = { name, state ->
                    globalUserName = name
                    globalUserState = state
                }
            )
        }

        composable("dashboard/{categoryName}") { backStackEntry ->
            val category = backStackEntry.arguments?.getString("categoryName") ?: "User"
            DashboardScreen(navController = navController, categoryName = category)
        }
        composable("scheme_details") { SchemeDetailScreen(navController = navController) }
        composable("my_schemes") { MySchemesScreen(navController = navController) }

        composable("user_profile/{categoryName}") { backStackEntry ->
            val category = backStackEntry.arguments?.getString("categoryName") ?: "User"
            UserProfileScreen(
                navController = navController,
                categoryName = category,
                userName = globalUserName,
                userState = globalUserState
            )
        }

        composable("settings") {
            SettingsScreen(
                navController = navController,
                isDarkMode = isDarkMode,
                onDarkModeChange = onDarkModeChange,
                currentLanguage = currentLanguage,
                onLanguageChange = onLanguageChange
            )
        }

        composable("privacy_policy") { PrivacyPolicyScreen(navController = navController) }
        composable("about_app") { AboutScreen(navController = navController) }
    }
}

// 🔥 NAYA: PREMIUM & FIXED HOME SCREEN (No Scrolling) + Translations
@Composable
fun HomeScreen(currentLanguage: String, onGetStartedClick: () -> Unit, onTestApiClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp), // Yahan se scroll hata diya hai!
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.weight(1f))

        // 🌟 Premium Logo
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Star, contentDescription = "Logo", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(54.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 🌟 Brand Title
        Text(
            text = Translator.get("app_name_1", currentLanguage),
            fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center
        )
        Text(
            text = Translator.get("app_name_2", currentLanguage),
            fontSize = 38.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🌟 Subtitle
        Text(
            text = Translator.get("subtitle", currentLanguage),
            fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, lineHeight = 22.sp, modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 🌟 Modern Tags (Translated)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            ModernChip(Translator.get("ai_match", currentLanguage))
            Spacer(modifier = Modifier.width(12.dp))
            ModernChip(Translator.get("quick_apply", currentLanguage))
        }

        Spacer(modifier = Modifier.weight(1.5f)) // Buttons ko neeche dhakelta hai

        // 🌟 Main Action Button
        Button(
            onClick = onGetStartedClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(60.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
        ) {
            Text(Translator.get("get_started", currentLanguage), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(12.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🌟 Developer Button
        TextButton(onClick = onTestApiClick) {
            Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(Translator.get("dev_mode", currentLanguage), color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// Chote aur clean chips ke liye function
@Composable
fun ModernChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun SelectionScreen(navController: NavController, currentLanguage: String) {
    val categories = listOf(
        CategoryData("Student", Icons.Default.Person),
        CategoryData("Farmer", Icons.Default.Home),
        CategoryData("Female / Widow", Icons.Default.Face),
        CategoryData("Job Seeker", Icons.Default.Search),
        CategoryData("Govt. Employee", Icons.Default.AccountBox),
        CategoryData("Other", Icons.Default.Info)
    )

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(Translator.get("who_are_you", currentLanguage), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        Text(Translator.get("select_category", currentLanguage), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(32.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(categories) { category ->
                DarkSelectionCard(data = category, navController = navController)
            }
        }
    }
}

@Composable
fun DarkSelectionCard(data: CategoryData, navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(20.dp)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)).clickable {
            val safeRouteName = android.net.Uri.encode(data.name)
            navController.navigate("signup/$safeRouteName")
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            Icon(imageVector = data.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = data.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        }
    }
}

data class CategoryData(val name: String, val icon: ImageVector)