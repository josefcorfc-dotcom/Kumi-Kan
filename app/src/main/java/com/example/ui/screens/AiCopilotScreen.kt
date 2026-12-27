package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AiMode
import com.example.ui.theme.AlephSky
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CoGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateOutlineSubtle
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import com.example.viewmodel.AiViewModel
import com.example.viewmodel.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val QUICK_PROMPTS = listOf(
    "Explica por qué m=167 separa H y ε",
    "Resume los riesgos de un piloto sintético",
    "Compara 2ⁿ intervalos de Cantor con hashes",
    "Propón métricas de integridad de mensajes"
)

@Composable
fun AiCopilotScreen(
    viewModel: AiViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var speakingMessageId by remember { mutableStateOf<Long?>(null) }

    // Real on-device Android TextToSpeech (zero permissions required)
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = instance?.setLanguage(Locale.forLanguageTag("es-MX"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    instance?.setLanguage(Locale.getDefault())
                }
            }
        }
        instance
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // Zero-permission Android Photo Picker for multimodal image analysis
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val capturedPrompt = inputText
            inputText = ""
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) { decodeScaledBitmap(context, uri) }
                if (bitmap != null) {
                    viewModel.analyzeSelectedImage(bitmap, capturedPrompt)
                }
            }
        }
    }

    LaunchedEffect(state.messages.size, state.streamingText.length) {
        val total = state.messages.size + if (state.streamingText.isNotEmpty() || state.isLoading) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Header + Mode toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Copiloto Científico IA",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = if (state.fastMode) "Modo Rápido · flash-lite" else "Análisis · gemini-4-hydrogen",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.fastMode) CoGold else AlephSky
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !state.fastMode,
                    onClick = { viewModel.setFastMode(false) },
                    label = { Text(stringResource(R.string.label_deep_mode), style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlephSky.copy(alpha = 0.2f),
                        selectedLabelColor = AlephSky,
                        selectedLeadingIconColor = AlephSky
                    ),
                    modifier = Modifier.testTag("mode_deep_chip")
                )
                FilterChip(
                    selected = state.fastMode,
                    onClick = { viewModel.setFastMode(true) },
                    label = { Text(stringResource(R.string.label_fast_mode), style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoGold.copy(alpha = 0.2f),
                        selectedLabelColor = CoGold,
                        selectedLeadingIconColor = CoGold
                    ),
                    modifier = Modifier.testTag("mode_fast_chip")
                )
            }
        }

        // Quick prompts
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QUICK_PROMPTS) { prompt ->
                Surface(
                    onClick = { viewModel.sendMessage(prompt) },
                    enabled = !state.isLoading,
                    color = SlateCard,
                    border = BorderStroke(1.dp, SlateOutlineSubtle),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Notices
        state.errorMessage?.let { err ->
            Surface(
                color = AlertRose.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AlertRose.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = AlertRose,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        state.savedNotice?.let { notice ->
            Surface(
                color = SuccessEmerald.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = notice,
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessEmerald,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Chat Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                val precedingPrompt = remember(state.messages, msg.id) {
                    val idx = state.messages.indexOfFirst { it.id == msg.id }
                    if (idx > 0) state.messages[idx - 1].text else "Consulta NeuroBIN"
                }
                ChatBubble(
                    message = msg,
                    isSpeaking = speakingMessageId == msg.id,
                    onToggleSpeak = {
                        if (speakingMessageId == msg.id) {
                            tts.stop()
                            speakingMessageId = null
                        } else {
                            tts.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, "kumi_${msg.id}")
                            speakingMessageId = msg.id
                        }
                    },
                    onSaveNote = {
                        viewModel.saveResponseToDossier(
                            prompt = precedingPrompt,
                            response = msg.text,
                            mode = msg.mode
                        )
                    }
                )
            }

            if (state.isLoading || state.streamingText.isNotEmpty()) {
                item(key = "streaming") {
                    Surface(
                        color = SlateCard,
                        border = BorderStroke(1.dp, AlephSky.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.92f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            if (state.streamingText.isEmpty()) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = AlephSky,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Procesando con Gemini…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AlephSky
                                )
                            } else {
                                Text(
                                    text = state.streamingText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Composer Row
        Surface(
            color = SlateCard,
            border = BorderStroke(1.dp, SlateOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.testTag("pick_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ImageSearch,
                        contentDescription = stringResource(R.string.action_pick_image),
                        tint = CoGold
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Consulta técnica o prompt de imagen…", style = MaterialTheme.typography.bodySmall) },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlephSky,
                        unfocusedBorderColor = SlateOutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        val text = inputText
                        inputText = ""
                        viewModel.sendMessage(text)
                    },
                    enabled = !state.isLoading && inputText.isNotBlank(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = AlephSky,
                        contentColor = DeepSlate,
                        disabledContainerColor = SlateElevated,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier.testTag("send_ai_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.action_send_prompt)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onSaveNote: () -> Unit
) {
    val alignment = if (message.fromUser) Alignment.CenterEnd else Alignment.CenterStart
    val containerColor = if (message.fromUser) AlephSky.copy(alpha = 0.16f) else SlateCard
    val borderColor = when {
        message.fromUser -> AlephSky.copy(alpha = 0.45f)
        message.mode == AiMode.VISION -> CoGold.copy(alpha = 0.45f)
        message.mode == AiMode.FAST -> TransfinitePurple.copy(alpha = 0.45f)
        else -> SlateOutline
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Surface(
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 330.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            message.fromUser && message.hasImage -> "TÚ · IMAGEN"
                            message.fromUser -> "OPERADOR"
                            message.mode == AiMode.VISION -> "GEMINI · VISIÓN"
                            message.mode == AiMode.FAST -> "GEMINI · RÁPIDO"
                            else -> "GEMINI · NEUROBIN"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.fromUser) AlephSky else CoGold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )

                if (!message.fromUser && message.id > 1L) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onToggleSpeak) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                contentDescription = stringResource(
                                    if (isSpeaking) R.string.action_stop_speaking else R.string.action_speak_response
                                ),
                                tint = if (isSpeaking) CoGold else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onSaveNote) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = stringResource(R.string.action_save_ai_note),
                                tint = AlephSky,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun decodeScaledBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    return try {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxDim = maxOf(info.size.width, info.size.height)
                if (maxDim > 1280) {
                    val scale = 1280f / maxDim.toFloat()
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        if (raw.config == Bitmap.Config.HARDWARE) {
            raw.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            raw
        }
    } catch (_: Exception) {
        null
    }
}
