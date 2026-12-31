package com.ihad.geminidroid.keyboard

/*
** class DreamKeyBoard provides broken enigma2 Action map ascii input.
*
 */

class DreamKeyBoard(ascii: Int, keymap: String) {
    private val asciiKey = ascii
    private val keyMap = if (keymap == "dream-de.kmap") ASCII_2_INPUT_EVENT_DE else ASCII_2_INPUT_EVENT
    private val metaData = getEvent()

    companion object {
        private const val SHIFT = 1
        private const val ALT = 2
        private const val CTRL = 4
        private const val ALTGR = 8
        private val ASCII_2_INPUT_EVENT_DE = arrayOf(
            intArrayOf(0x09, 0x0F, 0),		/* TAB */
            intArrayOf(0x0D, 0x1C, 0),		/* CR */
            intArrayOf(0x1B, 0x01, 0),		/* Esc */
            intArrayOf(0x20, 0x39, 0),		/* SPACE */
            intArrayOf(0x21, 0x29, 1),		/* ! */
            intArrayOf(0x22, 0x03, 1),		/* " */
            intArrayOf(0x23, 0x2B, 0),		/* # */
            intArrayOf(0x24, 0x05, 0),		/* $ */
            intArrayOf(0x25, 0x06, 1),		/* % */
            intArrayOf(0x26, 0x07, 1),		/* & */
            intArrayOf(0x27, 0x2B, 1),		/* ' */
            intArrayOf(0x28, 0x09, 1),		/* ( */
            intArrayOf(0x29, 0x0A, 1),		/* ) */
            intArrayOf(0x2A, 0x1B, 1),		/* * */
            intArrayOf(0x2B, 0x1B, 0),		/* + */
            intArrayOf(0x2C, 0x33, 0),		/* , */
            intArrayOf(0x2D, 0x35, 0),		/* - */
            intArrayOf(0x2E, 0x34, 0),		/* . */
            intArrayOf(0x2F, 0x08, 1),		/* / */
            intArrayOf(0x30, 0x0B, 0),		/* 0 */
            intArrayOf(0x31, 0x02, 0),		/* 1 */
            intArrayOf(0x32, 0x03, 0),		/* 2 */
            intArrayOf(0x33, 0x04, 0),		/* 3 */
            intArrayOf(0x34, 0x05, 0),		/* 4 */
            intArrayOf(0x35, 0x06, 0),		/* 5 */
            intArrayOf(0x36, 0x07, 0),		/* 6 */
            intArrayOf(0x37, 0x08, 0),		/* 7 */
            intArrayOf(0x38, 0x09, 0),		/* 8 */
            intArrayOf(0x39, 0x0A, 0),		/* 9 */
            intArrayOf(0x3A, 0x34, 1),		/* : */
            intArrayOf(0x3B, 0x33, 0),		/* ; */
            intArrayOf(0x3C, 0x56, 0),		/* < */
            intArrayOf(0x3D, 0x0B, 1),		/* = */
            intArrayOf(0x3E, 0x56, 1),		/* > */
            intArrayOf(0x3F, 0x0C, 1),		/* ? */
            intArrayOf(0x40, 0x10, 8),		/* @ */
            intArrayOf(0x41, 0x1E, 1),		/* A */
            intArrayOf(0x42, 0x30, 1),		/* B */
            intArrayOf(0x43, 0x2E, 1),		/* C */
            intArrayOf(0x44, 0x20, 1),		/* D */
            intArrayOf(0x45, 0x12, 1),		/* E */
            intArrayOf(0x46, 0x21, 1),		/* F */
            intArrayOf(0x47, 0x22, 1),		/* G */
            intArrayOf(0x48, 0x23, 1),		/* H */
            intArrayOf(0x49, 0x17, 1),		/* I */
            intArrayOf(0x4A, 0x24, 1),		/* J */
            intArrayOf(0x4B, 0x25, 1),		/* K */
            intArrayOf(0x4C, 0x26, 1),		/* L */
            intArrayOf(0x4D, 0x32, 1),		/* M */
            intArrayOf(0x4E, 0x31, 1),		/* N */
            intArrayOf(0x4F, 0x18, 1),		/* O */
            intArrayOf(0x50, 0x19, 1),		/* P */
            intArrayOf(0x51, 0x10, 1),		/* Q */
            intArrayOf(0x52, 0x13, 1),		/* R */
            intArrayOf(0x53, 0x1F, 1),		/* S */
            intArrayOf(0x54, 0x14, 1),		/* T */
            intArrayOf(0x55, 0x16, 1),		/* U */
            intArrayOf(0x56, 0x2F, 1),		/* V */
            intArrayOf(0x57, 0x11, 1),		/* W */
            intArrayOf(0x58, 0x2D, 1),		/* X */
            intArrayOf(0x59, 0x2C, 1),		/* Y */
            intArrayOf(0x5A, 0x15, 1),		/* Z */
            intArrayOf(0x5B, 0x09, 8),		/* [ */
            intArrayOf(0x5C, 0x0C, 8),		/* \ */
            intArrayOf(0x5D, 0x0A, 8),		/* ] */
            intArrayOf(0x5E, 0x29, 0),		/* ^ */
            intArrayOf(0x5F, 0x35, 1),		/* _ */
            intArrayOf(0x60, 0x0D, 1),		/* ` */
            intArrayOf(0x61, 0x1E, 0),		/* a */
            intArrayOf(0x62, 0x30, 0),		/* b */
            intArrayOf(0x63, 0x2E, 0),		/* c */
            intArrayOf(0x64, 0x20, 0),		/* d */
            intArrayOf(0x65, 0x12, 0),		/* e */
            intArrayOf(0x66, 0x21, 0),		/* f */
            intArrayOf(0x67, 0x22, 0),		/* g */
            intArrayOf(0x68, 0x23, 0),		/* h */
            intArrayOf(0x69, 0x17, 0),		/* i */
            intArrayOf(0x6A, 0x24, 0),		/* j */
            intArrayOf(0x6B, 0x25, 0),		/* k */
            intArrayOf(0x6C, 0x26, 0),		/* l */
            intArrayOf(0x6D, 0x32, 0),		/* m */
            intArrayOf(0x6E, 0x31, 0),		/* n */
            intArrayOf(0x6F, 0x18, 0),		/* o */
            intArrayOf(0x70, 0x19, 0),		/* p */
            intArrayOf(0x71, 0x10, 0),		/* q */
            intArrayOf(0x72, 0x13, 0),		/* r */
            intArrayOf(0x73, 0x1F, 0),		/* s */
            intArrayOf(0x74, 0x14, 0),		/* t */
            intArrayOf(0x75, 0x16, 0),		/* u */
            intArrayOf(0x76, 0x2F, 0),		/* v */
            intArrayOf(0x77, 0x11, 0),		/* w */
            intArrayOf(0x78, 0x2D, 0),		/* x */
            intArrayOf(0x79, 0x2C, 0),		/* y */
            intArrayOf(0x7A, 0x15, 0),		/* z */
            intArrayOf(0x7B, 0x08, 8),		/* { */
            intArrayOf(0x7C, 0x56, 8),		/* | */
            intArrayOf(0x7D, 0x0B, 8),		/* } */
            intArrayOf(0x7E, 0x1B, 8),		/* ~ */
            intArrayOf(0x7F, 0x0E, 0),		/* DEL */
            intArrayOf(0x80, 0x12, 8),		/* Euro */
            intArrayOf(0x81, 0x29, 0),		/* ^ */
            intArrayOf(0xA7, 0x04, 1),		/* § */
            intArrayOf(0xB0, 0x29, 1),		/* ° */
            intArrayOf(0xB2, 0x03, 8),		/* ² */
            intArrayOf(0xB3, 0x04, 8),		/* ³ */
            intArrayOf(0xB4, 0x0D, 8),		/* ´ */
            intArrayOf(0xB5, 0x32, 0),		/* µ */
            intArrayOf(0xC4, 0x27, 1),		/* Ä */
            intArrayOf(0xD6, 0x27, 1),		/* Ö */
            intArrayOf(0xDC, 0x1A, 1),		/* Ü */
            intArrayOf(0xDF, 0x0C, 0),		/* ß */
            intArrayOf(0xE4, 0x28, 0),		/* ä */
            intArrayOf(0xF6, 0x27, 0),		/* ö */
            intArrayOf(0xFC, 0x1A, 0),		/* ü */
        )
        private val ASCII_2_INPUT_EVENT = arrayOf(
            intArrayOf(0x09, 0x0F, 0),		/* TAB */
            intArrayOf(0x0D, 0x1C, 0),		/* CR */
            intArrayOf(0x1B, 0x01, 0),		/* Esc */
            intArrayOf(0x20, 0x39, 0),		/* SPACE */
            intArrayOf(0x21, 0x02, 1),		/* ! */
            intArrayOf(0x22, 0x28, 1),		/* " */
            intArrayOf(0x23, 0x04, 1),		/* # */
            intArrayOf(0x24, 0x05, 1),		/* $ */
            intArrayOf(0x25, 0x06, 1),		/* % */
            intArrayOf(0x26, 0x08, 0),		/* & */
            intArrayOf(0x27, 0x28, 0),		/* ' */
            intArrayOf(0x28, 0x0A, 1),		/* ( */
            intArrayOf(0x29, 0x0B, 0),		/* ) */
            intArrayOf(0x2A, 0x09, 1),		/* * */
            intArrayOf(0x2B, 0x0D, 1),		/* + */
            intArrayOf(0x2C, 0x33, 0),		/* , */
            intArrayOf(0x2D, 0x0C, 0),		/* - */
            intArrayOf(0x2E, 0x34, 0),		/* . */
            intArrayOf(0x2F, 0x35, 0),		/* / */
            intArrayOf(0x30, 0x0B, 0),		/* 0 */
            intArrayOf(0x31, 0x02, 0),		/* 1 */
            intArrayOf(0x32, 0x03, 0),		/* 2 */
            intArrayOf(0x33, 0x04, 0),		/* 3 */
            intArrayOf(0x34, 0x05, 0),		/* 4 */
            intArrayOf(0x35, 0x06, 0),		/* 5 */
            intArrayOf(0x36, 0x07, 0),		/* 6 */
            intArrayOf(0x37, 0x08, 0),		/* 7 */
            intArrayOf(0x38, 0x09, 0),		/* 8 */
            intArrayOf(0x39, 0x0A, 0),		/* 9 */
            intArrayOf(0x3A, 0x27, 1),		/* : */
            intArrayOf(0x3B, 0x27, 0),		/* ; */
            intArrayOf(0x3C, 0x33, 1),		/* < */
            intArrayOf(0x3D, 0x0D, 0),		/* = */
            intArrayOf(0x3E, 0x34, 1),		/* > */
            intArrayOf(0x3F, 0x35, 1),		/* ? */
            intArrayOf(0x40, 0x03, 1),		/* @ */
            intArrayOf(0x41, 0x1E, 1),		/* A */
            intArrayOf(0x42, 0x30, 1),		/* B */
            intArrayOf(0x43, 0x2E, 1),		/* C */
            intArrayOf(0x44, 0x20, 1),		/* D */
            intArrayOf(0x45, 0x12, 1),		/* E */
            intArrayOf(0x46, 0x21, 1),		/* F */
            intArrayOf(0x47, 0x22, 1),		/* G */
            intArrayOf(0x48, 0x23, 1),		/* H */
            intArrayOf(0x49, 0x17, 1),		/* I */
            intArrayOf(0x4A, 0x24, 1),		/* J */
            intArrayOf(0x4B, 0x25, 1),		/* K */
            intArrayOf(0x4C, 0x26, 1),		/* L */
            intArrayOf(0x4D, 0x32, 1),		/* M */
            intArrayOf(0x4E, 0x31, 1),		/* N */
            intArrayOf(0x4F, 0x18, 1),		/* O */
            intArrayOf(0x50, 0x19, 1),		/* P */
            intArrayOf(0x51, 0x10, 1),		/* Q */
            intArrayOf(0x52, 0x13, 1),		/* R */
            intArrayOf(0x53, 0x1F, 1),		/* S */
            intArrayOf(0x54, 0x14, 1),		/* T */
            intArrayOf(0x55, 0x16, 1),		/* U */
            intArrayOf(0x56, 0x2F, 1),		/* V */
            intArrayOf(0x57, 0x11, 1),		/* W */
            intArrayOf(0x58, 0x2D, 1),		/* X */
            intArrayOf(0x59, 0x15, 1),		/* Y */
            intArrayOf(0x5A, 0x2C, 1),		/* Z */
            intArrayOf(0x5B, 0x1A, 0),		/* [ */
            intArrayOf(0x5C, 0x2B, 0),		/* \ */
            intArrayOf(0x5D, 0x1B, 0),		/* ] */
            intArrayOf(0x5E, 0x07, 1),		/* ^ */
            intArrayOf(0x5F, 0x0C, 1),		/* _ */
            intArrayOf(0x60, 0x29, 0),		/* ` */
            intArrayOf(0x61, 0x1E, 0),		/* a */
            intArrayOf(0x62, 0x30, 0),		/* b */
            intArrayOf(0x63, 0x2E, 0),		/* c */
            intArrayOf(0x64, 0x20, 0),		/* d */
            intArrayOf(0x65, 0x12, 0),		/* e */
            intArrayOf(0x66, 0x21, 0),		/* f */
            intArrayOf(0x67, 0x22, 0),		/* g */
            intArrayOf(0x68, 0x23, 0),		/* h */
            intArrayOf(0x69, 0x17, 0),		/* i */
            intArrayOf(0x6A, 0x24, 0),		/* j */
            intArrayOf(0x6B, 0x25, 0),		/* k */
            intArrayOf(0x6C, 0x26, 0),		/* l */
            intArrayOf(0x6D, 0x32, 0),		/* m */
            intArrayOf(0x6E, 0x31, 0),		/* n */
            intArrayOf(0x6F, 0x18, 0),		/* o */
            intArrayOf(0x70, 0x19, 0),		/* p */
            intArrayOf(0x71, 0x10, 0),		/* q */
            intArrayOf(0x72, 0x13, 0),		/* r */
            intArrayOf(0x73, 0x1F, 0),		/* s */
            intArrayOf(0x74, 0x14, 0),		/* t */
            intArrayOf(0x75, 0x16, 0),		/* u */
            intArrayOf(0x76, 0x2F, 0),		/* v */
            intArrayOf(0x77, 0x11, 0),		/* w */
            intArrayOf(0x78, 0x2D, 0),		/* x */
            intArrayOf(0x79, 0x15, 0),		/* y */
            intArrayOf(0x7A, 0x2C, 0),		/* z */
            intArrayOf(0x7B, 0x1A, 1),		/* { */
            intArrayOf(0x7C, 0x2B, 1),		/* | */
            intArrayOf(0x7D, 0x1B, 1),		/* } */
            intArrayOf(0x7E, 0x29, 1),		/* ~ */
            intArrayOf(0x7F, 0x0E, 0),		/* DEL */
        )
    }

    val hasShift: Boolean
        get() = this.hasShift()
    val hasAlt: Boolean
        get()  = this.hasAlt()
    val hasAltgr: Boolean
        get()  = this.hasAltgr()
    val hasCtrl: Boolean
        get()  = this.hasCtrl()
    val hasKey: Boolean
        get()  = this.hasKey()
    val event: Int
        get()  = this.metaData[1]

    private fun hasKey() : Boolean {
        return (metaData[1] > 0)
    }

    private fun hasShift() : Boolean {
        return ((metaData[2] and SHIFT) > 0)
    }

    private fun hasAlt() : Boolean {
        return ((metaData[2] and ALT) > 0)
    }

    private fun hasAltgr() : Boolean {
        return ((metaData[2] and ALTGR) > 0)
    }

    private fun hasCtrl() : Boolean {
        return ((metaData[2] and CTRL) > 0)
    }

    private fun getEvent(): IntArray {
        for (key in keyMap) {
            if (key[0] == asciiKey) {
                return key
            }
        }
        return intArrayOf(0, 0, 0)
    }
}
