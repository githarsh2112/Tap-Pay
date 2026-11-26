package com.example.tappay.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tappay.data.local.TapPayDatabase
import com.example.tappay.nfc.NfcReader
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.components.AppTopBar
import com.example.tappay.ui.components.PrimaryButton
import com.example.tappay.ui.components.StatusPill
import kotlinx.coroutines.launch

@Composable
fun PayScreen(vm: AppViewModel, onBack: () -> Unit) {
    var receiver by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var tapReady by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var tapping by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val state by vm.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        AppTopBar("Pay offline", onBack)
        Column(
            Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Send money without internet", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("The payment is signed on this device and stored locally until sync.")

            OutlinedTextField(amount, { amount = it }, label = { Text("Amount (INR)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(receiver, { receiver = it }, label = { Text("Receiver user ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            if (!tapReady && !done) {
                PrimaryButton("Prepare payment", { vm.makeOfflinePayment(receiver, amount) { ok -> if (ok) tapReady = true } })
            }

            if (tapReady && !done) {
                Card {
                    Column(
                        Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(Icons.Default.Nfc, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Tap the merchant phone", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Keep both phones close until the transfer is acknowledged.")
                        PrimaryButton("${if (tapping) "Waiting…" else "Start NFC tap"}", enabled = !tapping) {
                            tapping = true
                            scope.launch {
                                val tx = TapPayDatabase.get(context).transactionDao().pending().firstOrNull()
                                if (tx != null) {
                                    val payload = """{"txId":"${tx.txId}","senderId":"${tx.senderId}","receiverId":"${tx.receiverId}","amount":${tx.amount},"currency":"${tx.currency}","nonce":"${tx.nonce}","timestamp":${tx.timestamp},"signature":"${tx.signature}"}"""
                                    val ok = NfcReader(context as Activity).tap(payload)
                                    if (ok) done = true
                                }
                                tapping = false
                            }
                        }
                    }
                }
            }

            if (done) {
                StatusPill("PENDING_SYNC")
                Text("Payment received by merchant. It will settle when connectivity returns.")
                PrimaryButton("Sync now", { vm.syncNow() })
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}
