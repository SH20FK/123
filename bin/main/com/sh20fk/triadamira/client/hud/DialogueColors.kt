package com.sh20fk.triadamira.client.hud

object DialogueColors {
    // Panels with red tint
    const val PANEL_BG_NORMAL = 0xBB3A1F2E.toInt()       // Dark red
    const val PANEL_BG_HOVER = 0xEE5A2F3E.toInt()        // Bright red
    const val PANEL_BG_LOCKED = 0x88333333.toInt()       // Gray for locked
    
    // Borders
    const val BORDER_NORMAL = 0xAA8A3D5D.toInt()         // Dim red
    const val BORDER_HOVER = 0xFFFF4D6D.toInt()          // Bright red
    
    // Glow
    const val GLOW_INNER = 0x33FF4D6D.toInt()            // Inner glow

    // Overlay
    const val OVERLAY = 0x66000000                       // Screen darken
    
    // Bottom panel
    const val BOTTOM_PANEL_BG = 0xF02A1F2E.toInt()       // Reddish background
    const val BOTTOM_PANEL_LINE = 0xFFFF4D6D.toInt()     // Red top line
    const val AVATAR_FRAME_BG = 0xAA1A0F1E.toInt()       // Avatar frame background
    
    // Text
    const val TEXT_NORMAL = 0xDDDDDD                     // Normal text
    const val TEXT_HOVER = 0xFFFFFF                      // Highlighted
    const val TEXT_LOCKED = 0x666666                     // Locked
    const val TEXT_PINK = 0xFFFFE5E5.toInt()             // Pinkish
    const val TEXT_ACCENT = 0xFFCC5577.toInt()           // Accent pink
    
    // Icons
    const val ICON_ARROW = 0xFFFF4D6D.toInt()            // Red arrow ▶
    const val ICON_LOCK = 0x888888                       // Gray lock 🔒
}
