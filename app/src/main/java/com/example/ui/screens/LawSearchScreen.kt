package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LawArticle
import com.example.data.model.LegalField
import com.example.ui.components.InstitutionalPhotoBanner
import com.example.ui.components.LexiaCardBorder
import com.example.ui.components.LexiaPhotoSlot
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTextInk
import com.example.ui.theme.LineGoldSoft
import com.example.ui.theme.LineWarm
import com.example.ui.theme.LocalLexiaIsDark

@Composable
fun LawSearchScreen(
    laws: List<LawArticle>,
    searchQuery: String,
    selectedField: LegalField?,
    selectedArticle: LawArticle?,
    onSearchQueryChanged: (String) -> Unit,
    onFieldSelected: (LegalField?) -> Unit,
    onSelectArticle: (LawArticle?) -> Unit,
    onAskAiAboutArticle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val isDark = LocalLexiaIsDark.current
    val borderColor = if (isDark) LineGoldSoft else LineWarm
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search header
        Surface(
            tonalElevation = 0.dp,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = { Text("Buscar artículo, ley, código o palabra clave...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = goldAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = borderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("law_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Field filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedField == null,
                        onClick = { onFieldSelected(null) },
                        label = { Text("Todos", fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = GoldTextInk
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedField == null,
                            borderColor = borderColor,
                            selectedBorderColor = GoldPrimary
                        )
                    )
                    LegalField.values().forEach { field ->
                        FilterChip(
                            selected = selectedField == field,
                            onClick = { onFieldSelected(if (selectedField == field) null else field) },
                            label = { Text(field.displayName, fontWeight = FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = GoldTextInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedField == field,
                                borderColor = borderColor,
                                selectedBorderColor = GoldPrimary
                            )
                        )
                    }
                }
            }
        }

        // Results count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${laws.size} normas encontradas",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Legislación Vigente Paraguay",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = goldAccent
            )
        }

        // Laws list
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "laws_library_banner") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InstitutionalPhotoBanner(
                        slot = LexiaPhotoSlot.LAWS_LIBRARY,
                        eyebrow = "Catálogo normativo",
                        title = "Leyes & Jurisprudencia del Paraguay",
                        subtitle = "Constitución Nacional, Códigos vigentes y fallos CSJ",
                        minHeight = 104.dp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val officialSources = listOf(
                            "BACN Leyes" to "https://www.bacn.gov.py/leyes-paraguayas",
                            "Poder Judicial" to "https://www.pj.gov.py/",
                            "Jurisprudencia CSJ" to "https://www.csj.gov.py/jurisprudencia/",
                            "Legislación CSJ" to "https://www.csj.gov.py/legislacion/"
                        )
                        officialSources.forEach { (label, url) ->
                            OutlinedButton(
                                onClick = { openOfficialLegalPortal(context, url) },
                                border = BorderStroke(1.dp, borderColor),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = goldAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(label, fontSize = 11.sp, color = goldAccent)
                            }
                        }
                    }
                }
            }
            items(laws, key = { it.id }) { law ->
                LawArticleCard(
                    law = law,
                    onClick = { onSelectArticle(law) },
                    onAskAi = {
                        onAskAiAboutArticle("¿Cómo se aplica e interpreta el ${law.articleNumber} de la ${law.codeName} ('${law.title}')?")
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    // Article detail dialog
    if (selectedArticle != null) {
        LawArticleDetailDialog(
            article = selectedArticle,
            onDismiss = { onSelectArticle(null) },
            onCopy = {
                val fullText = "${selectedArticle.codeName} - ${selectedArticle.articleNumber}\n" +
                        "${selectedArticle.title}\n\n${selectedArticle.content}\n\n" +
                        (selectedArticle.jurisprudenceQuote ?: "")
                clipboardManager.setText(AnnotatedString(fullText))
                Toast.makeText(context, "Artículo copiado", Toast.LENGTH_SHORT).show()
            },
            onAskAi = {
                onSelectArticle(null)
                onAskAiAboutArticle("Explícame detalladamente con jurisprudencia cómo opera el ${selectedArticle.articleNumber} de la ${selectedArticle.codeName}.")
            }
        )
    }
}

@Composable
fun LawArticleCard(
    law: LawArticle,
    onClick: () -> Unit,
    onAskAi: () -> Unit
) {
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = LexiaCardBorder(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.32f))
                ) {
                    Text(
                        text = law.articleNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = goldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = law.field.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = law.title,
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = law.codeName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = goldAccent,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = law.content,
                fontSize = 13.sp,
                maxLines = 3,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )

            if (!law.jurisprudenceQuote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(GoldPrimary)
                    )
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = goldAccent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = law.jurisprudenceQuote,
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            maxLines = 2,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onAskAi,
                    colors = ButtonDefaults.textButtonColors(contentColor = goldAccent)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Consultar con IA", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun LawArticleDetailDialog(
    article: LawArticle,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onAskAi: () -> Unit
) {
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = article.articleNumber,
                        fontWeight = FontWeight.Bold,
                        color = goldAccent,
                        fontSize = 15.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                Text(
                    text = article.title,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                )
                Text(
                    text = article.codeName,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Texto Legal:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = goldAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.content,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!article.jurisprudenceQuote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Jurisprudencia de la Corte Suprema de Justicia:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = goldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = article.jurisprudenceQuote,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val detailContext = LocalContext.current
                val sourceUrl = remember(article.id, article.source) {
                    val trimmed = article.source.trim()
                    when {
                        trimmed.startsWith("http", ignoreCase = true) -> trimmed
                        trimmed.contains("CSJ", ignoreCase = true) -> "https://www.csj.gov.py/legislacion/"
                        else -> "https://www.bacn.gov.py/leyes-paraguayas"
                    }
                }
                TextButton(
                    onClick = { openOfficialLegalPortal(detailContext, sourceUrl) },
                    colors = ButtonDefaults.textButtonColors(contentColor = goldAccent)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Abrir fuente oficial (${article.source})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAskAi,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = GoldTextInk
                )
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preguntar a IA")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onCopy) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copiar")
            }
        }
    )
}

private fun openOfficialLegalPortal(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
        .onFailure {
            Toast.makeText(context, "Enlace oficial: $url", Toast.LENGTH_LONG).show()
        }
}
