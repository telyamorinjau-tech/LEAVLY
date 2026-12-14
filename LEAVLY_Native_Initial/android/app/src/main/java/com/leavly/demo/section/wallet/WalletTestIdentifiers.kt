package com.leavly.demo.section.wallet
object WalletIDs {
    const val PTO="wallet_transfer_toggle_pto"
    const val AMOUNT="wallet_transfer_input_amount"
    const val SEND="wallet_transfer_btn_send"
    const val CONFIRM="wallet_transfer_btn_confirm"
    fun recipient(id:String)="wallet_transfer_recipient_$id"
}
