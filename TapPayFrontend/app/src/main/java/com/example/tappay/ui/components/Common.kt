package com.example.tappay.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) { Button(onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) { Text(text, fontWeight = FontWeight.SemiBold) } }
@Composable fun AppTopBar(title: String, onBack: (() -> Unit)? = null) { TopAppBar(title = { Text(title, fontWeight = FontWeight.Bold) }, navigationIcon = { if (onBack != null) IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
@Composable fun StatusPill(status: String) { val c = when(status) { "SETTLED" -> Color(0xFF168A55); "REJECTED","EXPIRED" -> Color(0xFFC03D48); else -> Color(0xFFB07800) }; Surface(color = c.copy(alpha=.12f), shape=RoundedCornerShape(50)) { Text(status.replace('_',' '), color=c, modifier=Modifier.padding(horizontal=10.dp, vertical=5.dp), style=MaterialTheme.typography.labelSmall, fontWeight=FontWeight.Bold) } }
@Composable fun StatCard(label: String, value: String, icon: @Composable () -> Unit) { Card(modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(20.dp)) { Row(Modifier.padding(18.dp), verticalAlignment=Alignment.CenterVertically) { Surface(shape=RoundedCornerShape(14.dp), color=MaterialTheme.colorScheme.primary.copy(alpha=.1f)) { Box(Modifier.size(46.dp), contentAlignment=Alignment.Center) { icon() } }; Spacer(Modifier.width(14.dp)); Column { Text(label, style=MaterialTheme.typography.bodyMedium); Text(value, style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold) } } } }
