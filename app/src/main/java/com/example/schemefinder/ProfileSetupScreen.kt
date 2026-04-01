package com.example.schemefinder

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.IOException
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// 🔥 NAYA: onSaveProfile parameter add kiya
fun ProfileSetupScreen(navController: NavController, categoryName: String, onSaveProfile: (String, String) -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var annualIncome by remember { mutableStateOf("") }

    var stateExpanded by remember { mutableStateOf(false) }
    var selectedState by remember { mutableStateOf("Delhi") }
    val states = listOf("Delhi", "Gujarat", "Maharashtra", "Uttar Pradesh", "Rajasthan","punjab")

    var categoryExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("General") }
    val categories = listOf("General", "OBC", "SC", "ST")

    var educationExpanded by remember { mutableStateOf(false) }
    var selectedEducation by remember { mutableStateOf("Graduate") }
    val educations = listOf("10th Pass", "12th Pass", "Graduate", "Post Graduate")

    val occupation = categoryName.uppercase()
    val context = LocalContext.current

    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    var isScanning by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            isScanning = true
            Toast.makeText(context, "Scanning Document... Please wait ✨", Toast.LENGTH_SHORT).show()
            try {
                val image = InputImage.fromFilePath(context, uri)
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        isScanning = false
                        val extractedText = visionText.text
                        val lines = extractedText.split("\n")
                        if (lines.isNotEmpty()) {
                            val nameLine = lines.find { it.length in 4..25 && !it.contains(Regex("[0-9]")) && !it.lowercase().contains("govt") }
                            if (nameLine != null) { fullName = nameLine.trim() }

                            val yearRegex = Regex("(19\\d{2}|20\\d{2})")
                            val yearMatch = yearRegex.find(extractedText)
                            if (yearMatch != null) {
                                val birthYear = yearMatch.value.toInt()
                                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                                age = (currentYear - birthYear).toString()
                            }
                            Toast.makeText(context, "Magic Fill Complete! 🪄", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener { e ->
                        isScanning = false
                        Toast.makeText(context, "Failed to read document!", Toast.LENGTH_SHORT).show()
                    }
            } catch (e: IOException) {
                isScanning = false
                e.printStackTrace()
            }
        }
    }

    val dynamicTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = MaterialTheme.colorScheme.primary, unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = MaterialTheme.colorScheme.primary, focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp).imePadding().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Complete Your Profile", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Help us find the best schemes for you", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), enabled = !isScanning,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Auto Fill", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (isScanning) "Scanning with AI..." else "Auto-Fill with Aadhar/ID", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), colors = dynamicTextFieldColors)
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp), colors = dynamicTextFieldColors)
                    ExposedDropdownMenuBox(expanded = stateExpanded, onExpandedChange = { stateExpanded = !stateExpanded }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = selectedState, onValueChange = {}, readOnly = true, label = { Text("State") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) }, modifier = Modifier.menuAnchor(), shape = RoundedCornerShape(12.dp), colors = dynamicTextFieldColors)
                        ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }, modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                            states.forEach { item -> DropdownMenuItem(text = { Text(item, color = MaterialTheme.colorScheme.onSurface) }, onClick = { selectedState = item; stateExpanded = false }) }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = selectedCategory, onValueChange = {}, readOnly = true, label = { Text("Category") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }, modifier = Modifier.menuAnchor(), shape = RoundedCornerShape(12.dp), colors = dynamicTextFieldColors)
                        ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }, modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                            categories.forEach { item -> DropdownMenuItem(text = { Text(item, color = MaterialTheme.colorScheme.onSurface) }, onClick = { selectedCategory = item; categoryExpanded = false }) }
                        }
                    }
                    OutlinedTextField(value = annualIncome, onValueChange = { annualIncome = it }, label = { Text("Annual Income (₹)") }, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp), colors = dynamicTextFieldColors)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(expanded = educationExpanded, onExpandedChange = { educationExpanded = !educationExpanded }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = selectedEducation, onValueChange = {}, readOnly = true, label = { Text("Education") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = educationExpanded) }, modifier = Modifier.menuAnchor(), shape = RoundedCornerShape(12.dp), colors = dynamicTextFieldColors)
                        ExposedDropdownMenu(expanded = educationExpanded, onDismissRequest = { educationExpanded = false }, modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                            educations.forEach { item -> DropdownMenuItem(text = { Text(item, color = MaterialTheme.colorScheme.onSurface) }, onClick = { selectedEducation = item; educationExpanded = false }) }
                        }
                    }
                    OutlinedTextField(value = occupation, onValueChange = {}, readOnly = true, enabled = false, label = { Text("Occupation") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant, disabledBorderColor = MaterialTheme.colorScheme.outline, disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant, disabledContainerColor = MaterialTheme.colorScheme.surface))
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        if (fullName.isNotBlank() && age.isNotBlank() && annualIncome.isNotBlank()) {
                            // 🔥 NAYA: Yahan humne data memory mein save kar diya!
                            onSaveProfile(fullName, selectedState)
                            navController.navigate("dashboard/$categoryName")
                        } else {
                            Toast.makeText(context, "Please fill in all the required details!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) { Text("Complete Setup", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) }
            }
        }
    }
}