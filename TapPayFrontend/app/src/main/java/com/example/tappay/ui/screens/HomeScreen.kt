package com.example.tappay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.components.*
import java.text.NumberFormat
import java.util.*

private fun money(v: java.math.BigDecimal)=NumberFormat.getCurrencyInstance(Locale("en","IN")).format(v)
@Composable fun HomeScreen(vm:AppViewModel,onPay:()->Unit,onHistory:()->Unit,onProfile:()->Unit,onAdmin:()->Unit,onReceive:()->Unit){val s by vm.state.collectAsState(); LaunchedEffect(Unit){vm.refresh()}; Scaffold(bottomBar={NavigationBar{NavigationBarItem(true,{},{Icon(Icons.Default.Home,null);Text("Home")});NavigationBarItem(false,onPay,{Icon(Icons.Default.Send,null);Text("Pay")});NavigationBarItem(false,onHistory,{Icon(Icons.Default.History,null);Text("History")});NavigationBarItem(false,onProfile,{Icon(Icons.Default.Person,null);Text("Profile")})}}){p->LazyColumn(Modifier.fillMaxSize().padding(p).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){item{Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("Good day, ${s.name}",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);Text(if(s.role=="MERCHANT")"Merchant account" else "Customer account")};IconButton(onProfile){Icon(Icons.Default.Settings,null)}}};item{Card(shape=MaterialTheme.shapes.extraLarge){Column(Modifier.padding(24.dp)){Text("Available balance");Text(money(s.balance),style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Bold);Spacer(Modifier.height(18.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("Offline used");Text(money(s.offlineUsed),fontWeight=FontWeight.Bold)};Column{Text("Offline limit");Text(money(s.offlineLimit),fontWeight=FontWeight.Bold)}}}}};item{Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Button(if(s.role=="MERCHANT") onReceive else onPay,Modifier.weight(1f).height(52.dp)){Icon(Icons.Default.Nfc,null);Spacer(Modifier.width(6.dp));Text(if(s.role=="MERCHANT")"Receive" else "Pay")};OutlinedButton(onHistory,Modifier.weight(1f).height(52.dp)){Text("History")}}};item{Text("Recent activity",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)};items(s.transactions.take(5)){tx->Card{ListItem(headlineContent={Text("₹${tx.amount}")},supportingContent={Text("${tx.status} • ${tx.txId.take(8)}")},trailingContent={StatusPill(tx.status)})}};if(s.role=="ADMIN")item{PrimaryButton("Open admin dashboard",onAdmin)}}}}
}
