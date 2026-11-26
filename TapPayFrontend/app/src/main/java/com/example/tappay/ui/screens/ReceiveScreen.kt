package com.example.tappay.ui.screens
import android.content.*
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tappay.nfc.NfcInbox
import com.example.tappay.ui.components.AppTopBar
import com.example.tappay.ui.components.PrimaryButton
import com.example.tappay.ui.components.StatusPill

@Composable fun ReceiveScreen(onBack:()->Unit){var payload by remember{mutableStateOf("")};val context=androidx.compose.ui.platform.LocalContext.current;DisposableEffect(Unit){val receiver=object:BroadcastReceiver(){override fun onReceive(c:Context?,i:Intent?){payload=i?.getStringExtra(NfcInbox.EXTRA_PAYLOAD).orEmpty()}};if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver,IntentFilter(NfcInbox.ACTION_PAYMENT_RECEIVED),Context.RECEIVER_NOT_EXPORTED) else @Suppress("DEPRECATION") context.registerReceiver(receiver,IntentFilter(NfcInbox.ACTION_PAYMENT_RECEIVED));onDispose{context.unregisterReceiver(receiver)}};Column(Modifier.fillMaxSize()){AppTopBar("Receive payment",onBack);Box(Modifier.fillMaxSize().padding(24.dp),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(18.dp)){Icon(Icons.Default.Nfc,null,Modifier.size(90.dp),tint=MaterialTheme.colorScheme.primary);Text(if(payload.isBlank())"Ready to receive" else "Payment received",style=MaterialTheme.typography.headlineSmall);Text(if(payload.isBlank())"Keep this phone unlocked and bring the payer's phone close." else payload.take(160));if(payload.isNotBlank()){StatusPill("PENDING_SYNC");PrimaryButton("Done") {payload=""}}}}}}
