package com.leavly.demo.core
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.*
class ExchangeViewModel(app:Application):AndroidViewModel(app){
    private val store=ExchangeStore(app)
    var state by mutableStateOf(store.read());private set
    var alert by mutableStateOf("");private set
    fun clear(){alert=""}
    fun change(f:(ExchangeState)->ExchangeState){try{val next=f(state);store.save(next);state=next;alert="Saved"}catch(e:Exception){alert=e.message?:"Action failed"}}
}
