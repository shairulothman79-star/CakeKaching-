---
name: Ringgit Calm Dark
colors:
  surface: '#0b1326'
  surface-dim: '#0b1326'
  surface-bright: '#31394d'
  surface-container-lowest: '#060e20'
  surface-container-low: '#131b2e'
  surface-container: '#171f33'
  surface-container-high: '#222a3d'
  surface-container-highest: '#2d3449'
  on-surface: '#dae2fd'
  on-surface-variant: '#c1c7d3'
  inverse-surface: '#dae2fd'
  inverse-on-surface: '#283044'
  outline: '#8b919d'
  outline-variant: '#414751'
  surface-tint: '#a4c9ff'
  primary: '#a4c9ff'
  on-primary: '#00315d'
  primary-container: '#60a5fa'
  on-primary-container: '#003a6b'
  inverse-primary: '#0060ac'
  secondary: '#45dfa4'
  on-secondary: '#003825'
  secondary-container: '#00bd85'
  on-secondary-container: '#00452e'
  tertiary: '#f9bd22'
  on-tertiary: '#402d00'
  tertiary-container: '#ce9a00'
  on-tertiary-container: '#4a3500'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#d4e3ff'
  primary-fixed-dim: '#a4c9ff'
  on-primary-fixed: '#001c39'
  on-primary-fixed-variant: '#004883'
  secondary-fixed: '#68fcbf'
  secondary-fixed-dim: '#45dfa4'
  on-secondary-fixed: '#002114'
  on-secondary-fixed-variant: '#005137'
  tertiary-fixed: '#ffdf9f'
  tertiary-fixed-dim: '#f9bd22'
  on-tertiary-fixed: '#261a00'
  on-tertiary-fixed-variant: '#5c4300'
  background: '#0b1326'
  on-background: '#dae2fd'
  surface-variant: '#2d3449'
  steel-blue: '#4a6fa5'
  slate-surface: '#1e293b'
  slate-border: '#334155'
  crisp-white: '#f8fafc'
  muted-slate: '#cbd5e1'
typography:
  display-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 40px
    fontWeight: '700'
    lineHeight: 48px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
    letterSpacing: -0.015em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: -0.005em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-sm:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '400'
    lineHeight: 18px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.01em
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 14px
    letterSpacing: 0.02em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  gutter-lg: 1.5rem
  margin: 1rem
  margin-lg: 2rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system is crafted for a personal finance tracker and AI advisor tailored to users in Malaysia. The target audience consists of young professionals, freelancers, and households seeking clarity and calm over their daily spending, savings goals, and Ringgit Malaysia (RM) cash flow—especially during evening reviews or low-light environments—without the visual clutter or anxiety of traditional banking apps.

The emotional response is one of **quiet confidence, focused clarity, and nocturnal calm**. Financial data is presented with generous breathing room, crisp high-contrast typography, and restrained status cues that reduce eye strain while keeping actionable insights front and center.

The visual direction blends **Minimalism** with **Corporate / Modern** precision:
- **Minimalism:** Deep slate-charcoal canvases (`#0f172a` and `#1e293b`), generous whitespace, and disciplined use of color so that numbers, trends, and AI insights remain the focal point.
- **Corporate / Modern:** Structured, predictable layouts, subtle dark borders (`#334155`), and systematic typography with tabular numerals for effortless scanning of RM amounts.

## Colors

The palette is built for **Dark Mode**, pairing deep slate and charcoal backgrounds with crisp light text and calm, high-contrast semantic accents that communicate financial health without glare.

- **Backgrounds & Surfaces:**
  - Canvas / App Background: Deep slate (`#0f172a`)
  - Elevated Cards & Modals: Charcoal slate (`#1e293b`)
  - Hairline Borders & Dividers: Subtle dark slate (`#334155`)
- **Primary Accent (`#60a5fa` — Calm Steel Blue, paired with `#4a6fa5`):** Used for primary interactive highlights, active navigation states, links, and AI advisor accents. `#4a6fa5` serves as the grounded container/button fill, while `#60a5fa` provides crisp contrast for icons, text links, and focus rings.
- **Semantic Status Colors:**
  - **Safe / On-Track:** Emerald sage (`#34d399`) for text, icons, and progress fills, paired with translucent `#064e3b` (at 40% opacity) for subtle badge and banner backgrounds.
  - **Near-Limit Warning:** Warm amber (`#fbbf24`) for text, icons, and progress fills, paired with translucent `#78350f` (at 40% opacity) for subtle warning surfaces.
  - **Over-Budget Alert:** Soft coral red (`#f87171`) for text, icons, and progress fills, paired with translucent `#7f1d1d` (at 40% opacity) for alert surfaces.
- **Text Hierarchy:** Crisp off-white (`#f8fafc`) for primary figures and headings, cool light slate (`#cbd5e1`) for body copy, and muted slate (`#94a3b8`) for metadata, timestamps, and secondary labels.

## Typography

The type system pairs **Plus Jakarta Sans** for headings and hero balances with **Inter** for body copy, transaction lists, and UI labels, ensuring crisp legibility against dark slate surfaces.

