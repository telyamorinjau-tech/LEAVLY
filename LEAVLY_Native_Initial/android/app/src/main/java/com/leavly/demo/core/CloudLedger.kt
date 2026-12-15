package com.leavly.demo.core
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.google.android.gms.tasks.Task
import java.security.SecureRandom

data class LedgerCommand(val type:String,val target:String="",val listing:String="",val amount:Long=0,val rate:Long=0,val anonymous:Boolean=false,val name:String="")
data class LedgerSnapshot(val state:ExchangeState,val revision:Long)

class CloudLedger {
    private val ref=FirebaseFirestore.getInstance().collection("demo").document("ledger-v9")
    @Suppress("UNCHECKED_CAST")
    private fun entries(s:DocumentSnapshot,key:String):Map<String,Map<String,Any>> =
        (s.get(key) as? Map<String,Map<String,Any>>).orEmpty()
    private fun number(m:Map<String,Any>,k:String)=(m[k] as Number).toLong()
    private fun decode(s:DocumentSnapshot,uid:String):LedgerSnapshot {
        val people=entries(s,"employees").map{(id,e)->Employee(id,e.getValue("name") as String,number(e,"hours").toInt(),number(e,"cents"))}
        val listings=entries(s,"listings").map{(id,l)->Listing(id,l.getValue("owner") as String,number(l,"hours").toInt(),number(l,"rate"),l["anonymous"]==true)}
        val receipts=entries(s,"receipts").entries.filter{it.value["actor"]==uid||it.value["target"]==uid}.sortedBy{number(it.value,"seq")}.map{(id,r)->Receipt(id,r.getValue("text") as String)}
        return LedgerSnapshot(ExchangeState(people,listings,receipts,uid),s.getLong("revision")?:0)
    }
    private fun op(type:String,uid:String,target:String="",listing:String="",receipt:String="",amount:Long=0)=mapOf("type" to type,"actor" to uid,"target" to target,"listing" to listing,"receipt" to receipt,"amount" to amount)
    private fun person(name:String,hours:Int,cents:Long,reserved:Int=0)=mapOf("name" to name,"hours" to hours,"cents" to cents,"reserved" to reserved)
    fun join(uid:String,name:String):Task<Unit> {
        require(name.trim().length in 1..60)
        val cents=(10+SecureRandom().nextInt(31))*2500L
        return ref.firestore.runTransaction { tx ->
            val s=tx.get(ref)
            val people=entries(s,"employees").toMutableMap()
            if(!people.containsKey(uid)){
                people[uid]=person(name.trim(),40,cents)
                if(!s.exists())tx.set(ref,mapOf("employees" to people,"listings" to emptyMap<String,Any>(),"receipts" to emptyMap<String,Any>(),"revision" to 1L,"op" to op("join",uid)))
                else tx.update(ref,mapOf("employees" to people,"revision" to ((s.getLong("revision")?:0)+1),"op" to op("join",uid)))
            }
            Unit
        }
    }
    fun listen(uid:String,onData:(LedgerSnapshot)->Unit,onError:(String)->Unit):ListenerRegistration =
        ref.addSnapshotListener { s,e ->
            if(e!=null)onError(e.localizedMessage?:"Unable to load demo ledger")
            else if(s!=null && s.exists() && entries(s,"employees").containsKey(uid))runCatching{decode(s,uid)}.onSuccess(onData).onFailure{onError("Invalid demo ledger")}
        }
    fun change(uid:String,c:LedgerCommand):Task<Unit> = ref.firestore.runTransaction { tx ->
        val s=tx.get(ref)
        val before=decode(s,uid).state
        val next=when(c.type){
            "list"->ExchangeRules.list(before,c.amount.toInt(),c.rate,c.anonymous)
            "cancel"->ExchangeRules.cancel(before,c.listing)
            "buy"->ExchangeRules.buy(before,c.listing)
            "money"->ExchangeRules.transfer(before,c.target,c.amount,false)
            "pto"->ExchangeRules.transfer(before,c.target,c.amount,true)
            "rename"->{require(c.name.trim().length in 1..60);before.copy(employees=before.employees.map{if(it.id==uid)it.copy(name=c.name.trim())else it})}
            else->error("Unsupported operation")
        }
        val revision=(s.getLong("revision")?:0)+1
        val people=next.employees.associate{it.id to person(it.name,it.hours,it.cents,it.hours-next.available(it.id))}
        val listings=next.listings.associate{it.id to mapOf("owner" to it.owner,"hours" to it.hours,"rate" to it.rate,"anonymous" to it.anonymous)}
        val receipts=entries(s,"receipts").toMutableMap()
        val target=if(c.type=="buy")before.listings.first{it.id==c.listing}.owner else c.target
        val listing=if(c.type=="list")next.listings.first{l->before.listings.none{it.id==l.id}}.id else c.listing
        val receipt=if(c.type=="rename")"" else next.receipts.last().id
        if(receipt.isNotEmpty())receipts[receipt]=mapOf("actor" to uid,"target" to target,"text" to next.receipts.last().text,"seq" to revision)
        tx.update(ref,mapOf("employees" to people,"listings" to listings,"receipts" to receipts,"revision" to revision,"op" to op(c.type,uid,target,listing,receipt,c.amount)))
        Unit
    }
}
