import Carbon
import Foundation

guard CommandLine.arguments.count == 2 else {
    fputs("Usage: swift scripts/register.swift <input-method.app>\n", stderr)
    exit(2)
}
let path = CommandLine.arguments[1]
let result = TISRegisterInputSource(URL(fileURLWithPath: path) as CFURL)
guard result == noErr else {
    fputs("Input source registration returned OSStatus \(result)\n", stderr)
    exit(1)
}
print("Registration request accepted by macOS. Add the source in System Settings; a logout/login may be needed to refresh the list.")
