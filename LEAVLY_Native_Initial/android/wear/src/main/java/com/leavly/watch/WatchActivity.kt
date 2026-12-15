package com.leavly.watch
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.*
import com.google.android.gms.wearable.*
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.delay

class WatchActivity:ComponentActivity(),DataClient.OnDataChangedListener {
    private var hours by mutableIntStateOf(0)
    private var cents by mutableLongStateOf(0L)
    private var updated by mutableLongStateOf(0L)
    private var shared by mutableStateOf(false)
    private var connection by mutableStateOf("Connect your phone")
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MaterialTheme{var now by remember{mutableLongStateOf(System.currentTimeMillis())};LaunchedEffect(Unit){while(true){now=System.currentTimeMillis();delay(1000)}};val fresh=shared&&now-updated in 0..600_000;Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=26.dp,vertical=22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)){Text("leavly.",color=Color(0xFF53F4AC),style=MaterialTheme.typography.titleMedium);Text(if(fresh)"$hours h PTO" else "Balances hidden",textAlign=TextAlign.Center,style=MaterialTheme.typography.titleLarge);if(fresh){Text(NumberFormat.getCurrencyInstance(Locale.US).format(cents/100.0));Text("Demo · synced",style=MaterialTheme.typography.labelSmall)}else Text("Enable watch sharing in LEAVLY on your phone.",textAlign=TextAlign.Center,style=MaterialTheme.typography.bodySmall);Button(onClick={request()}){Text("Refresh")};Text(connection,textAlign=TextAlign.Center,style=MaterialTheme.typography.labelSmall)}}}}
    override fun onStart(){super.onStart();Wearable.getDataClient(this).addListener(this);request()}
    override fun onStop(){Wearable.getDataClient(this).removeListener(this);super.onStop()}
    private fun request(){connection="Refreshing…";Wearable.getNodeClient(this).connectedNodes.addOnSuccessListener{nodes->if(nodes.isEmpty()){connection="Phone disconnected";shared=false}else{nodes.forEach{Wearable.getMessageClient(this).sendMessage(it.id,"/leavly/refresh",byteArrayOf())};connection="Connected · requesting balance"}}.addOnFailureListener{connection="Connection unavailable";shared=false};Wearable.getDataClient(this).dataItems.addOnSuccessListener{items->try{for(item in items)if(item.uri.path=="/leavly/balance")consume(item)}finally{items.release()}}}
    private fun consume(item:DataItem){val d=DataMapItem.fromDataItem(item).dataMap;val t=d.getLong("updated");if(t>=updated){updated=t;shared=d.getBoolean("available");hours=d.getInt("hours");cents=d.getLong("cents");connection=if(shared)"Last balance received" else "Sharing disabled"}}
    override fun onDataChanged(events:DataEventBuffer){for(event in events)if(event.dataItem.uri.path=="/leavly/balance"){if(event.type==DataEvent.TYPE_CHANGED)consume(event.dataItem) else shared=false}}
}
