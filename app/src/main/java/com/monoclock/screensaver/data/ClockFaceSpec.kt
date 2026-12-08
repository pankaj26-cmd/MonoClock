package com.monoclock.screensaver.data

import android.graphics.Color

enum class ClockCategory(val label: String) {
    ALL("All"),
    NOTHING_UI("Nothing UI"),
    BLACK_HOLES("Black Holes"),
    ROCKET_ESCAPE("Rocket Escape"),
    COSMIC("Cosmos & Space"),
    CLOUDS("Clouds"),
    WATER("Water Flow"),
    WILD_ANIMALS("Wild Animals"),
    DOT_ANIMALS("Dot Animals"),
    DRAGON("Dragon"),
    GODZILLA("Godzilla"),
    BIRDS("Birds"),
    ELEPHANTS("Elephants"),
    GIRL_DANCING("Girl Dancing"),
    SPORTS("Sports"),
    RUNNING("Running"),
    WALKING("Walking"),
    DOT_MATRIX("Dot Matrix"),
    DIGITAL("Digital"),
    ANALOG("Analog"),
    TYPOGRAPHY("Typography")
}

data class FaceVariantConfig(
    val themeId: String,
    val variantIndex: Int,
    val layoutStyle: Int
)

data class ClockFaceSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: ClockCategory,
    val defaultAccent: Int,
    val supportsSeconds: Boolean = true,
    val variant: FaceVariantConfig? = null
)

object ClockCatalog {
    val accentPalette = listOf(
        AccentOption("Default", 0),
        AccentOption("Pure White", Color.WHITE),
        AccentOption("Nothing Red", Color.parseColor("#FF3B30")),
        AccentOption("Acid Lime", Color.parseColor("#D8FF3E")),
        AccentOption("Lavender", Color.parseColor("#B8A4FF")),
        AccentOption("Warm Coral", Color.parseColor("#FF9E7D")),
        AccentOption("Solar Gold", Color.parseColor("#FFD166")),
        AccentOption("Cyan Mist", Color.parseColor("#7FE5FF"))
    )

    data class AccentOption(val label: String, val color: Int)

    private fun buildPack(
        themeId: String,
        category: ClockCategory,
        names: List<String>,
        subtitles: List<String>,
        accents: List<Int>
    ): List<ClockFaceSpec> {
        return names.mapIndexed { idx, title ->
            ClockFaceSpec(
                id = "${themeId}_$idx",
                name = title,
                subtitle = subtitles[idx % subtitles.size],
                category = category,
                defaultAccent = accents[idx % accents.size],
                supportsSeconds = true,
                variant = FaceVariantConfig(
                    themeId = themeId,
                    variantIndex = idx,
                    layoutStyle = idx % 5
                )
            )
        }
    }

    private val nothingUiPack = buildPack(
        themeId = "nothing_ui",
        category = ClockCategory.NOTHING_UI,
        names = listOf(
            "Glyph Bar", "Phone (3) Matrix", "Essential Circle", "Red Dot Counter",
            "Dot Grid Horizon", "Nothing Audio Dial", "Glyph Arc", "Dot Flip Card",
            "Matrix Binary", "Nothing Corner", "Dot Radar Sweep", "Glyph Twin Bars",
            "Matrix Capsule", "Nothing Brutal", "Dot Ring Pulse", "Glyph Diagonal",
            "Matrix Telemetry", "Dot Pendulum", "Nothing Studio", "Dot Waveform"
        ),
        subtitles = listOf(
            "Nothing OS glyph bar & 5x7 dot typography",
            "Pure AMOLED dot-matrix bezel with red signature accent",
            "Minimalist industrial telemetry with live dot sweep",
            "Hardware glyph geometry inspired by Nothing UI"
        ),
        accents = listOf(
            Color.parseColor("#FF3B30"), Color.WHITE, Color.parseColor("#FF3B30"),
            Color.parseColor("#E5E7EB"), Color.parseColor("#FF3B30")
        )
    )

