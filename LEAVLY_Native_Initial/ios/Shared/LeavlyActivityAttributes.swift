import ActivityKit
import Foundation
struct LeavlyActivityAttributes:ActivityAttributes{
    struct ContentState:Codable,Hashable{var status:String}
    var reference:String
}
