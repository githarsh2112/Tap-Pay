package com.example.tappay.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.components.*
@Composable fun ProfileScreen(vm:AppViewModel,onBack:()->Unit){val s by vm.state.collectAsState();Column(Modifier.fillMaxSize()){AppTopBar("Profile & device",onBack);Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Card{ListItem(headlineContent={Text(s.name)},supportingContent={Text("${s.role} • ${s.userId}")})};StatCard("Device status",if(s.deviceId!=null)"Registered" else "Not registered"){Text("NFC")};Text("Device ID",style=MaterialTheme.typography.labelLarge);Text(s.deviceId?:"—",style=MaterialTheme.typography.bodySmall);PrimaryButton("Sync pending payments",{vm.syncNow()});OutlinedButton({vm.logout()},Modifier.fillMaxWidth().height(52.dp)){Text("Sign out")}}}}
