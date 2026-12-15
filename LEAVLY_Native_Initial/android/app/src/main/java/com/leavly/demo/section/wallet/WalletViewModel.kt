package com.leavly.demo.section.wallet
import com.leavly.demo.core.*
class WalletViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state
fun transfer(id:String,amount:String,pto:Boolean)=exchange.change(LedgerCommand(if(pto)"pto" else "money",target=id,amount=(if(pto)amount.toLongOrNull() else parseUsd(amount))?:0)) }
