package com.example.tappay.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.components.*
@Composable fun HistoryScreen(vm:AppViewModel,onBack:()->Unit){val s by vm.state.collectAsState();Column(Modifier.fillMaxSize()){AppTopBar("Transactions",onBack);LazyColumn(Modifier.padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Text("Local queue",style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(vertical=8.dp))};items(s.localTransactions){tx->Card{ListItem(headlineContent={Text("₹${tx.amount}")},supportingContent={Text("${tx.txId.take(12)} • offline")},trailingContent={StatusPill(tx.status)})}};item{Text("Server history",style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=14.dp,bottom=8.dp))};items(s.transactions){tx->Card{ListItem(headlineContent={Text("₹${tx.amount}")},supportingContent={Text("${tx.txId.take(12)}")},trailingContent={StatusPill(tx.status)})}}}}}
