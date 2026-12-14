package com.leavly.demo.section.wallet
import com.leavly.demo.core.*
class WalletViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state
fun transfer(id:String,amount:String,pto:Boolean)=exchange.change{ExchangeRules.transfer(it,id,amount.toLongOrNull()?:0,pto)} }
