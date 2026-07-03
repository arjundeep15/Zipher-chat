package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.MessageEntity
import com.example.ui.ChatViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val chat by viewModel.chat.collectAsState()
    val messages by viewModel.messages.collectAsState()
    
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showChatSettings by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf("") }
    
    if (chat == null) return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(chat?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Call feature */ }) {
                        Icon(Icons.Default.Call, "Call")
                    }
                    IconButton(onClick = { /* Video Call feature */ }) {
                        Icon(Icons.Default.Videocam, "Video")
                    }
                    IconButton(onClick = { showChatSettings = true }) {
                        Icon(Icons.Default.MoreVert, "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            Column {
                if (showAttachmentSheet) {
                    AttachmentBottomSheet(
                        onSelectType = { type ->
                            viewModel.sendMessage("Shared a $type", type)
                            showAttachmentSheet = false
                        },
                        onDismiss = { showAttachmentSheet = false }
                    )
                }
                if (showChatSettings) {
                    ChatSettingsSheet(
                        onDismiss = { showChatSettings = false },
                        onBlock = { 
                            viewModel.blockUser()
                            showChatSettings = false 
                        },
                        onReport = { 
                            viewModel.reportUser()
                            showChatSettings = false 
                        },
                        onToggleDisappearing = {
                            viewModel.toggleDisappearingMessages()
                            showChatSettings = false
                        }
                    )
                }
                ChatInputBar(
                    text = textInput,
                    onTextChange = { textInput = it },
                    onSend = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendMessage(textInput)
                            textInput = ""
                        }
                    },
                    onAttachClick = { showAttachmentSheet = true }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            reverseLayout = true,
            contentPadding = PaddingValues(16.dp)
        ) {
            items(messages.reversed()) { msg ->
                MessageBubble(msg)
            }
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                    Surface(
                        color = Color(0xFFFEF3C7), // Yellowish warning banner like WhatsApp
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock", tint = Color(0xFF92400E), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Messages and calls are end-to-end encrypted. No one outside of this chat, not even SecureChat, can read or listen to them.",
                                color = Color(0xFF92400E),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.widthIn(max = 250.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onAttachClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                IconButton(onClick = { /* Emoji */ }) {
                    Icon(Icons.Default.EmojiEmotions, "Emoji", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = { Text("Message") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    maxLines = 6
                )
                IconButton(onClick = onAttachClick) {
                    Icon(Icons.Default.AttachFile, "Attach", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (text.isEmpty()) {
                    IconButton(onClick = { /* Camera */ }) {
                        Icon(Icons.Default.CameraAlt, "Camera", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        FloatingActionButton(
            onClick = {
                if (text.isNotBlank()) onSend() else { /* Record Voice Note */ }
            },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                if (text.isNotBlank()) Icons.Default.Send else Icons.Default.Mic,
                contentDescription = "Send",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun MessageBubble(message: MessageEntity) {
    if (message.type == "system") {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val isOut = message.isOutgoing
    val bg = if (isOut) Color(0xFF128C7E) else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isOut) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val alignment = if (isOut) Alignment.CenterEnd else Alignment.CenterStart
    val shape = if (isOut) {
        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    }
    
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))

    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = alignment) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(shape)
                .background(bg)
                .padding(8.dp)
        ) {
            if (message.type != "text") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when(message.type) {
                            "location" -> Icons.Default.LocationOn
                            "document" -> Icons.Default.InsertDriveFile
                            "poll" -> Icons.Default.Poll
                            "image" -> Icons.Default.Image
                            "voice" -> Icons.Default.Mic
                            else -> Icons.Default.Attachment
                        },
                        contentDescription = message.type,
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(message.type.uppercase(), color = textColor, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(message.text, color = textColor, style = MaterialTheme.typography.bodyMedium)
            
            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(time, color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                if (isOut) {
                    Spacer(modifier = Modifier.width(4.dp))
                    val statusIcon = when(message.status) {
                        "sent" -> Icons.Default.Check
                        "delivered", "read" -> Icons.Default.DoneAll
                        else -> Icons.Default.AccessTime
                    }
                    val statusColor = if (message.status == "read") Color(0xFF34B7F1) else textColor.copy(alpha = 0.7f)
                    Icon(statusIcon, contentDescription = "Status", modifier = Modifier.size(12.dp), tint = statusColor)
                }
            }
        }
    }
}

@Composable
fun AttachmentBottomSheet(onSelectType: (String) -> Unit, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        tonalElevation = 8.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                AttachIcon(Icons.Default.InsertDriveFile, "Document", Color(0xFF5157AE)) { onSelectType("document") }
                AttachIcon(Icons.Default.CameraAlt, "Camera", Color(0xFFD3396D)) { onSelectType("image") }
                AttachIcon(Icons.Default.Image, "Gallery", Color(0xFFAC44CF)) { onSelectType("image") }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                AttachIcon(Icons.Default.Headset, "Audio", Color(0xFFF26522)) { onSelectType("voice") }
                AttachIcon(Icons.Default.LocationOn, "Location", Color(0xFF1FA855)) { onSelectType("location") }
                AttachIcon(Icons.Default.Poll, "Poll", Color(0xFF00A5F4)) { onSelectType("poll") }
            }
        }
    }
}

@Composable
fun AttachIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun ChatSettingsSheet(onDismiss: () -> Unit, onBlock: () -> Unit, onReport: () -> Unit, onToggleDisappearing: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        tonalElevation = 8.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Chat Settings", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            ListItem(
                headlineContent = { Text("Disappearing Messages") },
                supportingContent = { Text("Make messages in this chat disappear") },
                leadingContent = { Icon(Icons.Default.Timer, "Timer") },
                modifier = Modifier.clickable { onToggleDisappearing() }
            )
            ListItem(
                headlineContent = { Text("Block Contact", color = MaterialTheme.colorScheme.error) },
                leadingContent = { Icon(Icons.Default.Block, "Block", tint = MaterialTheme.colorScheme.error) },
                modifier = Modifier.clickable { onBlock() }
            )
            ListItem(
                headlineContent = { Text("Report Contact", color = MaterialTheme.colorScheme.error) },
                leadingContent = { Icon(Icons.Default.Report, "Report", tint = MaterialTheme.colorScheme.error) },
                modifier = Modifier.clickable { onReport() }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
