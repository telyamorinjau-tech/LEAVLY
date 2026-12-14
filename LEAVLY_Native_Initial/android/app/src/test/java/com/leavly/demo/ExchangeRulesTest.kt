package com.leavly.demo
import com.leavly.demo.core.*
import org.junit.Assert.*
import org.junit.Test
class ExchangeRulesTest{
 @Test fun buyConservesBalances(){val s=ExchangeRules.initial();val n=ExchangeRules.buy(s,"seed-1");assertEquals(s.employees.sumOf{it.hours},n.employees.sumOf{it.hours});assertEquals(s.employees.sumOf{it.cents},n.employees.sumOf{it.cents});assertEquals(88,n.me.hours);assertTrue(n.listings.isEmpty())}
 @Test(expected=IllegalArgumentException::class) fun rejectsOverselling(){ExchangeRules.list(ExchangeRules.initial(),81,1500)}
 @Test(expected=IllegalArgumentException::class) fun rejectsSelfTransfer(){ExchangeRules.transfer(ExchangeRules.initial(),"ava",1,true)}
 @Test fun reservesListing(){val n=ExchangeRules.list(ExchangeRules.initial(),8,100);assertEquals(72,n.available("ava"))}
 @Test fun dollarInputIsExact(){assertEquals(1500L,parseUsd("15.00"));assertEquals(2500L,parseUsd("25"));assertEquals(1L,parseUsd("0.01"));assertNull(parseUsd("1.999"));assertNull(parseUsd("-1"));assertNull(parseUsd("abc"));assertNull(parseUsd("99999999999999999999999"))}
}
