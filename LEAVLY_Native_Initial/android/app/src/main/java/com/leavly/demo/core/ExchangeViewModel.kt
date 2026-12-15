package com.leavly.demo.core
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.*
import com.leavly.demo.premium.*
class ExchangeViewModel(app:Application):AndroidViewModel(app){
    private val store=ExchangeStore(app)
    private val premium=PremiumStore(app)
    private val context=app.applicationContext
    var state by mutableStateOf(store.read());private set
    var alert by mutableStateOf("");private set
    fun clear(){alert=""}
    fun reset(){change{ExchangeRules.initial()};if(alert=="Saved")premium.reset()}
    fun change(f:(ExchangeState)->ExchangeState){try{val before=state;val next=f(before);store.save(next);state=next;alert="Saved";runCatching{val events=PremiumRules.events(before,next);premium.add(events);premium.record(before,next);events.filter{it.employee==next.current}.forEach{PlatformServices.notify(context,it)}}}catch(e:Exception){alert=e.message?:"Action failed"}}
}
