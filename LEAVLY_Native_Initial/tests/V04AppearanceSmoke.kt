import com.leavly.demo.ui.AppearanceMode
fun main(){
 check(AppearanceMode.restore(null,null)==AppearanceMode.SYSTEM)
 check(AppearanceMode.restore(null,true)==AppearanceMode.DARK)
 check(AppearanceMode.restore(null,false)==AppearanceMode.LIGHT)
 check(AppearanceMode.restore("SYSTEM",true)==AppearanceMode.SYSTEM)
 check(AppearanceMode.restore("LIGHT",true)==AppearanceMode.LIGHT)
 check(AppearanceMode.restore("DARK",false)==AppearanceMode.DARK)
 check(AppearanceMode.SYSTEM.isDark(true))
 check(!AppearanceMode.SYSTEM.isDark(false))
 check(AppearanceMode.DARK.isDark(false))
 check(!AppearanceMode.LIGHT.isDark(true))
 println("Appearance: 10 assertions passed")
}
