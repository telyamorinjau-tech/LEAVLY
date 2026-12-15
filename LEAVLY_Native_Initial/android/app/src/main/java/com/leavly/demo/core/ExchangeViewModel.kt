package com.leavly.demo.core
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.*
import com.leavly.demo.premium.*
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.auth.FirebaseAuth
class ExchangeViewModel(app:Application):AndroidViewModel(app){
    private val store=ExchangeStore(app)
    private val premium=PremiumStore(app)
    private val context=app.applicationContext
    private var listener:ListenerRegistration?=null
    private var ledger:CloudLedger?=null
    private var uid:String?=null
    private var revision=0L
    var state by mutableStateOf(ExchangeRules.initial());private set
    var ready by mutableStateOf(false);private set
    var busy by mutableStateOf(false);private set
    var connectionError by mutableStateOf("");private set
    var alert by mutableStateOf("");private set
    fun clear(){alert=""}
    fun disconnect(){listener?.remove();listener=null;uid=null;ledger=null;ready=false;busy=false;revision=0;connectionError="";alert="";state=ExchangeRules.initial();store.clear()}
    fun connect(id:String,name:String){
        disconnect();uid=id
        try {
            val service=CloudLedger();ledger=service
            service.join(id,name).addOnSuccessListener {
                if(uid==id)listener=service.listen(id,{data->
                    if(uid==id && data.revision>=revision){
                        val previous=state
                        val hadData=ready
                        revision=data.revision;state=data.state;ready=true;connectionError=""
                        runCatching{store.save(state)}
                        if(hadData)runCatching{
                            premium.record(previous,state)
                            val events=PremiumRules.events(previous,state).filter{it.employee==id}
                            premium.add(events);events.forEach{PlatformServices.notify(context,it)}
                        }
                    }
                },{if(uid==id){connectionError=it;ready=false;store.clear();PlatformServices.publish(context,null)}})
            }.addOnFailureListener{if(uid==id)connectionError=it.localizedMessage?:"Could not initialize account"}
        }catch(e:Exception){connectionError=e.localizedMessage?:"Firebase unavailable"}
    }
    fun change(command:LedgerCommand){
        val id=uid?:return
        if(!ready||busy||FirebaseAuth.getInstance().currentUser?.uid!=id)return
        busy=true
        try{ledger!!.change(id,command).addOnSuccessListener{if(uid==id){busy=false;alert="Saved"}}.addOnFailureListener{if(uid==id){busy=false;alert=it.localizedMessage?:"Action failed"}}}
        catch(e:Exception){busy=false;alert=e.localizedMessage?:"Action failed"}
    }
    override fun onCleared(){listener?.remove();super.onCleared()}
}
