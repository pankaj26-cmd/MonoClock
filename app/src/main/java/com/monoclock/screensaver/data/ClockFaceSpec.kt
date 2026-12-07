package com.monoclock.screensaver.data

import android.graphics.Color

enum class ClockCategory(val label: String) {
    ALL("All"),
    COSMIC("Cosmos & Space"),
    DOT_MATRIX("Dot Matrix"),
    DIGITAL("Digital"),
    ANALOG("Analog"),
    TYPOGRAPHY("Typography")
}

data class ClockFaceSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: ClockCategory,
    val defaultAccent: Int,
    val supportsSeconds: Boolean = true
)

object ClockCatalog {
    val accentPalette = listOf(
        AccentOption("Default", 0), // Uses each face's native signature color
        AccentOption("Pure White", Color.WHITE),
        AccentOption("Nothing Red", Color.parseColor("#FF3B30")),
        AccentOption("Acid Lime", Color.parseColor("#D8FF3E")),
        AccentOption("Lavender", Color.parseColor("#B8A4FF")),
        AccentOption("Warm Coral", Color.parseColor("#FF9E7D")),
        AccentOption("Solar Gold", Color.parseColor("#FFD166")),
        AccentOption("Cyan Mist", Color.parseColor("#7FE5FF"))
    )

    data class AccentOption(val label: String, val color: Int)

