package com.example.firstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.ui.theme.FirstAppTheme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirstAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantryListScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun PantryListScreen(modifier: Modifier = Modifier) {
    var pantryItems by remember { mutableStateOf<List<PantryItem>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showTable by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<PantryItem?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val retrofit = Retrofit.Builder()
                    .baseUrl("https://www.chriscalver.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                val service = retrofit.create(PantryApiService::class.java)
                pantryItems = service.getPantryItems()
            } catch (e: Exception) {
                error = e.localizedMessage ?: "Unknown error"
            }
        }
    }
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            error != null -> Text(
                text = "Error: $error",
                color = Color.Red,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            pantryItems == null -> Text(
                text = "Loading...",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Leesy's",
                        style = MaterialTheme.typography.displayLarge, // much larger text
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.pantrypro),
                        contentDescription = "PantryPro Logo",
                        modifier = Modifier
                            .height(120.dp)
                            .padding(bottom = 16.dp)
                    )
                    Text(
                        text = "PantryPro",
                        style = MaterialTheme.typography.headlineLarge, // large text
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Button(
                        onClick = { showTable = !showTable },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(if (showTable) "Hide Table" else "Show Table")
                    }
                    if (showTable) {
                        if (itemToDelete != null) {
                            AlertDialog(
                                onDismissRequest = { itemToDelete = null },
                                title = { Text("Confirm Delete") },
                                text = { Text("Are you sure you want to delete '${itemToDelete?.name}'?") },
                                confirmButton = {
                                    Button(onClick = {
                                        scope.launch {
                                            try {
                                                val retrofit = Retrofit.Builder()
                                                    .baseUrl("https://www.chriscalver.com/")
                                                    .addConverterFactory(GsonConverterFactory.create())
                                                    .build()
                                                val service = retrofit.create(PantryApiService::class.java)
                                                val response = service.deletePantryItem(itemToDelete!!.id)
                                                if (response.isSuccessful) {
                                                    pantryItems = pantryItems!!.filter { it.id != itemToDelete!!.id }
                                                } else {
                                                    error = "Delete failed: ${'$'}{response.code()}"
                                                }
                                            } catch (e: Exception) {
                                                error = e.localizedMessage ?: "Unknown error"
                                            }
                                            itemToDelete = null
                                        }
                                    }) {
                                        Text("Delete")
                                    }
                                },
                                dismissButton = {
                                    Button(onClick = { itemToDelete = null }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp) // Even smaller max height
                        ) {
                            items(pantryItems!!, key = { it.id }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF5F5F5), shape = RoundedCornerShape(8.dp))
                                        .padding(vertical = 4.dp, horizontal = 6.dp)
                                        .border(0.5.dp, Color.LightGray, shape = RoundedCornerShape(8.dp))
                                        .padding(bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.name.orEmpty(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .padding(start = 8.dp) // Add left padding
                                    )
                                    Text(
                                        text = item.location.orEmpty(),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (item.isHot == true) "\uD83D\uDD25" else "",
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        modifier = Modifier.weight(0.7f),
                                    )
                                    Text(
                                        text = item.size.orEmpty(),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    Text(
                                        text = item.description.orEmpty(),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.5f)
                                    )
                                    IconButton(
                                        onClick = {}, // No functionality yet
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { itemToDelete = item },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFD32F2F), // Material red
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FirstAppTheme {
        Greeting("Android")
    }
}