- **Tabular Numerals (`font-variant-numeric: tabular-nums`):** Mandatory for all Ringgit Malaysia (`RM`) currency values, percentages, dates, and budget counters. This guarantees vertical alignment in transaction tables, account summaries, and AI comparison cards.
- **Currency Formatting:** Always display `RM` with a space before the amount (e.g., `RM 1,240.50`), using `label-md` or `body-sm` weight in `#cbd5e1` for the `RM` prefix when paired with large `display-lg` balance figures in `#f8fafc`.
- **Responsive Scaling:** `display-lg` (40px) steps down to `display-lg-mobile` (32px) on viewports below `640px` to keep total balance cards comfortable on mobile screens.

## Layout & Spacing

The design system uses a **Fluid Grid** that maximizes readability while preserving generous breathing room around financial data.

- **Desktop (`>= 1024px`):** 12-column fluid grid with `1.5rem` (`24px`) gutters and `2rem` (`32px`) outer margins, paired with a persistent left sidebar navigation. Content is capped at a `1280px` max-width container centered on the `#0f172a` canvas.
- **Tablet (`640px – 1023px`):** 8-column fluid grid with `1rem` (`16px`) gutters and `1.5rem` (`24px`) outer margins. Multi-column dashboard cards reflow into a 2-column layout.
- **Mobile (`< 640px`):** 4-column fluid grid with `1rem` (`16px`) gutters and `1rem` (`16px`) outer margins. All cards stack vertically, and navigation moves to a fixed **bottom navigation bar** with safe-area padding.
- **Rhythm:** Use `space-md` (`16px`) for standard component padding and `space-lg` (`24px`) for card internal padding and section separation.

## Elevation & Depth

Visual hierarchy relies on **tonal surface layering** and **low-contrast outlines**, reinforced by **deep ambient shadows** only for floating elements:

- **Base Layering:** Charcoal slate cards (`#1e293b`) sit directly on the deep slate canvas (`#0f172a`), separated by crisp `1px solid #334155` borders. This tonal step creates clear spatial separation without relying on heavy drop shadows.
- **Floating Elements:** The mobile bottom navigation bar, AI advisor floating prompt, dropdowns, and modal dialogs use a deep ambient shadow (`0 12px 32px rgba(2, 6, 23, 0.6)`) paired with a `1px solid #334155` border to anchor them cleanly above the underlying content.

## Shapes

The shape language is **clean and rounded**, anchored by an `8px` (`0.5rem`) base corner radius that balances modern precision with approachability:

- **Cards, Inputs, Buttons & List Items:** `8px` (`0.5rem`) for dashboard cards, AI advisor insight panels, text fields, primary/secondary buttons, and interactive list rows.
- **Modals & Bottom Sheets:** `16px` (`1rem` / `rounded-lg`) for larger overlays and mobile bottom sheets.
- **Badges, Chips & Progress Bars:** Full pill (`9999px`) for status chips (e.g., "On Track", "Near Limit", "Over Budget") and budget progress tracks.

## Components

- **Buttons:**
  - *Primary:* Solid `#4a6fa5` background, `#f8fafc` text, `8px` radius, `label-lg` typography. Hover brightens to `#60a5fa` with `#0f172a` or `#f8fafc` high-contrast text.
  - *Secondary:* `#1e293b` background, `1px solid #334155` border, `#f8fafc` text, `8px` radius. Hover shifts background to `#334155`.
  - *Ghost / Icon:* Transparent background with `#cbd5e1` text/icon; subtle `#1e293b` fill on hover.
- **Status Chips:** Pill-shaped (`9999px`) with `label-md` text. Use translucent `#064e3b` background + `#34d399` text for *Safe/On-Track*, translucent `#78350f` + `#fbbf24` for *Near Limit*, and translucent `#7f1d1d` + `#f87171` for *Over Budget*.
- **Cards:** `#1e293b` surface, `1px solid #334155` border, `8px` corner radius, `24px` (`space-lg`) internal padding.
- **Lists (Transactions):** Clean rows separated by `1px solid #334155` hairline dividers. Left-aligned category icon and merchant name in `#f8fafc`; right-aligned `RM` amount in `tabular-nums` (`#f8fafc` for expenses, `#34d399` for income).
- **Input Fields:** `#0f172a` background, `1px solid #334155` border, `8px` radius, `44px` minimum height, `#f8fafc` input text, and `#94a3b8` placeholder text. Focus state uses a `2px` `#60a5fa` ring at 25% opacity with a `#60a5fa` border.
- **Checkboxes & Radio Buttons:** `1px solid #334155` border on `#0f172a` background; `#60a5fa` fill when selected, with a crisp `#0f172a` checkmark or inner dot.
- **Budget Progress Bars:** `8px` height, pill-shaped track (`#0f172a` with `1px solid #334155`), filled with `#34d399`, `#fbbf24`, or `#f87171` depending on threshold.
- **AI Advisor Cards:** `#1e293b` card with a subtle `#60a5fa` left accent or sparkle icon, concise bulleted insights in `#cbd5e1`, and quick-reply action chips.
- **Mobile Bottom Navigation Bar:** Fixed bottom bar (`#1e293b` with `1px solid #334155` top border) housing 4–5 core destinations (Overview, Transactions, Budgets, AI Advisor) with `#60a5fa` active icon/label states and `#94a3b8` inactive states.