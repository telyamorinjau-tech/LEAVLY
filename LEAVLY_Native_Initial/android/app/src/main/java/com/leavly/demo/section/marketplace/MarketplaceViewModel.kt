package com.leavly.demo.section.marketplace
import com.leavly.demo.core.*
class MarketplaceViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state
fun list(hours:String,rate:String,anonymous:Boolean)=exchange.change{ExchangeRules.list(it,hours.toIntOrNull()?:0,rate.toLongOrNull()?:0,anonymous)}
fun buy(id:String)=exchange.change{ExchangeRules.buy(it,id)}
fun cancel(id:String)=exchange.change{ExchangeRules.cancel(it,id)} }
