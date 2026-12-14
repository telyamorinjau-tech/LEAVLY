enum SettingsIDs {
    static let RESET="settings_demo_btn_reset"
    static let CONFIRM="settings_reset_btn_confirm"
    static func user(_ id:String)->String{"settings_demo_user_\(id)"}
}
