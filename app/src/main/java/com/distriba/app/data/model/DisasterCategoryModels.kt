package com.distriba.app.data.model

import androidx.annotation.DrawableRes
import com.distriba.app.R

data class DisasterCategoryInfo(
    val id: String,
    val title: String,
    val shortDescription: String,
    val overview: String,
    val severityLabel: String,
    val safetyTips: List<String>,
    val learnMoreBefore: List<String>,
    val learnMoreDuring: List<String>,
    val learnMoreAfter: List<String>,
    @DrawableRes val imageRes: Int
)

object DisasterCatalog {
    val categories = listOf(
        DisasterCategoryInfo(
            id = "floods",
            title = "Floods",
            shortDescription = "Overflowing rivers, heavy rainfall, or storm surges submerging low-lying areas.",
            overview = "Floods are among the most frequent natural disasters worldwide. They develop gradually over days or strike suddenly as flash floods, risking lives, drinking water contamination, and infrastructure damage.",
            severityLabel = "High Risk",
            safetyTips = listOf(
                "Move immediately to higher ground if water begins rising.",
                "Never walk, swim, or drive through moving floodwater.",
                "Turn off main electricity and gas before evacuating."
            ),
            learnMoreBefore = listOf("Prepare a waterproof emergency kit.", "Map two elevated evacuation routes.", "Store vital documents in sealed bags."),
            learnMoreDuring = listOf("Listen to official weather alerts.", "Avoid bridges over fast-flowing water.", "Stay indoors on upper floors if trapped."),
            learnMoreAfter = listOf("Boil or treat water before drinking.", "Avoid downed power lines and wet outlets.", "Photograph damage for relief claims."),
            imageRes = R.drawable.disaster_flood
        ),
        DisasterCategoryInfo(
            id = "earthquakes",
            title = "Earthquakes",
            shortDescription = "Sudden ground shaking caused by shifting tectonic plates beneath the surface.",
            overview = "Earthquakes strike without warning and can trigger aftershocks, landslides, or structural collapse. Knowing how to protect yourself within seconds dramatically lowers the risk of serious injury.",
            severityLabel = "Critical",
            safetyTips = listOf(
                "Drop, Cover, and Hold On under sturdy furniture.",
                "Stay away from windows, mirrors, and heavy shelves.",
                "If outdoors, move to an open area clear of buildings and wires."
            ),
            learnMoreBefore = listOf("Anchor tall furniture and water heaters.", "Keep shoes and a flashlight beside your bed.", "Practice household drop-cover drills."),
            learnMoreDuring = listOf("Do not run outside while shaking continues.", "Protect your head and neck with your arms.", "Pull over safely if driving and stay inside."),
            learnMoreAfter = listOf("Expect aftershocks and stay alert.", "Check for gas leaks and structural cracks.", "Use SMS instead of voice calls to keep lines clear."),
            imageRes = R.drawable.disaster_earthquake
        ),
        DisasterCategoryInfo(
            id = "cyclones",
            title = "Cyclones",
            shortDescription = "Intense rotating tropical storms bringing destructive winds and torrential rain.",
            overview = "Cyclones, hurricanes, and typhoons bring extreme winds, coastal storm surges, and prolonged power outages. Early warnings give families valuable hours to reinforce shelter or evacuate safely.",
            severityLabel = "High Risk",
            safetyTips = listOf(
                "Board windows and secure loose outdoor items early.",
                "Evacuate coastal zones when authorities issue orders.",
                "Stay inside an interior room away from glass during peak winds."
            ),
            learnMoreBefore = listOf("Charge power banks and emergency radios.", "Stock 72 hours of water and dry food.", "Trim weak tree branches near your home."),
            learnMoreDuring = listOf("Beware the calm 'eye' — winds return fiercely.", "Keep emergency lighting ready for blackouts.", "Monitor official advisories continuously."),
            learnMoreAfter = listOf("Wait for the official all-clear before exiting.", "Watch for fallen trees, debris, and live wires.", "Avoid flood-contaminated standing water."),
            imageRes = R.drawable.disaster_cyclone
        ),
        DisasterCategoryInfo(
            id = "fires",
            title = "Fires",
            shortDescription = "Rapidly spreading wildfires or structural blazes producing intense heat and smoke.",
            overview = "Fires spread rapidly in dry, windy conditions and generate toxic smoke that reduces visibility and breathing safety. Early evacuation and smoke protection save critical time.",
            severityLabel = "Critical",
            safetyTips = listOf(
                "Evacuate immediately when instructed — never delay.",
                "Stay low beneath smoke and cover nose/mouth with cloth.",
                "Close doors behind you to slow the spread of flames."
            ),
            learnMoreBefore = listOf("Install and test smoke alarms monthly.", "Clear dry brush 10m around buildings.", "Keep fire extinguishers accessible."),
            learnMoreDuring = listOf("Check doors with the back of your hand before opening.", "Use stairs, never elevators, in multi-story buildings.", "If trapped, call 112 and signal from a window."),
            learnMoreAfter = listOf("Do not re-enter until fire crews declare it safe.", "Wear N95 masks if ash or smoke lingers.", "Watch for hidden hot spots and weak roofs."),
            imageRes = R.drawable.disaster_fire
        ),
        DisasterCategoryInfo(
            id = "landslides",
            title = "Landslides",
            shortDescription = "Downward movement of rock, soil, and debris triggered by rain or earthquakes.",
            overview = "Landslides often strike steep slopes after heavy rain, rapid snowmelt, or seismic activity. Recognizing early ground cracks or tilted trees allows timely evacuation.",
            severityLabel = "Moderate",
            safetyTips = listOf(
                "Evacuate steep slopes during heavy, prolonged rainfall.",
                "Watch for new cracks in ground, walls, or tilted trees.",
                "Move quickly perpendicular to the path of sliding debris."
            ),
            learnMoreBefore = listOf("Avoid building near steep runoff channels.", "Keep drainage paths clear of debris.", "Identify safe shelter on firm, flat ground."),
            learnMoreDuring = listOf("Listen for rumbling sounds or snapping trees.", "Stay awake and alert during intense overnight rain.", "Curl into a tight ball protecting your head if trapped."),
            learnMoreAfter = listOf("Stay away from the slide area for secondary slips.", "Report broken utility lines immediately.", "Inspect foundations and nearby slopes carefully."),
            imageRes = R.drawable.disaster_landslide
        ),
        DisasterCategoryInfo(
            id = "tsunamis",
            title = "Tsunamis",
            shortDescription = "Series of massive ocean waves triggered by undersea earthquakes or eruptions.",
            overview = "Tsunami waves can cross entire oceans at jet speeds and flood miles inland within minutes of a coastal quake. Natural warning signs—strong shaking or receding sea—demand immediate action.",
            severityLabel = "Critical",
            safetyTips = listOf(
                "If you feel a strong coastal quake, climb to high ground at once.",
                "Treat sudden receding seawater as an urgent warning sign.",
                "Stay on high ground for hours — later waves can be larger."
            ),
            learnMoreBefore = listOf("Know the tsunami evacuation zone at beaches.", "Practice reaching high ground on foot.", "Enable mobile emergency alert broadcasts."),
            learnMoreDuring = listOf("Move inland and at least 30m above sea level.", "Leave belongings behind; speed saves lives.", "Do not stop to watch or film incoming waves."),
            learnMoreAfter = listOf("Return only after official government clearance.", "Avoid coastal debris and damaged piers.", "Expect hazardous currents and disrupted utilities."),
            imageRes = R.drawable.disaster_tsunami
        )
    )
}
