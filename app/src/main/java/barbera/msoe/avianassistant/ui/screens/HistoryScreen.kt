package barbera.msoe.avianassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import barbera.msoe.avianassistant.data.ClassificationRecord
import barbera.msoe.avianassistant.viewmodel.HistoryViewModel
import barbera.msoe.avianassistant.viewmodel.SortOption
import coil.compose.rememberAsyncImagePainter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import barbera.msoe.avianassistant.utils.format

@Composable
fun HistoryScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: HistoryViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application)
    )
    val records by viewModel.records
    val sortOption by viewModel.sortOption

    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.setSearchQuery("") // Reset search when screen closes
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SearchBar(searchText) {
            searchText = it
            viewModel.setSearchQuery(it)
        }

        Spacer(Modifier.height(8.dp))

        SortDropdown(sortOption) {
            viewModel.setSortOption(it)
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(records) { record ->
                HistoryListItem(record) {
                    navController.navigate("historyDetail/${record.id}")
                }
            }
        }
    }
}



@Composable
fun SearchBar(text: String, onTextChange: (String) -> Unit) {
    TextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text("Search by species or date") },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun SortDropdown(current: SortOption, onSortChange: (SortOption) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(onClick = { expanded = true }) {
            Text("Sort: ${current.name.lowercase().replaceFirstChar { it.uppercase() }}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOption.values().forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    onClick = {
                        onSortChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun HistoryListItem(record: ClassificationRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = rememberAsyncImagePainter(record.imagePath),
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Species: ${record.label}")
                Text("Confidence: ${(record.confidence * 100).format(1)}%")
                Text("Date: ${Date(record.timestamp).toReadableDate()}")
            }
        }
    }
}

fun Date.toReadableDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(this)
}