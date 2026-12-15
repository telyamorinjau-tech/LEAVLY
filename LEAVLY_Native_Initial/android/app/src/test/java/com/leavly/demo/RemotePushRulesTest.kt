package com.leavly.demo
import com.leavly.demo.premium.RemotePushRules
import org.junit.Assert.*
import org.junit.Test
class RemotePushRulesTest {
 @Test fun acceptsOnlyActiveOptedInRecipient(){
  assertTrue(RemotePushRules.accept(true,true,"ava","ava"))
  assertFalse(RemotePushRules.accept(false,true,"ava","ava"))
  assertFalse(RemotePushRules.accept(true,false,"ava","ava"))
  assertFalse(RemotePushRules.accept(true,true,"ava","leo"))
  assertFalse(RemotePushRules.accept(true,true,"ava",null))
  assertFalse(RemotePushRules.accept(true,true,"invalid","invalid"))
 }
 @Test fun categoryAndNavigation(){
  assertEquals("Market",RemotePushRules.category("Market"))
  assertEquals("Account",RemotePushRules.category("bad"))
  assertEquals(1,RemotePushRules.destination("Market"))
  assertEquals(3,RemotePushRules.destination("Transactions"))
  assertEquals(4,RemotePushRules.destination("Account"))
 }
}
