package com.leavly.demo
import com.leavly.demo.core.*
import com.leavly.demo.premium.PremiumRules
import org.junit.Assert.*
import org.junit.Test
class PremiumRulesTest {
 @Test fun purchaseNotifiesBothParties(){val s=ExchangeRules.initial();val b=ExchangeRules.buy(s,"seed-1");val n=PremiumRules.events(s,b);assertEquals(setOf("ava","leo"),n.map{it.employee}.toSet());assertEquals(setOf("PTO purchased","PTO sold"),n.map{it.title}.toSet());assertTrue(PremiumRules.events(b,b).isEmpty())}
 @Test fun transferRoutesCorrectly(){val s=ExchangeRules.initial();val n=PremiumRules.events(s,ExchangeRules.transfer(s,"maya",500,false));assertTrue(n.any{it.employee=="maya"&&it.title=="Money received"});assertFalse(n.any{it.employee=="leo"})}
 @Test fun recommendationsRespectOwnershipAndFunds(){val s=ExchangeRules.initial();assertEquals("seed-1",PremiumRules.recommendations(s,88).first().id);assertTrue(PremiumRules.recommendations(ExchangeRules.switch(s,"leo"),100).isEmpty())}
 @Test fun goalsClampAndCountsReflectLedger(){assertEquals(1f,PremiumRules.progress(80,40),0f);assertEquals(0f,PremiumRules.progress(80,0),0f);assertEquals(1,PremiumRules.counts(ExchangeRules.buy(ExchangeRules.initial(),"seed-1"))["Purchases"])}
}
