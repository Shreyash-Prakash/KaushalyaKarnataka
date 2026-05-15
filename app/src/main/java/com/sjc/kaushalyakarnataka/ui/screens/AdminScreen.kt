package com.sjc.kaushalyakarnataka.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sjc.kaushalyakarnataka.R
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    workers: List<WorkerProfile>,
    onToggleVerified: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            items(workers) { worker ->
                Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    androidx.compose.foundation.layout.Row(
                        Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Text("${worker.name}\n${worker.trade.displayName}")
                        Switch(
                            checked = worker.isVerified,
                            onCheckedChange = { onToggleVerified(worker.id, it) }
                        )
                    }
                }
            }
        }
    }
}
