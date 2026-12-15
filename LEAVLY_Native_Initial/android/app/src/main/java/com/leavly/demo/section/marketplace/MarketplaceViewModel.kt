package com.leavly.demo.section.marketplace
import com.leavly.demo.core.*
class MarketplaceViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state
fun list(hours:String,rate:String,anonymous:Boolean)=exchange.change(LedgerCommand("list",amount=hours.toIntOrNull()?.toLong()?:0,rate=parseUsd(rate)?:0,anonymous=anonymous))
fun buy(id:String)=exchange.change(LedgerCommand("buy",listing=id))
fun cancel(id:String)=exchange.change(LedgerCommand("cancel",listing=id)) }
