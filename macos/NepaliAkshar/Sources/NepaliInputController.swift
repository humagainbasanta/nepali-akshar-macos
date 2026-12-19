import AppKit
import InputMethodKit
import AksharEngine

@objc(NepaliInputController)
final class NepaliInputController: IMKInputController {
    private let engine = MacEngineFacade()
    private var romanized = ""
    private var suggestions: [String] = []
    private var selectedIndex = 0
    private var previousNepaliWord: String?
    private var candidatePanel: IMKCandidates?

    override init!(server: IMKServer!, delegate: Any!, client inputClient: Any!) {
        super.init(server: server, delegate: delegate, client: inputClient)
        candidatePanel = IMKCandidates(server: server, panelType: kIMKSingleColumnScrollingCandidatePanel)
    }

    override func activateServer(_ sender: Any!) {
        super.activateServer(sender)
        clearState()
        previousNepaliWord = nil
    }

    override func deactivateServer(_ sender: Any!) {
        // Never carry a composition across input sessions.
        if !romanized.isEmpty { commitCurrent(to: sender as? IMKTextInput, suffix: "") }
        clearState()
        previousNepaliWord = nil
        super.deactivateServer(sender)
    }

    override func composedString(_ sender: Any!) -> Any! { romanized }
    override func originalString(_ sender: Any!) -> NSAttributedString! { NSAttributedString(string: romanized) }
    override func candidates(_ sender: Any!) -> [Any]! { suggestions }

    override func handle(_ event: NSEvent!, client sender: Any!) -> Bool {
        guard event.type == .keyDown, let client = sender as? IMKTextInput else { return false }
        let flags = event.modifierFlags.intersection(.deviceIndependentFlagsMask)
        if !flags.intersection([.command, .control, .option]).isEmpty {
            if !romanized.isEmpty { commitCurrent(to: client, suffix: "") }
            return false
        }

        switch event.keyCode {
        case 51: // Delete
            guard !romanized.isEmpty else { return false }
            romanized.removeLast()
            refresh(client)
            return true
        case 53: // Escape
            guard !romanized.isEmpty else { return false }
            cancelCurrent(client)
            return true
        case 125, 126: // Down and up
            guard !suggestions.isEmpty else { return false }
            selectedIndex = (selectedIndex + (event.keyCode == 125 ? 1 : suggestions.count - 1)) % suggestions.count
            if let panel = candidatePanel {
                let id = panel.candidateIdentifier(atLineNumber: selectedIndex)
                if id != NSNotFound { _ = panel.selectCandidate(withIdentifier: id) }
            }
            return true
        case 36, 76: // Return
            guard !romanized.isEmpty else { return false }
            commitCurrent(to: client, suffix: "")
            return true
        case 49: // Space
            guard !romanized.isEmpty else { return false }
            commitCurrent(to: client, suffix: " ")
            return true
        default: break
        }

        guard let characters = event.characters, !characters.isEmpty else { return false }
        if characters.unicodeScalars.allSatisfy({ CharacterSet.letters.contains($0) && $0.isASCII }) {
            romanized.append(characters)
            refresh(client)
            return true
        }
        if !romanized.isEmpty { commitCurrent(to: client, suffix: "") }
        return false
    }

    override func commitComposition(_ sender: Any!) {
        guard !romanized.isEmpty else { return }
        commitCurrent(to: sender as? IMKTextInput, suffix: "")
    }

    override func candidateSelected(_ candidateString: NSAttributedString!) {
        guard let client = client(), !romanized.isEmpty else { return }
        let chosen = candidateString.string
        insert(chosen, into: client)
        previousNepaliWord = chosen.unicodeScalars.contains(where: { (0x0900...0x097F).contains(Int($0.value)) }) ? chosen : nil
        clearState()
    }

    override func candidateSelectionChanged(_ candidateString: NSAttributedString!) {
        if let index = suggestions.firstIndex(of: candidateString.string) { selectedIndex = index }
    }

    private func refresh(_ client: IMKTextInput) {
        guard !romanized.isEmpty else {
            client.setMarkedText("", selectionRange: NSRange(location: 0, length: 0), replacementRange: NSRange(location: NSNotFound, length: NSNotFound))
            suggestions = []
            candidatePanel?.hide()
            return
        }
        suggestions = engine.candidates(romanizedWord: romanized, previousNepaliWord: previousNepaliWord, limit: 5)
        selectedIndex = 0
        client.setMarkedText(romanized, selectionRange: NSRange(location: (romanized as NSString).length, length: 0), replacementRange: NSRange(location: NSNotFound, length: NSNotFound))
        candidatePanel?.update()
        candidatePanel?.show(kIMKLocateCandidatesBelowHint)
    }

    private func commitCurrent(to client: IMKTextInput?, suffix: String) {
        guard let client, !romanized.isEmpty else { clearState(); return }
        let word = suggestions.indices.contains(selectedIndex) ? suggestions[selectedIndex] : engine.best(romanizedWord: romanized, previousNepaliWord: previousNepaliWord)
        insert(word + suffix, into: client)
        previousNepaliWord = word.unicodeScalars.contains(where: { (0x0900...0x097F).contains(Int($0.value)) }) ? word : nil
        clearState()
    }

    private func insert(_ text: String, into client: IMKTextInput) {
        client.insertText(text, replacementRange: NSRange(location: NSNotFound, length: NSNotFound))
    }

    private func cancelCurrent(_ client: IMKTextInput) {
        insert(romanized, into: client)
        clearState()
    }

    private func clearState() {
        romanized = ""
        suggestions = []
        selectedIndex = 0
        candidatePanel?.hide()
    }
}
