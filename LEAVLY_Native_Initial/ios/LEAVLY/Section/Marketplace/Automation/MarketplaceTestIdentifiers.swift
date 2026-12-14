enum MarketplaceIDs {
    static let HOURS="marketplace_create_input_hours"
    static let RATE="marketplace_create_input_rate"
    static let ANON="marketplace_create_toggle_anonymous"
    static let PUBLISH="marketplace_create_btn_submit"
    static let CONFIRM="marketplace_purchase_btn_confirm"
    static func buy(_ id:String)->String{"marketplace_listing_btn_buy_\(id)"}
    static func cancel(_ id:String)->String{"marketplace_listing_btn_cancel_\(id)"}
}
