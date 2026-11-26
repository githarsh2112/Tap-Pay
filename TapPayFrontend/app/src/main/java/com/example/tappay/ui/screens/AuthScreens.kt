package com.example.tappay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.components.PrimaryButton

@Composable fun AuthScreen(vm: AppViewModel) {
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }; var phone by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment=Alignment.Center) { Column(verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Text("TapPay", style=MaterialTheme.typography.displaySmall, color=MaterialTheme.colorScheme.primary)
        Text(if(register) "Create your wallet" else "Offline payments, reimagined", style=MaterialTheme.typography.headlineSmall)
        if(register) OutlinedTextField(name,{name=it},label={Text("Full name")},modifier=Modifier.fillMaxWidth(),singleLine=true)
        OutlinedTextField(phone,{phone=it},label={Text("Phone number")},modifier=Modifier.fillMaxWidth(),singleLine=true)
        OutlinedTextField(password,{password=it},label={Text("Password")},modifier=Modifier.fillMaxWidth(),singleLine=true,visualTransformation=PasswordVisualTransformation())
        PrimaryButton(if(register) "Create account" else "Sign in", { if(register) vm.register(name,phone,password) else vm.login(phone,password) })
        TextButton({register=!register}) { Text(if(register) "Already have an account? Sign in" else "New to TapPay? Create account") }
    }}
}
