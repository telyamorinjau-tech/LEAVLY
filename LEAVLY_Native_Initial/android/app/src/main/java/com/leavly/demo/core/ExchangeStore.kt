package com.leavly.demo.core
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
class ExchangeStore(context:Context){
    private val prefs=context.getSharedPreferences("leavly-demo",Context.MODE_PRIVATE)
    fun clear(){prefs.edit().remove("state").commit()}
    fun read():ExchangeState {
        val raw=prefs.getString("state",null)?:return ExchangeRules.initial()
        val o=JSONObject(raw)
        fun <T> items(key:String,f:(JSONObject)->T):List<T>{val a=o.getJSONArray(key);return (0 until a.length()).map{f(a.getJSONObject(it))}}
        return ExchangeState(items("employees"){Employee(it.getString("id"),it.getString("name"),it.getInt("hours"),it.getLong("cents"))},items("listings"){Listing(it.getString("id"),it.getString("owner"),it.getInt("hours"),it.getLong("rate"),it.optBoolean("anonymous"))},items("receipts"){Receipt(it.getString("id"),it.getString("text"))},o.getString("current"))
    }
    fun save(s:ExchangeState){
        val o=JSONObject().put("current",s.current)
        o.put("employees",JSONArray(s.employees.map{JSONObject().put("id",it.id).put("name",it.name).put("hours",it.hours).put("cents",it.cents)}))
        o.put("listings",JSONArray(s.listings.map{JSONObject().put("id",it.id).put("owner",it.owner).put("hours",it.hours).put("rate",it.rate).put("anonymous",it.anonymous)}))
        o.put("receipts",JSONArray(s.receipts.map{JSONObject().put("id",it.id).put("text",it.text)}))
        check(prefs.edit().putString("state",o.toString()).commit()){"Could not save demo data"}
    }
}
