package com.sjc.kaushalyakarnataka.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sjc.kaushalyakarnataka.R
import com.sjc.kaushalyakarnataka.data.model.Review
import com.sjc.kaushalyakarnataka.viewmodel.DetailUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    state: DetailUiState,
    onHire: (String) -> Unit,
    onReview: (String, Int, String) -> Unit,
    onGenerateBio: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onBack: () -> Unit,
    onDismissMessage: () -> Unit
) {
    val worker = state.worker ?: return
    val snackbar = remember { SnackbarHostState() }
    var hireNote by remember { mutableStateOf("") }
    var reviewer by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }
    val context = LocalContext.current

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            onDismissMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(worker.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                    IconButton(onClick = {
                        val shareText = buildString {
                            append("${worker.name} — ${worker.trade.displayName}\n")
                            append("${worker.location} • ${worker.phone}\n")
                            worker.serviceCards.forEach { append("• ${it.title}: ${it.priceLabel}\n") }
                            append("\nShared via Kaushalya-Karnataka")
                        }
                        context.startActivity(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                        )
                        onShare()
                    }) {
                        Icon(Icons.Default.Share, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(worker.trade.icon, style = MaterialTheme.typography.displaySmall)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(worker.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text("${worker.trade.displayName} • ${worker.location}")
                                Text(worker.phone, style = MaterialTheme.typography.bodyMedium)
                                Text(worker.displayRating(), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (worker.bio.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(worker.bio)
                        }
                        if (worker.genAiBio.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(worker.genAiBio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onGenerateBio,
                            enabled = !state.genAiLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (state.genAiLoading) {
                                CircularProgressIndicator(Modifier.padding(end = 8.dp))
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            }
                            Text(stringResource(R.string.generate_ai_bio))
                        }
                    }
                }
            }
            item {
                Text(stringResource(R.string.services), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            items(worker.serviceCards) { card ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(card.title, fontWeight = FontWeight.Medium)
                        Text(card.priceLabel, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (worker.portfolioPhotos.isNotEmpty()) {
                item { Text(stringResource(R.string.portfolio), fontWeight = FontWeight.Bold) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(worker.portfolioPhotos) { uri ->
                            Text("📷", modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
            item {
                Text(stringResource(R.string.hire_me), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = hireNote,
                    onValueChange = { hireNote = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.hire_note_hint)) }
                )
                Button(
                    onClick = { onHire(hireNote) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(stringResource(R.string.hire_me))
                }
            }
            item {
                Text(stringResource(R.string.review_wall), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            items(state.reviews) { review ->
                ReviewCard(review)
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.add_review), fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(reviewer, { reviewer = it }, label = { Text(stringResource(R.string.your_name)) })
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                IconButton(onClick = { rating = star }) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (star <= rating) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                        OutlinedTextField(comment, { comment = it }, label = { Text(stringResource(R.string.review_hint)) })
                        Button(
                            onClick = {
                                onReview(reviewer, rating, comment)
                                comment = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.submit_review))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("${review.customerName} • ${"★".repeat(review.rating)}", fontWeight = FontWeight.SemiBold)
            Text(review.comment)
        }
    }
}
