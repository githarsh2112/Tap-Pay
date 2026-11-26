package com.example.tappay.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.components.StatCard
@Composable fun AdminScreen(vm:AppViewModel,onBack:()->Unit){val s by vm.state.collectAsState();LaunchedEffect(Unit){vm.loadAdmin()};Column(Modifier.fillMaxSize()){com.example.tappay.ui.components.AppTopBar("Admin dashboard",onBack);Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("System overview",style=MaterialTheme.typography.headlineSmall);s.admin?.let{d->StatCard("Users",d.totalUsers.toString()){Icon(Icons.Default.People,null)};StatCard("Devices",d.totalDevices.toString()){Icon(Icons.Default.PhoneAndroid,null)};StatCard("Transactions",d.totalTransactions.toString()){Icon(Icons.Default.ReceiptLong,null)};StatCard("Settled",d.settledTransactions.toString()){Icon(Icons.Default.CheckCircle,null)};StatCard("Rejected",d.rejectedTransactions.toString()){Icon(Icons.Default.Cancel,null)}}}}}
