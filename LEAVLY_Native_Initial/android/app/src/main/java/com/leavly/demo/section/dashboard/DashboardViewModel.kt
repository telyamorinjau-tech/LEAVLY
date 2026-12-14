package com.leavly.demo.section.dashboard
import com.leavly.demo.core.*
class DashboardViewModel(val exchange:ExchangeViewModel){ val state get()=exchange.state }
