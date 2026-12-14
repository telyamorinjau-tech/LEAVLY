package com.leavly.demo.section.settings
import com.leavly.demo.core.*
class SettingsViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state
fun switch(id:String)=exchange.change{ExchangeRules.switch(it,id)}
fun reset()=exchange.change{ExchangeRules.initial()} }
