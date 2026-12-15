package com.leavly.demo.section.settings
import com.leavly.demo.core.*
class SettingsViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state
fun rename(name:String)=exchange.change(LedgerCommand("rename",name=name))}
