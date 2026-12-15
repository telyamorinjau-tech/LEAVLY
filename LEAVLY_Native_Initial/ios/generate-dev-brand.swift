import Foundation
import CoreGraphics
import ImageIO
import UniformTypeIdentifiers
// Development fallback only: exact paths from Android's leavly_logo.xml.
let root=URL(fileURLWithPath:FileManager.default.currentDirectoryPath).appendingPathComponent("LEAVLY/Assets.xcassets")
let fm=FileManager.default
func json(_ obj:[String:Any],_ path:URL)throws{try JSONSerialization.data(withJSONObject:obj,options:[.prettyPrinted,.sortedKeys]).write(to:path)}
func draw(_ size:Int,_ path:URL)throws{
    let cs=CGColorSpace(name:CGColorSpace.sRGB)!
    let ctx=CGContext(data:nil,width:size,height:size,bitsPerComponent:8,bytesPerRow:size*4,space:cs,bitmapInfo:CGImageAlphaInfo.noneSkipLast.rawValue)!
    ctx.setFillColor(CGColor(red:0.02,green:0.07,blue:0.16,alpha:1));ctx.fill(CGRect(x:0,y:0,width:size,height:size))
    ctx.translateBy(x:0,y:CGFloat(size));ctx.scaleBy(x:CGFloat(size)/108,y:-CGFloat(size)/108)
    func p(_ x:CGFloat,_ y:CGFloat)->CGPoint{CGPoint(x:x,y:y)}
    let mint=CGColor(red:83/255.0,green:244/255.0,blue:172/255.0,alpha:1)
    ctx.setFillColor(mint)
    ctx.beginPath();ctx.move(to:p(54,22));ctx.addCurve(to:p(22,54),control1:p(36.3,22),control2:p(22,36.3));ctx.addCurve(to:p(54,86),control1:p(22,71.7),control2:p(36.3,86));ctx.addCurve(to:p(86,56),control1:p(70.9,86),control2:p(84.8,72.8));ctx.addLine(to:p(77,56));ctx.addCurve(to:p(54,77),control1:p(75.8,68),control2:p(65.9,77));ctx.addCurve(to:p(31,54),control1:p(41.3,77),control2:p(31,66.7));ctx.addCurve(to:p(54,31),control1:p(31,41.3),control2:p(41.3,31));ctx.closePath();ctx.fillPath()
    ctx.beginPath();ctx.move(to:p(47,17));ctx.addLine(to:p(70,27));ctx.addLine(to:p(47,39));ctx.closePath();ctx.fillPath()
    ctx.setFillColor(CGColor(red:182/255.0,green:1,blue:225/255.0,alpha:1))
    ctx.beginPath();ctx.move(to:p(53,68));ctx.addCurve(to:p(82,32),control1:p(53,47),control2:p(62,36));ctx.addCurve(to:p(53,68),control1:p(82,51),control2:p(73,63));ctx.closePath();ctx.fillPath()
    ctx.setFillColor(mint);ctx.beginPath();ctx.move(to:p(48,66));ctx.addCurve(to:p(34,45),control1:p(48,56),control2:p(42,48));ctx.addCurve(to:p(48,66),control1:p(34,58),control2:p(40,65));ctx.closePath();ctx.fillPath()
    let out=CGImageDestinationCreateWithURL(path as CFURL,UTType.png.identifier as CFString,1,nil)!
    CGImageDestinationAddImage(out,ctx.makeImage()!,nil);guard CGImageDestinationFinalize(out) else{fatalError("PNG write failed")}
}
try fm.createDirectory(at:root,withIntermediateDirectories:true)
let info=["author":"xcode","version":1] as [String:Any]
try json(["info":info],root.appendingPathComponent("Contents.json"))
for (folder,file,size) in [("AppIcon.appiconset","AppIcon.png",1024),("LeavlyBrandMark.imageset","BrandMark.png",512),("LeavlyBrandSplash.imageset","Splash.png",1024)]{
    let d=root.appendingPathComponent(folder);try fm.createDirectory(at:d,withIntermediateDirectories:true)
    try draw(size,d.appendingPathComponent(file))
    var item:[String:Any]=["filename":file,"idiom":"universal"]
    if folder.hasSuffix("appiconset"){item["platform"]="ios";item["size"]="1024x1024"}
    try json(["images":[item],"info":info],d.appendingPathComponent("Contents.json"))
}
