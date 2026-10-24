//
//  SupesTypography.swift
//  iosApp
//
//  Created by shinji on 5/3/26.
//

import SwiftUI

struct SupesTypography {
    
    // ── Display ──────────────────────────────────────────────────────────────
        // Hero banners, splash screens
        var displayLarge: Font  { SupesFont.regular(57) }
        var displayMedium: Font { SupesFont.regular(45) }
        var displaySmall: Font  { SupesFont.regular(36) }

        // ── Headline ─────────────────────────────────────────────────────────────
        // Screen titles, hero name on detail screen
        var headlineLarge: Font  { SupesFont.bold(32) }
        var headlineMedium: Font { SupesFont.bold(28) }
        var headlineSmall: Font  { SupesFont.bold(24) }

        // ── Title ────────────────────────────────────────────────────────────────
        // Toolbar titles, card headers, stat category labels
        var titleLarge: Font  { SupesFont.bold(22) }
        var titleMedium: Font { SupesFont.medium(18) }
        var titleSmall: Font  { SupesFont.medium(14) }

        // ── Body ─────────────────────────────────────────────────────────────────
        // Hero biography, search results, general content
        var bodyLarge: Font  { SupesFont.regular(16) }
        var bodyMedium: Font { SupesFont.regular(14) }
        var bodySmall: Font  { SupesFont.regular(12) }

        // ── Label ────────────────────────────────────────────────────────────────
        // Stat values, badges, chips, buttons, tab labels
        var labelLarge: Font  { SupesFont.medium(14) }
        var labelMedium: Font { SupesFont.medium(12) }
        var labelSmall: Font  { SupesFont.medium(10) }
}