    private val blackHolePack = buildPack(
        themeId = "black_hole",
        category = ClockCategory.BLACK_HOLES,
        names = listOf(
            "Gargantua Disk", "Kerr Singularity", "Hawking Halo", "Quasar Twin Jets",
            "Photon Ring", "Wormhole Throat", "Tidal Disruption", "Void Horizon",
            "Einstein Lens", "Singularity Core", "Schwarzschild Grid", "Event Ripple",
            "Magnetar Vortex", "Accretion Spiral", "Doppler Flare", "Abyssal Shadow",
            "Pulsar Eclipse", "Antimatter Ring", "Dark Matter Web", "Infinity Void"
        ),
        subtitles = listOf(
            "Relativistic accretion disk around pure #000000 singularity",
            "Warped spacetime photon ring & glowing gravitational flare",
            "Spinning Kerr black hole with high-energy polar jets",
            "Deep cosmic void bending starlight around the clock"
        ),
        accents = listOf(
            Color.parseColor("#FF9456"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#B8A4FF"), Color.parseColor("#FFD166"),
            Color.parseColor("#FF5C8D")
        )
    )

    private val rocketEscapePack = buildPack(
        themeId = "rocket_escape",
        category = ClockCategory.ROCKET_ESCAPE,
        names = listOf(
            "Gravity Escape", "Launchpad Pull", "Slingshot Burn", "Heavy Overdrive",
            "Max Afterburner", "Singularity Fight", "Gantry Liftoff", "Mach Diamonds",
            "Event Horizon", "Photon Dodge", "Warp Thrust", "Tidal Struggle",
            "Titan Ignition", "Void Breakaway", "Stage Two Push", "Full Throttle",
            "Crimson Pull", "Orbit Slingshot", "Nova Escape", "Final Thrust"
        ),
        subtitles = listOf(
            "Rocket fighting black hole gravitational pull with full afterburners",
            "Liftoff & orbital slingshot escape against supermassive singularity",
            "Mach diamond plasma thrust pushing hard away from event horizon"
        ),
        accents = listOf(
            Color.parseColor("#FF6B35"), Color.parseColor("#38BDF8"),
            Color.parseColor("#FFD166"), Color.parseColor("#FF3B30"),
            Color.parseColor("#B8A4FF")
        )
    )

    private val cloudPack = buildPack(
        themeId = "clouds",
        category = ClockCategory.CLOUDS,
        names = listOf(
            "Cumulus Drift", "Nimbus Storm", "Sunset Cirrus", "Moonlit Stratus",
            "Aurora Cloud", "Lightning Rift", "Pastel Cloudscape", "Mist Horizon",
            "Cloud Nine", "Golden Nimbus", "Raindrop Veils", "Twilight Puff",
            "Starry Cloudbed", "Monolith Cloud", "Silver Lining", "Stratosphere",
            "Cotton Sky", "Thunderhead", "Dawn Mist", "Floating Isles"
        ),
        subtitles = listOf(
            "Layered drifting clouds gliding softly over pure AMOLED night",
            "Animated sky puffs with subtle lightning or moonlight glow",
            "Minimalist atmospheric cloud layers framing live time"
        ),
        accents = listOf(
            Color.parseColor("#DCE7FF"), Color.parseColor("#B8A4FF"),
            Color.parseColor("#FF9E7D"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#FFD166")
        )
    )

    private val waterPack = buildPack(
        themeId = "water",
        category = ClockCategory.WATER,
        names = listOf(
            "Ocean Tide", "River Cascade", "Ripple Pond", "Rainy Ripples",
            "Waterfall Mist", "Abyssal Current", "Tidal Wave", "Crystal Stream",
            "Koi Ripples", "Bioluminescent Surf", "Tsunami Arc", "Raindrop Rings",
            "Lagoon Flow", "Glacier Melt", "Whirlpool Vortex", "Seafoam Crest",
            "Deep Trench", "Monsoon Surge", "Brook Pebble", "Liquid Mercury"
        ),
        subtitles = listOf(
            "Flowing sinusoidal ocean waves & glistening droplets",
            "Expanding concentric water ripples on pure black pond",
            "Fluid stream currents with bioluminescent highlights"
        ),
        accents = listOf(
            Color.parseColor("#4FA3FF"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#6EE7B7"), Color.parseColor("#93C5FD"),
            Color.parseColor("#38BDF8")
        )
    )

    private val dotAnimalsPack = buildPack(
        themeId = "dot_animal",
        category = ClockCategory.DOT_ANIMALS,
        names = listOf(
            "Dot Cat", "Dot Fox", "Dot Wolf", "Dot Owl",
            "Dot Deer", "Dot Rabbit", "Dot Panda", "Dot Lion",
            "Dot Bear", "Dot Penguin", "Dot Dolphin", "Dot Turtle",
            "Dot Butterfly", "Dot Koala", "Dot Tiger", "Dot Hedgehog",
            "Dot Frog", "Dot Whale", "Dot Squirrel", "Dot Horse",
            "Dot Peacock", "Dot Shark", "Dot Cobra", "Dot Flamingo"
        ),
        subtitles = listOf(
            "Nothing-style animated dot-matrix creature companion",
            "Pure AMOLED dot-grid animal sprite with live motion",
            "Playful dot-matrix wildlife paired with crisp digital clock"
        ),
        accents = listOf(
            Color.WHITE, Color.parseColor("#FF3B30"),
            Color.parseColor("#FFD166"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#FF9E7D")
        )
    )

    private val wildAnimalsPack = buildPack(
        themeId = "wild_animal",
        category = ClockCategory.WILD_ANIMALS,
        names = listOf(
            "Howling Wolf", "Roaring Lion", "Bengal Tiger", "Royal Stag",
            "Sprinting Cheetah", "Great White Shark", "Breaching Orca", "King Cobra",
            "Galloping Mustang", "Royal Peacock", "Moonlit Wolf", "Savanna Lion",
            "Night Tiger", "Alpine Stag", "Swift Cheetah", "Abyssal Shark",
            "Ocean Orca", "Imperial Cobra", "Wild Stallion", "Emerald Peacock"
        ),
        subtitles = listOf(
            "Realistic sculpted wildlife silhouette paired with live time",
            "Anatomical predator & nature art on pure #000000 AMOLED",
            "Dynamic wild animal pose with ambient twilight glow"
        ),
        accents = listOf(
            Color.parseColor("#FFD166"), Color.parseColor("#FF5733"),
            Color.parseColor("#7FE5FF"), Color.parseColor("#6EE7B7"),
            Color.WHITE
        )
    )

    private val dragonPack = buildPack(
        themeId = "dragon",
        category = ClockCategory.DRAGON,
        names = listOf(
            "Celestial Wyrm", "Fire Drake", "Dot Dragon", "Shadow Wyvern",
            "Golden Shenlong", "Ice Dragon", "Storm Leviathan", "Twin Dragons",
            "Crimson Scale", "Smoke Serpent", "Eclipse Dragon", "Emerald Wyrm",
            "Void Dragon", "Jade Guardian", "Ember Breath", "Frost Wing",
            "Obsidian Dragon", "Sky Serpent", "Imperial Coil", "Flame Ring"
        ),
        subtitles = listOf(
            "Undulating mythic dragon with glowing ember particles",
            "Animated winged wyrm framing pure AMOLED time",
            "Coiled celestial dragon gliding across starry void"
        ),
        accents = listOf(
            Color.parseColor("#FF5733"), Color.parseColor("#FFD166"),
            Color.parseColor("#7FE5FF"), Color.parseColor("#6EE7B7"),
            Color.parseColor("#B8A4FF")
        )
    )

    private val godzillaPack = buildPack(
        themeId = "godzilla",
        category = ClockCategory.GODZILLA,
        names = listOf(
            "Atomic Breath", "Tokyo Night", "Neon Dorsal Fins", "Kaiju Roar",
            "Titan Shadow", "Reactor Core", "Pacific Horizon", "Plasma Spine",
            "Mecha Grid", "Midnight Kaiju", "Meltdown Ember", "Storm Titan",
            "Orbital Kaiju", "Skyline Monster", "Dot Kaiju", "Crimson Charge",
            "Deep Trench", "Shockwave Roar", "Cyber Dorsal", "King of Monsters"
        ),
        subtitles = listOf(
            "Towering Godzilla silhouette with glowing atomic dorsal fins",
            "Kaiju heat-beam blast & glowing cyan/amber reactor spine",
            "King of the Monsters overlooking pure AMOLED city horizon"
        ),
        accents = listOf(
            Color.parseColor("#38BDF8"), Color.parseColor("#6EE7B7"),
            Color.parseColor("#FF5733"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#FFD166")
        )
    )

    private val birdsPack = buildPack(
        themeId = "birds",
        category = ClockCategory.BIRDS,
        names = listOf(
            "Flock at Dawn", "Soaring Eagle", "Dot Owl Flight", "Hummingbird Hover",
            "Phoenix Rising", "Crane Flight", "Swallow Swoop", "Flamingo Dusk",
            "Crow Silhouette", "Seagull Tide", "Peacock Plume", "Kingfisher Dive",
            "Sparrow Hop", "Falcon Stoop", "Swan Lake", "Albatross Glide",
            "Parrot Crest", "Pelican Wing", "Starling Swirl", "Peace Dove"
        ),
        subtitles = listOf(
            "Graceful flapping birds gliding across minimalist sky",
            "Animated avian silhouettes & feather trails on OLED black",
            "Soaring flock tracking real-time motion"
        ),
        accents = listOf(
            Color.WHITE, Color.parseColor("#FFD166"),
            Color.parseColor("#FF9E7D"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#6EE7B7")
        )
    )

    private val elephantsPack = buildPack(
        themeId = "elephant",
        category = ClockCategory.ELEPHANTS,
        names = listOf(
            "Savanna Herd", "Baby Elephant", "Dot Jumbo", "Royal Tusker",
            "Moonlit Trunk", "Waterhole Splash", "Sunset March", "Lotus Elephant",
            "Origami Jumbo", "Sacred Tusker", "Misty Forest", "Golden Calf",
            "Starlight Herd", "Tribal Giant", "Trunk Spray", "Oasis Walk",
            "Monsoon Jumbo", "Ivory Crest", "Jungle Giant", "Temple Tusker"
        ),
        subtitles = listOf(
            "Animated elephant silhouette with swinging trunk & stride",
            "Gentle giant marching under starlight & moon phases",
            "Playful elephant calf with water-spray particles"
        ),
        accents = listOf(
            Color.parseColor("#E8C589"), Color.WHITE,
            Color.parseColor("#7FE5FF"), Color.parseColor("#FF9E7D"),
            Color.parseColor("#B8A4FF")
        )
    )

    private val girlDancingPack = buildPack(
        themeId = "girl_dancing",
        category = ClockCategory.GIRL_DANCING,
        names = listOf(
            "Ballet Pointe", "Classical Kathak", "Moonlight Waltz", "Hip-Hop Groove",
            "Salsa Spin", "Contemporary Flow", "Disco Neon", "Ribbon Dance",
            "Flamenco Arc", "Mudra Grace", "Rain Dance", "Firefly Twirl",
            "Sufi Whirl", "Tap Rhythm", "Stage Spotlight", "Dot Dancer",
            "Aerial Silk", "Sunset Pirouette", "Starlight Sway", "Jazz Leap"
        ),
        subtitles = listOf(
            "Graceful animated dancing silhouette under soft spotlight",
            "Flowing ribbon & rhythmic dance motion on AMOLED black",
            "Expressive choreography synced to live time"
        ),
        accents = listOf(
            Color.parseColor("#FF9E7D"), Color.parseColor("#B8A4FF"),
            Color.parseColor("#FFD166"), Color.parseColor("#7FE5FF"),
            Color.parseColor("#FF6B9D")
        )
    )

    private val sportsPack = buildPack(
        themeId = "sports",
        category = ClockCategory.SPORTS,
        names = listOf(
            "Football Pitch", "Cricket Crease", "Basketball Hoop", "Tennis Court",
            "F1 Telemetry", "Boxing Ring", "Swim Lanes", "Cycling Peloton",
            "Archery Target", "Golf Green", "Chess Gambit", "Badminton Shuttle",
            "Baseball Diamond", "Hockey Rink", "Skate Halfpipe", "Formula Lap",
            "Gym Chrono", "Marathon Split", "Stadium Lights", "Trophy Podium"
        ),
        subtitles = listOf(
            "Dynamic sports arena geometry with live ball/racer motion",
            "Precision scoreboard & athletic telemetry on pure black",
            "Animated stadium lines & live sports pulse"
        ),
        accents = listOf(
            Color.parseColor("#D8FF3E"), Color.parseColor("#FF3B30"),
            Color.parseColor("#7FE5FF"), Color.parseColor("#6EE7B7"),
            Color.parseColor("#FFD166")
        )
    )

    private val runningPack = buildPack(
        themeId = "running",
        category = ClockCategory.RUNNING,
        names = listOf(
            "Sprint Track", "Neon Runner", "Trail Dash", "Marathon Pace",
            "Hurdle Leap", "City Jogger", "Night Stride", "Relay Baton",
            "Hill Climb", "Track Oval", "Tempo Run", "Dusk Sprinter",
            "Treadmill Pulse", "Forest Trail", "Sunset Mile", "Cadence Dot",
            "Cross Country", "Pacer Light", "Urban Dash", "Wind Runner"
        ),
        subtitles = listOf(
            "Animated sprinting runner stride & velocity track",
            "High-energy cadence rhythm with glowing speed streaks",
            "Dynamic running silhouette across AMOLED track"
        ),
        accents = listOf(
            Color.parseColor("#D8FF3E"), Color.parseColor("#FF5733"),
            Color.parseColor("#6EE7B7"), Color.parseColor("#7FE5FF"),
            Color.WHITE
        )
    )

    private val walkingPack = buildPack(
        themeId = "walking",
        category = ClockCategory.WALKING,
        names = listOf(
            "Evening Stroll", "Moonlit Walk", "Dot Pedestrian", "Rainy Walk",
            "Park Path", "Nordic Stride", "Beach Walk", "Mountain Hike",
            "Quiet Steps", "Zen Walk", "Midnight Wander", "Skyline Stroll",
            "Step Rhythm", "Autumn Walk", "Bridge Crossing", "Morning Brisk",
            "Meadow Walk", "Neon Pavement", "Lantern Walk", "Starlight Step"
        ),
        subtitles = listOf(
            "Calm animated walking silhouette with rhythmic footsteps",
            "Relaxed evening stroll under stars & city horizon",
            "Minimalist mindful walking motion on pure OLED black"
        ),
        accents = listOf(
            Color.parseColor("#B8A4FF"), Color.parseColor("#6EE7B7"),
            Color.parseColor("#FFD166"), Color.WHITE,
            Color.parseColor("#7FE5FF")
        )
    )

    private val coreFaces: List<ClockFaceSpec> = listOf(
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
            subtitle = "Live sunrise/sunset arc & solar phase pill",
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

    val faces: List<ClockFaceSpec> = buildList {
        addAll(coreFaces)
        addAll(nothingUiPack)
        addAll(blackHolePack)
        addAll(rocketEscapePack)
        addAll(cloudPack)
        addAll(waterPack)
        addAll(wildAnimalsPack)
        addAll(dotAnimalsPack)
        addAll(dragonPack)
        addAll(godzillaPack)
        addAll(birdsPack)
        addAll(elephantsPack)
        addAll(girlDancingPack)
        addAll(sportsPack)
        addAll(runningPack)
        addAll(walkingPack)
    }

    fun findById(id: String): ClockFaceSpec =
        faces.firstOrNull { it.id == id } ?: faces.first()
}
