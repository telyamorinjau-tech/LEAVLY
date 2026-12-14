package com.leavly.demo.section.dashboard
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.leavly.demo.core.*
@Composable fun DashboardView(vm:DashboardViewModel){
    val s=vm.state
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text("Welcome, ${s.me.name}",style=MaterialTheme.typography.headlineMedium)
        ElevatedCard(Modifier.fillMaxWidth()){Column(Modifier.padding(20.dp)){Text("PTO balance");Text("${s.me.hours} hours",Modifier.testTag(DashboardIDs.PTO),style=MaterialTheme.typography.displaySmall);Text("${s.available(s.current)} available to exchange");Text("${s.me.hours-s.available(s.current)} listed")}}
        ElevatedCard(Modifier.fillMaxWidth()){Column(Modifier.padding(20.dp)){Text("Demo wallet");Text(money(s.me.cents),Modifier.testTag(DashboardIDs.WALLET),style=MaterialTheme.typography.headlineMedium)}}
        Text("Experimental demo · no real money")
    }
}
