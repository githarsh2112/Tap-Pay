package com.example.tappay.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tappay.data.local.LocalTransaction
import com.example.tappay.data.local.TapPayDatabase
import com.example.tappay.data.network.ApiClient
import com.example.tappay.data.network.TransactionResponse
import com.example.tappay.data.repository.TapPayRepository
import com.example.tappay.security.CryptoManager
import com.example.tappay.security.DeviceIdentity
import com.example.tappay.security.SessionStore
import com.example.tappay.sync.SyncScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class AppState(val loading:Boolean=false,val error:String?=null,val loggedIn:Boolean=false,val userId:String?=null,val name:String="",val role:String="CUSTOMER",val balance:BigDecimal=BigDecimal.ZERO,val offlineLimit:BigDecimal=BigDecimal.ZERO,val offlineUsed:BigDecimal=BigDecimal.ZERO,val deviceId:String?=null,val transactions:List<TransactionResponse> = emptyList(),val localTransactions:List<LocalTransaction> = emptyList(),val admin: com.example.tappay.data.network.AdminDashboardResponse?=null,val message:String?=null)

class AppViewModel(app: Application): AndroidViewModel(app) {
    private val session=SessionStore(app); private val identity=DeviceIdentity(app); private val repo=TapPayRepository(ApiClient.api, TapPayDatabase.get(app).transactionDao(), CryptoManager()); private val _state=MutableStateFlow(AppState(loggedIn=session.loggedIn,userId=session.userId,name=session.name?:(""),role=session.role?:"CUSTOMER",deviceId=identity.deviceId)); val state:StateFlow<AppState> = _state.asStateFlow()
    init { ApiClient.token=session.token; viewModelScope.launch { repo.observeLocal().collect { _state.update { s -> s.copy(localTransactions=it) } } }; if(session.loggedIn) viewModelScope.launch { ensureWallet(session.userId!!); refresh() } }
    fun login(phone:String,password:String)=viewModelScope.launch { call { val r=repo.login(phone,password); session.save(r.userId,r.name,r.phoneNumber,r.role,r.token); ApiClient.token=r.token; _state.update { it.copy(loggedIn=true,userId=r.userId,name=r.name,role=r.role,error=null,message=r.message) }; ensureDevice(r.userId); ensureWallet(r.userId); refresh(); SyncScheduler.schedule(getApplication()) } }
    fun register(name:String,phone:String,password:String)=viewModelScope.launch { call { val r=repo.register(name,phone,password); session.save(r.userId,r.name,r.phoneNumber,r.role,r.token); ApiClient.token=r.token; _state.update { it.copy(loggedIn=true,userId=r.userId,name=r.name,role=r.role) }; ensureDevice(r.userId); ensureWallet(r.userId); refresh(); SyncScheduler.schedule(getApplication()) } }
    private suspend fun ensureDevice(userId:String) { if(identity.deviceId!=null) return; val d=repo.registerDevice(userId,identity.identifier); identity.deviceId=d.deviceId; _state.update { it.copy(deviceId=d.deviceId) } }
    private suspend fun ensureWallet(userId:String) { try { repo.wallet(userId) } catch (_: Exception) { runCatching { com.example.tappay.data.network.ApiClient.api.createWallet(userId) } } }
    fun refresh()=viewModelScope.launch { if(!session.loggedIn) return@launch; call { val id=session.userId!!; val w=repo.wallet(id); val tx=(repo.senderTransactions(id)+repo.receiverTransactions(id)).distinctBy { it.txId }.sortedByDescending { it.receivedAt ?: "" }; _state.update { it.copy(balance=w.availableBalance,offlineLimit=w.offlineLimit,offlineUsed=w.offlineUsed,transactions=tx,error=null) }; identity.deviceId?.let { _state.update { s->s.copy(deviceId=it) } } } }
    fun makeOfflinePayment(receiver:String,amount:String,onDone:(Boolean)->Unit)=viewModelScope.launch { val s=_state.value; val a=amount.toBigDecimalOrNull(); if(a==null||a<=BigDecimal.ZERO){_state.update{it.copy(error="Enter a valid amount")};onDone(false);return@launch}; if(s.deviceId==null){_state.update{it.copy(error="This device is not registered")};onDone(false);return@launch}; if(a > s.offlineLimit.subtract(s.offlineUsed)){_state.update{it.copy(error="Offline limit exceeded")};onDone(false);return@launch}; try { repo.createOfflinePayment(s.userId!!,receiver,s.deviceId!!,a); _state.update{it.copy(message="Payment stored offline. Tap the merchant phone.",error=null)}; onDone(true) } catch(e:Exception){_state.update{it.copy(error=e.message ?: "Payment failed")};onDone(false)} }
    fun syncNow()=viewModelScope.launch { call { val d=identity.deviceId ?: return@call; repo.syncPending(d); refresh(); _state.update{it.copy(message="Sync completed")}; SyncScheduler.now(getApplication()) } }
    fun loadAdmin()=viewModelScope.launch { call { _state.update{it.copy(admin=repo.adminDashboard())} } }
    fun logout(){session.clear();ApiClient.token=null;_state.value=AppState(loggedIn=false)}
    fun clearMessage()= _state.update { it.copy(message=null,error=null) }
    private suspend fun call(block:suspend()->Unit){_state.update{it.copy(loading=true,error=null)};try{block()}catch(e:Exception){_state.update{it.copy(error=e.message ?: "Something went wrong")}}finally{_state.update{it.copy(loading=false)}}}
}
