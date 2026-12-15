package com.leavly.demo.premium
import com.leavly.demo.core.*

data class Notice(val id:String,val employee:String,val category:String,val title:String,val body:String,val destination:Int,val read:Boolean=false)
object PremiumRules {
    fun events(before:ExchangeState,after:ExchangeState):List<Notice>{
        val receipt=after.receipts.lastOrNull()?:return emptyList()
        if(before.receipts.any{it.id==receipt.id})return emptyList()
        val events=mutableListOf<Notice>()
        for(e in after.employees){
            val old=before.employees.firstOrNull{it.id==e.id}?:continue
            val h=e.hours-old.hours;val c=e.cents-old.cents
            val title=when {h>0&&c<0->"PTO purchased";h<0&&c>0->"PTO sold";h>0->"PTO received";h<0->"PTO donated";c>0->"Money received";c<0->"Money sent";else->null}
            if(title!=null)events+=Notice("${receipt.id}-${e.id}",e.id,"Transactions",title,listOfNotNull(if(h!=0)"${if(h>0) "+" else ""}$h h" else null,if(c!=0L)"${if(c>0) "+" else "-"}${money(kotlin.math.abs(c))}" else null).joinToString(" · "),3)
        }
        if(receipt.text.startsWith("Listed "))for(e in after.employees.filter{it.id!=after.current})events+=Notice("${receipt.id}-${e.id}",e.id,"Market","New PTO listing","A coworker listed time for exchange.",1)
        if(events.none{it.employee==after.current})events+=Notice("${receipt.id}-${after.current}",after.current,"Transactions","Exchange updated",receipt.text,3)
        return events
    }
    fun progress(hours:Int,target:Int)=if(target<=0)0f else (hours.toFloat()/target).coerceIn(0f,1f)
    fun recommendations(s:ExchangeState,target:Int):List<Listing>{val remaining=(target-s.me.hours).coerceAtLeast(0);return s.listings.filter{it.owner!=s.current && it.rate*it.hours<=s.me.cents}.sortedWith(compareBy<Listing>{if(remaining>0)kotlin.math.abs(it.hours-remaining) else 0}.thenBy{it.rate}.thenBy{it.id})}
    fun counts(s:ExchangeState):Map<String,Int> = linkedMapOf("Purchases" to s.receipts.count{it.text.startsWith("Purchased")},"Listings" to s.receipts.count{it.text.startsWith("Listed")},"Cancellations" to s.receipts.count{it.text.startsWith("Cancelled")},"Payments" to s.receipts.count{it.text.startsWith("Sent")},"Donations" to s.receipts.count{it.text.startsWith("Donated")})
}

/** Only the signed-in, selected sample employee receives remote demo messages. */
object RemotePushRules {
    fun accept(enabled:Boolean, active:Boolean, current:String, recipient:String?):Boolean =
        enabled && active && recipient in setOf("ava","leo","maya") && current == recipient
    fun category(value:String?):String = value?.takeIf { it in setOf("Transactions","Market","Account") } ?: "Account"
    fun destination(category:String):Int = when(category){"Market"->1;"Transactions"->3;else->4}
}
