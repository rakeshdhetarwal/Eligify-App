package com.example.schemefinder

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// 👇 DashTheme object HATA DIYA HAI. Ab direct MaterialTheme use hoga! 👇

data class SchemeData(val type: String, val title: String, val desc: String, val filterTag: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, categoryName: String) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = when (categoryName.uppercase()) {
        "STUDENT" -> listOf("All", "Scholarships", "Internships", "Free Courses", "Education Loans")
        "FARMER" -> listOf("All", "Govt Schemes", "KCC Loans", "Crop Insurance", "Market Rates")
        "FEMALE / WIDOW" -> listOf("All", "Microfinance", "Pension", "Self Employment")
        "JOB SEEKER" -> listOf("All", "Govt Jobs", "Private Jobs", "Skill Training")
        else -> listOf("All", "Latest Schemes", "Updates")
    }

    val allSchemes = when (categoryName.uppercase()) {
        "STUDENT" -> listOf(
            SchemeData("SCHOLARSHIP", "Post Matric Scholarship", "Financial assistance for SC/ST/OBC students studying at post-matriculation or post-secondary stage.", "Scholarships"),
            SchemeData("INTERNSHIP", "Google Summer of Code", "A global, online program focused on bringing new contributors into open source software development.", "Internships"),
            SchemeData("FREE COURSE", "PMKVY Skill Certification", "Free industry-relevant skill training to help youth secure better livelihoods.", "Free Courses"),
            SchemeData("LOAN", "Vidyalakshmi Education Loan", "Single window IT platform for students to access information and make applications for educational loans.", "Education Loans")
        )
        "FARMER" -> listOf(
            SchemeData("SCHEME", "PM Kisan Samman Nidhi", "Income support of ₹6,000 per year in three equal installments to all landholding farmer families.", "Govt Schemes"),
            SchemeData("SCHEME", "PM Kusum Yojana", "Massive subsidies on solar water pumps and grid-connected solar power plants for farmers.", "Govt Schemes"),
            SchemeData("LOAN", "Kisan Credit Card (KCC)", "Short-term credit limits for crops, animal husbandry, and fisheries at highly concessional interest rates.", "KCC Loans"),
            SchemeData("INSURANCE", "PM Fasal Bima Yojana", "Comprehensive insurance cover against crop failure helping in stabilizing the income of farmers.", "Crop Insurance"),
            SchemeData("MARKET UPDATE", "Surat APMC Mandi Bhav", "Live rates: Wheat (Lokwan) ₹2,850/qtl | Cotton ₹7,400/qtl | Onion ₹2,100/qtl. Click to view all crops.", "Market Rates")
        )
        else -> listOf(
            SchemeData("SCHEME", "General Public Welfare", "Financial assistance and support for citizens.", "Latest Schemes")
        )
    }

    val filteredSchemes = allSchemes.filter { scheme ->
        val matchesFilter = selectedFilter == "All" || scheme.filterTag == selectedFilter
        val matchesSearch = searchQuery.isBlank() ||
                scheme.title.contains(searchQuery, ignoreCase = true) ||
                scheme.desc.contains(searchQuery, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController, categoryName = categoryName)
        },
        containerColor = MaterialTheme.colorScheme.background // Dynamic Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Menu, "Menu", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Smart Scheme Finder", color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold) // Dynamic Text
                }
                IconButton(onClick = { navController.navigate("user_profile/$categoryName") }) {
                    Icon(Icons.Default.Person, contentDescription = "Profile", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search specific schemes...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = {
                    IconButton(onClick = { /* Filter */ }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            when (categoryName.uppercase()) {
                "STUDENT" -> StudentWidgets()
                "FARMER" -> FarmerWidgets()
                "FEMALE / WIDOW" -> FemaleWidgets()
                "JOB SEEKER" -> JobSeekerWidgets()
                "GOVT. EMPLOYEE" -> GovtEmployeeWidgets()
                else -> DefaultWidgets()
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filters) { filter ->
                    FilterChipUI(
                        text = filter,
                        isSelected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Recommended for you", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(16.dp))

            if (filteredSchemes.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.SearchOff, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No schemes found", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                }
            } else {
                filteredSchemes.forEach { scheme ->
                    SchemeFeedCard(scheme.type, scheme.title, scheme.desc, navController)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun FilterChipUI(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, // Selected par white acha lagta hai
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun BottomNavigationBar(navController: NavController, categoryName: String) {
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Dashboard", "My Schemes", "Profile")
    val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Person)

    NavigationBar(
        modifier = Modifier.shadow(elevation = 16.dp, spotColor = Color.Black),
        containerColor = MaterialTheme.colorScheme.surface, // Dynamic Bottom Bar
        tonalElevation = 0.dp
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = { Icon(icons[index], contentDescription = item) },
                label = { Text(item, fontWeight = if (selectedItem == index) FontWeight.Bold else FontWeight.Medium) },
                selected = selectedItem == index,
                onClick = {
                    selectedItem = index
                    if (index == 1) navController.navigate("my_schemes")
                    else if (index == 2) navController.navigate("user_profile/$categoryName")
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun StudentWidgets() {
    InfoWidgetCard("Career Guidance", Icons.Default.Star, Color(0xFFB388FF)) {
        Text("• Free Webinar: CUET Prep (Tomorrow, 4PM)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text("• 20+ New Govt Internships listed today", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun FarmerWidgets() {
    InfoWidgetCard("Weather Alert", Icons.Default.Warning, Color(0xFF64B5F6)) {
        Text("Clear skies expected for the next 3 days. Good time for harvesting.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun FemaleWidgets() {
    InfoWidgetCard("Microfinance & SHGs", Icons.Default.Face, Color(0xFFF06292)) {
        Text("Local SHG Network:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("12 Active Groups in your district", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun JobSeekerWidgets() {
    InfoWidgetCard("Employment Exchange", Icons.AutoMirrored.Filled.List, MaterialTheme.colorScheme.primary) {
        Text("Your profile is matched with 5 new Govt. contractual jobs today.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun GovtEmployeeWidgets() {
    InfoWidgetCard("Employee Benefits", Icons.Default.Info, Color(0xFF7986CB)) {
        Text("Check new DA allowance updates and housing loan schemes.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DefaultWidgets() {
    InfoWidgetCard("Latest Updates", Icons.Default.Notifications, MaterialTheme.colorScheme.primary) {
        Text("Keep your documents updated for quick scheme matching.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun InfoWidgetCard(title: String, icon: ImageVector, iconColor: Color, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun SchemeFeedCard(type: String, title: String, desc: String, navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = type,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(6.dp))

            Text(desc, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { navController.navigate("scheme_details") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Apply Now", color = Color.White, fontWeight = FontWeight.Bold) // Button text hamesha white rahega
                }
                OutlinedButton(
                    onClick = { navController.navigate("scheme_details") },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface) // Button text theme ke hisaab se
                ) {
                    Text("View Steps")
                }
            }
        }
    }
}