package com.leavly.demo.section.marketplace
object MarketplaceIDs {
    const val HOURS="marketplace_create_input_hours"
    const val RATE="marketplace_create_input_rate"
    const val ANON="marketplace_create_toggle_anonymous"
    const val PUBLISH="marketplace_create_btn_submit"
    const val CONFIRM="marketplace_purchase_btn_confirm"
    fun buy(id:String)="marketplace_listing_btn_buy_$id"
    fun cancel(id:String)="marketplace_listing_btn_cancel_$id"
}