    val faces: List<ClockFaceSpec> = listOf(
        // --- COSMOS & PLANETARY (FEATURED ANIMATED FACES) ---
        ClockFaceSpec(
            id = "bal_hanuman_sun",
            name = "Bal Hanuman",
            subtitle = "Playful Bal Hanuman leaping to eat the glowing Sun",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FFB347")
        ),
        ClockFaceSpec(
            id = "solar_horizon_weather",
            name = "Solar Horizon",
            subtitle = "Live sunrise/sunset arc & weather temperature pill",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FFD166")
        ),
        ClockFaceSpec(
            id = "warp_charge_gauge",
            name = "Warp Charge",
            subtitle = "Nothing-style 36-segment battery & power gauge",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#6EE7B7")
        ),
        ClockFaceSpec(
            id = "heliocentric_spiral_sun",
            name = "Solar Spiral",
            subtitle = "All 8 planets rotating spirally around the Sun",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FFD166")
        ),
        ClockFaceSpec(
            id = "earth_moon_tides",
            name = "Earth & Moon",
            subtitle = "Blue marble Earth orbited by glowing lunar satellite",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#4FA3FF")
        ),
        ClockFaceSpec(
            id = "mars_phobos_deimos",
            name = "Red Planet",
            subtitle = "Mars globe with crossing Phobos & Deimos orbits",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FF6B4A")
        ),
        ClockFaceSpec(
            id = "uranus_vertical_ring",
            name = "Ice Giant",
            subtitle = "Tilted vertical ice rings & orbiting moon around Uranus",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#7FE5FF")
        ),
        ClockFaceSpec(
            id = "neptune_trident_orbit",
            name = "Neptune Deep",
            subtitle = "Deep sapphire planet with retrograde Triton orbit",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#5B7BFF")
        ),
        ClockFaceSpec(
            id = "pluto_charon_dance",
            name = "Pluto & Charon",
            subtitle = "Tidal-locked binary dwarf planets orbiting barycenter",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#E3C2A3")
        ),
        ClockFaceSpec(
            id = "solar_flare_corona",
            name = "Solar Corona",
            subtitle = "Rotating solar flare rays & radiant plasma core",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FFB347")
        ),
        ClockFaceSpec(
            id = "meteor_shower_radiant",
            name = "Perseid Shower",
            subtitle = "Shooting-star meteor streaks across deep starfield",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#7FE5FF")
        ),
        ClockFaceSpec(
            id = "nebula_supernova_ring",
            name = "Supernova Ring",
            subtitle = "Pulsing cyan-violet shockwave rings & ejecta dots",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FF7A9E")
        ),
        ClockFaceSpec(
            id = "kepler_elliptical_orbits",
            name = "Kepler Orbits",
            subtitle = "Intersecting tilted elliptical planetary paths",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FF6B6B")
        ),
        ClockFaceSpec(
            id = "space_station_radar",
            name = "Orbital Telemetry",
            subtitle = "Earth horizon glow with sweeping orbital beacon",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#4FA3FF")
        ),
        ClockFaceSpec(
            id = "saturn_ring_chronos",
            name = "Saturn Chronos",
            subtitle = "Tilted planetary rings & orbiting moons around Saturn",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#F5C878")
        ),
        ClockFaceSpec(
            id = "solar_system_orbit",
            name = "Planetary Orbit",
            subtitle = "Concentric planet orbits tracking hours, min & sec",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FF6B6B")
        ),
        ClockFaceSpec(
            id = "black_hole_horizon",
            name = "Event Horizon",
            subtitle = "Relativistic photon ring & glowing accretion arc",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FF9456")
        ),
        ClockFaceSpec(
            id = "binary_star_pulsar",
            name = "Binary Pulsar",
            subtitle = "Twin stars orbiting a common barycenter with pulse waves",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#7FE5FF")
        ),
        ClockFaceSpec(
            id = "comet_tail_orbit",
            name = "Comet Sweep",
            subtitle = "Luminous comet with gradient tail sweeping polar orbit",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#7FE5FF")
        ),
        ClockFaceSpec(
            id = "galaxy_spiral_nebula",
            name = "Spiral Galaxy",
            subtitle = "Rotating twin starlight spiral arms & glowing core",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#C5B4FF")
        ),
        ClockFaceSpec(
            id = "jupiter_moons_orrery",
            name = "Galilean Moons",
            subtitle = "Banded gas giant with 4 live Galilean moon orbits",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#FF8A65")
        ),
        ClockFaceSpec(
            id = "lunar_phase_dial",
            name = "Lunar Phase",
            subtitle = "Astronomical moon phase sphere & radial probe orbit",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#DCE7FF")
        ),
        ClockFaceSpec(
            id = "zodiac_astrolabe",
            name = "Astrolabe Dial",
            subtitle = "Celestial ecliptic astrolabe with sun & moon nodes",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#E8C06E")
        ),
        ClockFaceSpec(
            id = "solar_eclipse_corona",
            name = "Solar Eclipse",
            subtitle = "Violet-lit eclipse ring with spaced digits",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#C5B4FF")
        ),
        ClockFaceSpec(
            id = "moon_starfield",
            name = "Moon & Stars",
            subtitle = "Luminous moon over starfield & amber time",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#F2D091")
        ),
        ClockFaceSpec(
            id = "halo_radial_pulse",
            name = "Halo Tick Ring",
            subtitle = "Fine radial tick halo with seconds capsule",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.parseColor("#B8A4FF")
        ),
        ClockFaceSpec(
            id = "minimal_twin_eyes",
            name = "Twin Minimal",
            subtitle = "Expressive two geometric blocks & quiet time",
            category = ClockCategory.COSMIC,
            defaultAccent = Color.WHITE
        ),

        // --- DOT MATRIX & RETRO ---
        ClockFaceSpec(
            id = "nothing_dot_stacked",
            name = "Nothing Dot Stack",
            subtitle = "Iconic 5x7 dot-matrix stacked digits",
            category = ClockCategory.DOT_MATRIX,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "nothing_dot_horizontal",
            name = "Nothing Dot Line",
            subtitle = "Left-aligned dot-matrix with crisp date",
            category = ClockCategory.DOT_MATRIX,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "pixel_retro_horizontal",
            name = "Retro LED Pixel",
            subtitle = "Wide blocky retro matrix digital clock",
            category = ClockCategory.DOT_MATRIX,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "neon_wireframe_flip",
            name = "Wireframe Flip",
            subtitle = "Multi-line neon outline split-flap cards",
            category = ClockCategory.DOT_MATRIX,
            defaultAccent = Color.WHITE
        ),

        // --- ANALOG ---
        ClockFaceSpec(
            id = "horizon_split_analog",
            name = "Horizon Split",
            subtitle = "Diagonal slate horizon with crisp analog hands",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.parseColor("#FF3B30")
        ),
        ClockFaceSpec(
            id = "scalloped_analog",
            name = "Scallop Dial",
            subtitle = "Organic wavy bezel with minimal tick hands",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "tubular_outline_hands",
            name = "Hollow Hands",
            subtitle = "Pure black void with double-line tubular hands",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "concentric_orbit_dial",
            name = "Concentric Dial",
            subtitle = "Tick rings with digital hour & sliding minute pill",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "spiral_concentric_numbers",
            name = "Spiral Numbers",
            subtitle = "Rotating radial hour & minute number rings",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "eclipse_crescent_ring",
            name = "Crescent Ring",
            subtitle = "Sleek bezel with warm crescent highlight",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.parseColor("#E8BA73")
        ),
        ClockFaceSpec(
            id = "half_dial_minute_arc",
            name = "Half-Dial Arc",
            subtitle = "Hemisphere minute wheel with pill indicator",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "dual_analog_widgets",
            name = "Dual Time Cards",
            subtitle = "Local analog + UTC analog side-by-side cards",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "chunky_quad_analog",
            name = "Quad Cluster",
            subtitle = "Oversized 12-3-6-9 surrounding short hands",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "full_geometric_analog",
            name = "Perimeter Analog",
            subtitle = "Edge-to-edge radial ticks with accent markers",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.parseColor("#E6FF4F")
        ),
        ClockFaceSpec(
            id = "wide_oval_dial",
            name = "Elliptical Dial",
            subtitle = "Wide oval radial dial with red second needle",
            category = ClockCategory.ANALOG,
            defaultAccent = Color.parseColor("#FF3B30")
        ),

        // --- DIGITAL ---
        ClockFaceSpec(
            id = "heart_inline_digital",
            name = "Heart Beat",
            subtitle = "Clean horizontal time linked by warm heart",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.parseColor("#FFB347")
        ),
        ClockFaceSpec(
            id = "vertical_edge_clock",
            name = "Side Edge Vertical",
            subtitle = "Rotated vertical digital strip on left edge",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "bold_stacked_minimal",
            name = "Bold Stack",
            subtitle = "Clean geometric stacked hours and minutes",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "boxed_minimal_digital",
            name = "Framed Ratio",
            subtitle = "Crisp rectangular border framing stacked digits",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "ultra_thin_stacked",
            name = "Hairline Stack",
            subtitle = "Ultra-light minimalist stacked numerals",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "bold_horizontal_left",
            name = "Left Telemetry",
            subtitle = "Top-left bold digital clock & uppercase date",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "vertical_gradient_line",
            name = "Gradient Beam",
            subtitle = "Vertical split glow beam framing centered time",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.parseColor("#8FA8FF")
        ),
        ClockFaceSpec(
            id = "coral_white_stacked",
            name = "Coral Duo",
            subtitle = "Soft coral hour over crisp pure-white minutes",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.parseColor("#FF9E7D")
        ),
        ClockFaceSpec(
            id = "neon_pill_digital",
            name = "Lime Pill",
            subtitle = "Glowing capsule border around bold digits",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.parseColor("#D8FF3E")
        ),
        ClockFaceSpec(
            id = "pill_status_stack",
            name = "Status Pill",
            subtitle = "Solid pill clock with bullet telemetry list",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "squircle_scallop_tiles",
            name = "Squircle & Scallop",
            subtitle = "Pastel rounded tile paired with scalloped tile",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.parseColor("#B8A4FF")
        ),
        ClockFaceSpec(
            id = "rounded_card_pm",
            name = "Compact Card PM",
            subtitle = "Dark card with tall hour, stacked minutes & badge",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "hairline_rounded_thin",
            name = "Sage Hairline",
            subtitle = "Wide ultra-thin geometric numerals in soft sage",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.parseColor("#C7D8B6")
        ),
        ClockFaceSpec(
            id = "clean_rounded_stack",
            name = "Pure Rounded",
            subtitle = "Balanced soft-rounded stacked digits",
            category = ClockCategory.DIGITAL,
            defaultAccent = Color.WHITE
        ),

        // --- TYPOGRAPHY ---
        ClockFaceSpec(
            id = "quote_minimal_clock",
            name = "Editorial Quote",
            subtitle = "Minimalist thought quote with subtle bottom time",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.parseColor("#FF9E7D")
        ),
        ClockFaceSpec(
            id = "vertical_word_stack",
            name = "Vertical Mantra",
            subtitle = "Vertical typographic letters with compact clock",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.parseColor("#FF9E7D")
        ),
        ClockFaceSpec(
            id = "time_in_words",
            name = "Time in Words",
            subtitle = "Human-readable literary time display",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "editorial_serif_clock",
            name = "Classic Serif",
            subtitle = "High-contrast magazine serif numerals & date",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "tall_condensed_outline",
            name = "Tall Outline",
            subtitle = "Monumental condensed outlined digits + date pill",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "dynamic_pop_collage",
            name = "Pop Collage",
            subtitle = "Playful tilted lime numerals with date badges",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.parseColor("#D8FF3E")
        ),
        ClockFaceSpec(
            id = "stencil_serif_stacked",
            name = "Stencil Serif",
            subtitle = "Sculpted high-contrast serif stacked numerals",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.parseColor("#EAE3DA")
        ),
        ClockFaceSpec(
            id = "bubble_interlocking",
            name = "Bubble Stack",
            subtitle = "Chunky rounded interlocking pastel numerals",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.parseColor("#F4DED2")
        ),
        ClockFaceSpec(
            id = "condensed_brutalist_stack",
            name = "Brutalist Stack",
            subtitle = "Heavy condensed time, weekday & date block",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.WHITE
        ),
        ClockFaceSpec(
            id = "tall_fade_condensed",
            name = "Fade Skyline",
            subtitle = "Tall outlined numerals fading into pure black",
            category = ClockCategory.TYPOGRAPHY,
            defaultAccent = Color.WHITE
        )
    )

    fun findById(id: String): ClockFaceSpec =
        faces.firstOrNull { it.id == id } ?: faces.first()
}
