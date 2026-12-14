package com.leavly.demo.core
import java.util.UUID
import java.text.NumberFormat
import java.util.Locale

data class Employee(val id:String,val name:String,val hours:Int,val cents:Long)
data class Listing(val id:String,val owner:String,val hours:Int,val rate:Long,val anonymous:Boolean=false)
data class Receipt(val id:String,val text:String)
data class ExchangeState(val employees:List<Employee>,val listings:List<Listing>,val receipts:List<Receipt>,val current:String) {
    val me get()=employees.first{it.id==current}
    fun available(id:String)=employees.first{it.id==id}.hours-listings.filter{it.owner==id}.sumOf{it.hours}
}
object ExchangeRules {
    fun initial()=ExchangeState(listOf(Employee("ava","Ava Chen",80,50000),Employee("leo","Leo Patel",48,50000),Employee("maya","Maya Reed",24,50000)),listOf(Listing("seed-1","leo",8,1500)),emptyList(),"ava")
    private fun receipt(s:ExchangeState,text:String)=s.receipts+Receipt(UUID.randomUUID().toString(),text)
    fun switch(s:ExchangeState,id:String):ExchangeState { require(s.employees.any{it.id==id});return s.copy(current=id) }
    fun list(s:ExchangeState,hours:Int,rate:Long,anonymous:Boolean=false):ExchangeState {
        require(hours in 1..s.available(s.current) && rate in 1..100000){"Invalid hours or price"}
        return s.copy(listings=s.listings+Listing(UUID.randomUUID().toString(),s.current,hours,rate,anonymous),receipts=receipt(s,"Listed $hours hours"))
    }
    fun cancel(s:ExchangeState,id:String):ExchangeState {
        val l=s.listings.firstOrNull{it.id==id && it.owner==s.current}?:error("Listing unavailable")
        return s.copy(listings=s.listings.filterNot{it.id==id},receipts=receipt(s,"Cancelled listing of ${l.hours} hours"))
    }
    fun buy(s:ExchangeState,id:String):ExchangeState {
        val l=s.listings.firstOrNull{it.id==id}?:error("Listing no longer available")
        require(l.owner!=s.current){"Cannot buy your own listing"}
        val cost=l.hours*l.rate
        require(s.me.cents>=cost){"Insufficient demo funds"}
        return s.copy(employees=s.employees.map{when(it.id){s.current->it.copy(hours=it.hours+l.hours,cents=it.cents-cost);l.owner->it.copy(hours=it.hours-l.hours,cents=it.cents+cost);else->it}},listings=s.listings.filterNot{it.id==id},receipts=receipt(s,"Purchased ${l.hours} hours for ${money(cost)}"))
    }
    fun transfer(s:ExchangeState,to:String,amount:Long,pto:Boolean):ExchangeState {
        require(to!=s.current && s.employees.any{it.id==to}){"Choose another employee"}
        val limit=if(pto)s.available(s.current).toLong() else s.me.cents
        require(amount in 1..limit){"Insufficient balance or invalid amount"}
        return s.copy(employees=s.employees.map{e->val delta=when(e.id){s.current->-amount;to->amount;else->0L};if(pto)e.copy(hours=e.hours+delta.toInt()) else e.copy(cents=e.cents+delta)},receipts=receipt(s,if(pto)"Donated $amount hours" else "Sent ${money(amount)}"))
    }
}
fun money(cents:Long)=NumberFormat.getCurrencyInstance(Locale.US).format(cents/100.0)

fun parseUsd(input:String):Long? {
 val value=input.trim()
 if(!Regex("[0-9]+(\\.[0-9]{1,2})?").matches(value))return null
 return try{java.math.BigDecimal(value).movePointRight(2).longValueExact()}catch(_:ArithmeticException){null}
}
