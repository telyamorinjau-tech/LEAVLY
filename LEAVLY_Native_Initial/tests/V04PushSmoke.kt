import com.leavly.demo.premium.RemotePushRules
fun main(){
 check(RemotePushRules.accept(true,true,"ava","ava"))
 check(!RemotePushRules.accept(false,true,"ava","ava"))
 check(!RemotePushRules.accept(true,false,"ava","ava"))
 check(!RemotePushRules.accept(true,true,"ava","leo"))
 check(!RemotePushRules.accept(true,true,"ava",null))
 check(!RemotePushRules.accept(true,true,"invalid","invalid"))
 check(RemotePushRules.category("Market")=="Market")
 check(RemotePushRules.category("bad")=="Account")
 check(RemotePushRules.destination("Market")==1)
 check(RemotePushRules.destination("Transactions")==3)
 check(RemotePushRules.destination("Account")==4)
 println("Push: 11 assertions passed")
}
