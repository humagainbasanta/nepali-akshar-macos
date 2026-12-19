import AppKit
import InputMethodKit

private var server: IMKServer?

guard let bundleID = Bundle.main.bundleIdentifier else { fatalError("Missing bundle identifier") }
server = IMKServer(name: "com.basanta.NepaliAkshar_Connection", bundleIdentifier: bundleID)
NSApplication.shared.run()
