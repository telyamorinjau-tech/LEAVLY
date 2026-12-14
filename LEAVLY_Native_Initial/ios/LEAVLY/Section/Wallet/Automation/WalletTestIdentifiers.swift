enum WalletIDs {
    static let PTO="wallet_transfer_toggle_pto"
    static let AMOUNT="wallet_transfer_input_amount"
    static let SEND="wallet_transfer_btn_send"
    static let CONFIRM="wallet_transfer_btn_confirm"
    static func recipient(_ id:String)->String{"wallet_transfer_recipient_\(id)"}
}
