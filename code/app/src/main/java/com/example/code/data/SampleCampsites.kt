package com.example.code.data

import com.example.code.Campsite
import com.google.firebase.Timestamp
import java.util.Date

/** Temporary placeholder campsites until Firestore is figured out, now used for screen previews
 *  Outstanding Issues: N/A
 */

object SampleCampsites {
    fun all(): List<Campsite> = listOf(
        Campsite(
            name = "Rainbow Valley",
            locationName = "Edmonton, AB",
            occupancy = 8,
            price = 45.0,
            rating = 4.5,
            policy = "No fires after 11 pm.",
            description = "Scenic valley campsite with river access and fire pits.",
            tags = "nature, family, river",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 1
        ),
        Campsite(
            name = "Shakers Acres",
            locationName = "Edmonton, AB",
            occupancy = 4,
            price = 60.0,
            rating = 4.8,
            policy = "Quiet hours after 11 pm.",
            description = "Quiet wooded campsite close to city amenities.",
            tags = "quiet, wooded, relaxing",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 1
        ),
        Campsite(
            name = "Winterburn",
            locationName = "Edmonton, AB",
            occupancy = 5,
            price = 50.0,
            rating = 4.6,
            policy = "No fires during fire bans.",
            description = "Open grassy campsites with electrical hookups.",
            tags = "rv, open, electrical",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 1
        ),
        Campsite(
            name = "Elk Island Retreat",
            locationName = "Edmonton, AB",
            occupancy = 6,
            price = 40.0,
            rating = 4.3,
            policy = "No fireworks.",
            description = "Private forested camping adjacent to national park.",
            tags = "forest, wildlife, hiking",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 1
        ),
        Campsite(
            name = "Astotin Lake",
            locationName = "Edmonton, AB",
            occupancy = 4,
            price = 50.0,
            rating = 4.6,
            policy = "No glass near lake.",
            description = "Lakeside camping with excellent canoeing and kayaking.",
            tags = "lake, kayaking, beach",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 1
        ),
        Campsite(
            name = "Tunnel Mountain",
            locationName = "Banff, AB",
            occupancy = 6,
            price = 70.0,
            rating = 4.9,
            policy = "Keep food locked up overnight.",
            description = "Mountain views with wildlife sightings and modern washrooms.",
            tags = "mountains, views, wildlife",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 2
        ),
        Campsite(
            name = "Whistlers",
            locationName = "Jasper, AB",
            occupancy = 8,
            price = 65.0,
            rating = 4.7,
            policy = "No generators. Quiet hours after 10 pm.",
            description = "Large wooded campground surrounded by towering peaks.",
            tags = "jasper, wooded, hiking",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 1
        ),
        Campsite(
            name = "Spray Valley",
            locationName = "Canmore, AB",
            occupancy = 5,
            price = 55.0,
            rating = 4.4,
            policy = "Pets welcome on leash.",
            description = "Rustic lakeside camping in the Canadian Rockies.",
            tags = "rustic, rockies, fishing",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 4
        ),
        Campsite(
            name = "Dinosaur Badlands",
            locationName = "Drumheller, AB",
            occupancy = 6,
            price = 40.0,
            rating = 4.2,
            policy = "Stay on marked trails. No fossil collecting.",
            description = "Unique canyon and hoodoo views under starry skies.",
            tags = "badlands, stargazing, canyon",
            bookingStart = Timestamp(Date(System.currentTimeMillis())),
            bookingEnd = Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)),
            ownerID = 4
        ),
    )
}
