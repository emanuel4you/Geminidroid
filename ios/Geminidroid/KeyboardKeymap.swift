import Foundation

struct KeyboardKeyEvent {
    let code: Int
    let shift: Bool
    let altgr: Bool
}

enum KeyboardKeymap {
    static func event(for character: Character, keymap: String) -> KeyboardKeyEvent? {
        if character == "\n" || character == "\r" {
            return KeyboardKeyEvent(code: 28, shift: false, altgr: false)
        }
        guard let scalar = character.unicodeScalars.first, character.unicodeScalars.count == 1 else {
            return nil
        }
        let value = Int(scalar.value)
        let german = keymap == "dream-de.kmap"

        if (0x61...0x7A).contains(value) {
            guard let scalar = UnicodeScalar(value) else { return nil }
            let lower = Character(scalar)
            let codes: [Character: Int] = [
                "a": 30, "b": 48, "c": 46, "d": 32, "e": 18, "f": 33, "g": 34,
                "h": 35, "i": 23, "j": 36, "k": 37, "l": 38, "m": 50, "n": 49,
                "o": 24, "p": 25, "q": 16, "r": 19, "s": 31, "t": 20, "u": 22,
                "v": 47, "w": 17, "x": 45, "y": german ? 44 : 21, "z": german ? 21 : 44
            ]
            return codes[lower].map { KeyboardKeyEvent(code: $0, shift: false, altgr: false) }
        }

        if (0x41...0x5A).contains(value), let lower = UnicodeScalar(value + 32).map(Character.init) {
            guard let event = event(for: lower, keymap: keymap) else { return nil }
            return KeyboardKeyEvent(code: event.code, shift: true, altgr: false)
        }

        let digitCodes = [Character("1"): 2, "2": 3, "3": 4, "4": 5, "5": 6, "6": 7, "7": 8, "8": 9, "9": 10, "0": 11]
        if let code = digitCodes[character] {
            return KeyboardKeyEvent(code: code, shift: false, altgr: false)
        }

        if german {
            let special: [Character: KeyboardKeyEvent] = [
                " ": .init(code: 57, shift: false, altgr: false),
                "!": .init(code: 41, shift: true, altgr: false),
                "\"": .init(code: 3, shift: true, altgr: false),
                "#": .init(code: 43, shift: false, altgr: false),
                "$": .init(code: 5, shift: false, altgr: false),
                "%": .init(code: 6, shift: true, altgr: false),
                "&": .init(code: 7, shift: true, altgr: false),
                "'": .init(code: 43, shift: true, altgr: false),
                "(": .init(code: 9, shift: true, altgr: false),
                ")": .init(code: 10, shift: true, altgr: false),
                "*": .init(code: 27, shift: true, altgr: false),
                "+": .init(code: 27, shift: false, altgr: false),
                ",": .init(code: 51, shift: false, altgr: false),
                "-": .init(code: 53, shift: false, altgr: false),
                ".": .init(code: 52, shift: false, altgr: false),
                "/": .init(code: 8, shift: true, altgr: false),
                ":": .init(code: 52, shift: true, altgr: false),
                ";": .init(code: 51, shift: false, altgr: false),
                "<": .init(code: 86, shift: false, altgr: false),
                "=": .init(code: 11, shift: true, altgr: false),
                ">": .init(code: 86, shift: true, altgr: false),
                "?": .init(code: 12, shift: true, altgr: false),
                "@": .init(code: 16, shift: false, altgr: true),
                "[": .init(code: 9, shift: false, altgr: true),
                "\\": .init(code: 12, shift: false, altgr: true),
                "]": .init(code: 10, shift: false, altgr: true),
                "^": .init(code: 41, shift: false, altgr: false),
                "_": .init(code: 53, shift: true, altgr: false),
                "`": .init(code: 13, shift: true, altgr: false),
                "{": .init(code: 8, shift: false, altgr: true),
                "|": .init(code: 86, shift: false, altgr: true),
                "}": .init(code: 11, shift: false, altgr: true),
                "~": .init(code: 27, shift: false, altgr: true),
                "ä": .init(code: 40, shift: false, altgr: false),
                "ö": .init(code: 39, shift: false, altgr: false),
                "ü": .init(code: 26, shift: false, altgr: false),
                "Ä": .init(code: 40, shift: true, altgr: false),
                "Ö": .init(code: 39, shift: true, altgr: false),
                "Ü": .init(code: 26, shift: true, altgr: false),
                "ß": .init(code: 12, shift: false, altgr: false)
            ]
            return special[character]
        }

        let special: [Character: KeyboardKeyEvent] = [
            " ": .init(code: 57, shift: false, altgr: false),
            "!": .init(code: 2, shift: true, altgr: false),
            "\"": .init(code: 40, shift: true, altgr: false),
            "#": .init(code: 4, shift: true, altgr: false),
            "$": .init(code: 5, shift: true, altgr: false),
            "%": .init(code: 6, shift: true, altgr: false),
            "&": .init(code: 8, shift: false, altgr: false),
            "'": .init(code: 40, shift: false, altgr: false),
            "(": .init(code: 10, shift: true, altgr: false),
            ")": .init(code: 11, shift: false, altgr: false),
            "*": .init(code: 9, shift: true, altgr: false),
            "+": .init(code: 13, shift: true, altgr: false),
            ",": .init(code: 51, shift: false, altgr: false),
            "-": .init(code: 12, shift: false, altgr: false),
            ".": .init(code: 52, shift: false, altgr: false),
            "/": .init(code: 53, shift: false, altgr: false),
            ":": .init(code: 39, shift: true, altgr: false),
            ";": .init(code: 39, shift: false, altgr: false),
            "<": .init(code: 51, shift: true, altgr: false),
            "=": .init(code: 13, shift: false, altgr: false),
            ">": .init(code: 52, shift: true, altgr: false),
            "?": .init(code: 53, shift: true, altgr: false),
            "@": .init(code: 3, shift: true, altgr: false),
            "[": .init(code: 26, shift: false, altgr: false),
            "\\": .init(code: 43, shift: false, altgr: false),
            "]": .init(code: 27, shift: false, altgr: false),
            "^": .init(code: 7, shift: true, altgr: false),
            "_": .init(code: 12, shift: true, altgr: false),
            "`": .init(code: 41, shift: false, altgr: false),
            "{": .init(code: 26, shift: true, altgr: false),
            "|": .init(code: 43, shift: true, altgr: false),
            "}": .init(code: 27, shift: true, altgr: false),
            "~": .init(code: 41, shift: true, altgr: false)
        ]
        return special[character]
    }
}
