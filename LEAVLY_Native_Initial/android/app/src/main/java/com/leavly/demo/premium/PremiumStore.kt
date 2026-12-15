package com.leavly.demo.premium
import android.content.Context
import androidx.compose.runtime.*
import org.json.JSONArray
import org.json.JSONObject

data class BalanceSample(val hours:Int,val cents:Long,val time:Long)
class PremiumStore(context:Context){
    private val p=context.applicationContext.getSharedPreferences("leavly-premium",Context.MODE_PRIVATE)
    fun goal(id:String)=p.getInt("goal-$id",0)
    fun setGoal(id:String,hours:Int){p.edit().putInt("goal-$id",hours).apply()}
    fun enabled(key:String)=p.getBoolean(key,key.startsWith("notify-"))
    fun toggle(key:String,value:Boolean){p.edit().putBoolean(key,value).apply()}
    fun notices():List<Notice> = synchronized(lock){val a=JSONArray(p.getString("notices","[]"));(0 until a.length()).map{val o=a.getJSONObject(it);Notice(o.getString("id"),o.getString("employee"),o.getString("category"),o.getString("title"),o.getString("body"),o.getInt("destination"),o.optBoolean("read"))}}
    private fun save(n:List<Notice>){p.edit().putString("notices",JSONArray(n.takeLast(200).map{JSONObject().put("id",it.id).put("employee",it.employee).put("category",it.category).put("title",it.title).put("body",it.body).put("destination",it.destination).put("read",it.read)}).toString()).apply()}
    fun add(n:List<Notice>){synchronized(lock){save((notices()+n).distinctBy{it.id})}}
    fun read(employee:String,id:String?=null){synchronized(lock){save(notices().map{if(it.employee==employee&&(id==null||it.id==id))it.copy(read=true) else it})}}
    fun dismiss(employee:String,id:String){synchronized(lock){save(notices().filterNot{it.employee==employee&&it.id==id})}}
    fun history(id:String):List<BalanceSample>{val a=JSONArray(p.getString("history-$id","[]"));return (0 until a.length()).map{val o=a.getJSONObject(it);BalanceSample(o.getInt("hours"),o.getLong("cents"),o.getLong("time"))}}
    fun record(before:com.leavly.demo.core.ExchangeState,after:com.leavly.demo.core.ExchangeState){synchronized(lock){for(e in after.employees){val old=before.employees.firstOrNull{it.id==e.id}?:continue;if(old.hours==e.hours&&old.cents==e.cents)continue;val time=System.currentTimeMillis();val prior=history(e.id).ifEmpty{listOf(BalanceSample(old.hours,old.cents,time-1))};val samples=(prior+BalanceSample(e.hours,e.cents,time)).takeLast(100);p.edit().putString("history-${e.id}",JSONArray(samples.map{JSONObject().put("hours",it.hours).put("cents",it.cents).put("time",it.time)}).toString()).apply()}}}
    fun reset(){synchronized(lock){p.edit().remove("notices").remove("goal-ava").remove("goal-leo").remove("goal-maya").remove("history-ava").remove("history-leo").remove("history-maya").apply()}}
    companion object {private val lock=Any()}
}
