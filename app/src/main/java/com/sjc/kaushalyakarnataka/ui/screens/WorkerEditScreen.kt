package com.sjc.kaushalyakarnataka.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sjc.kaushalyakarnataka.R
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerEditScreen(
    profile: WorkerProfile,
    saved: Boolean,
    onUpdate: ((WorkerProfile) -> WorkerProfile) -> Unit,
    onAddService: (String, String) -> Unit,
    onRemoveService: (String) -> Unit,
    onAddPhoto: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    var serviceTitle by remember { mutableStateOf("") }
    var servicePrice by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.toString()?.let(onAddPhoto)
    }

    LaunchedEffect(saved) {
        if (saved) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.worker_profile)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = profile.name,
                    onValueChange = { v -> onUpdate { it.copy(name = v) } },
                    label = { Text(stringResource(R.string.name)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.trade.displayName,
                    onValueChange = { v ->
                        onUpdate { it.copy(trade = TradeCategory.fromString(v)) }
                    },
                    label = { Text(stringResource(R.string.trade)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.location,
                    onValueChange = { v -> onUpdate { it.copy(location = v) } },
                    label = { Text(stringResource(R.string.location)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.phone,
                    onValueChange = { v -> onUpdate { it.copy(phone = v) } },
                    label = { Text(stringResource(R.string.phone)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.bio,
                    onValueChange = { v -> onUpdate { it.copy(bio = v) } },
                    label = { Text(stringResource(R.string.bio)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text(stringResource(R.string.service_cards), style = MaterialTheme.typography.titleMedium)
            }
            items(profile.serviceCards) { card ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${card.title}: ${card.priceLabel}")
                    IconButton(onClick = { onRemoveService(card.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
            item {
                OutlinedTextField(serviceTitle, { serviceTitle = it }, label = { Text(stringResource(R.string.service_name)) })
                OutlinedTextField(servicePrice, { servicePrice = it }, label = { Text(stringResource(R.string.price)) })
                Button(
                    onClick = {
                        onAddService(serviceTitle, servicePrice)
                        serviceTitle = ""
                        servicePrice = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.add_service))
                }
            }
            item {
                Button(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.add_portfolio_photo))
                }
                Text(stringResource(R.string.photos_count, profile.portfolioPhotos.size))
            }
            item {
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.save_profile))
                }
            }
        }
    }
}
