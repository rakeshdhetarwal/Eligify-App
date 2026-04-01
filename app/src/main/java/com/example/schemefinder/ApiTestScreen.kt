package com.example.schemefinder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

// 1. THE BRAIN (ViewModel): Ye background mein API call karta hai
class ApiTestViewModel : ViewModel() {
    var schemesList by mutableStateOf<List<TestScheme>>(emptyList())
    var isLoading by mutableStateOf(true)
    var errorMessage by mutableStateOf("")

    init {
        fetchData() // Jaise hi screen khule, data le aao
    }

    private fun fetchData() {
        viewModelScope.launch {
            try {
                // Internet se data maango
                val response = RetrofitClient.apiService.getTestSchemes()
                schemesList = response
                isLoading = false
            } catch (e: Exception) {
                // Agar internet band ho ya koi error aaye
                errorMessage = "Error: Internet on hai na? \n${e.message}"
                isLoading = false
            }
        }
    }
}

// 2. THE UI (Screen): Ye data ko design karke dikhata hai
@Composable
fun ApiTestScreen(viewModel: ApiTestViewModel = viewModel()) {
    val bgDark = Color(0xFF121212)
    val cardDark = Color(0xFF161618)
    val accentGreen = Color(0xFF00C853)

    Column(modifier = Modifier.fillMaxSize().background(bgDark).padding(16.dp)) {
        Text("Live API Test 🚀", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))

        // Loading ghoomne wala pahiya
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentGreen)
            }
        }
        // Agar error aaye
        else if (viewModel.errorMessage.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(viewModel.errorMessage, color = Color.Red, fontSize = 16.sp)
            }
        }
        // Data aane par List bana do
        else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(viewModel.schemesList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = cardDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("ID: ${item.id}", color = accentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.title.uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.body, color = Color.LightGray, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}