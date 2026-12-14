package com.leavly.demo
import com.leavly.demo.core.*
import org.junit.Assert.*
import org.junit.Test
class ExchangeRulesTest{
 @Test fun buyConservesBalances(){val s=ExchangeRules.initial();val n=ExchangeRules.buy(s,"seed-1");assertEquals(s.employees.sumOf{it.hours},n.employees.sumOf{it.hours});assertEquals(s.employees.sumOf{it.cents},n.employees.sumOf{it.cents});assertEquals(88,n.me.hours);assertTrue(n.listings.isEmpty())}
 @Test(expected=IllegalArgumentException::class) fun rejectsOverselling(){ExchangeRules.list(ExchangeRules.initial(),81,1500)}
 @Test(expected=IllegalArgumentException::class) fun rejectsSelfTransfer(){ExchangeRules.transfer(ExchangeRules.initial(),"ava",1,true)}
 @Test fun reservesListing(){val n=ExchangeRules.list(ExchangeRules.initial(),8,100);assertEquals(72,n.available("ava"))}
}
