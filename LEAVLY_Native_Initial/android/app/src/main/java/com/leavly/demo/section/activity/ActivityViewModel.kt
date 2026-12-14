package com.leavly.demo.section.activity
import com.leavly.demo.core.*
class ActivityViewModel(val exchange:ExchangeViewModel){val state get()=exchange.state}
