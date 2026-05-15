package com.sjc.kaushalyakarnataka.data.repository

import com.sjc.kaushalyakarnataka.data.model.Review
import com.sjc.kaushalyakarnataka.data.model.ServiceCard
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile

object SampleData {
    val workers = listOf(
        WorkerProfile(
            id = "w1",
            name = "Ramesh Kumar",
            trade = TradeCategory.ELECTRICIAN,
            location = "Chikkaballapur Town",
            phone = "+91 98765 43210",
            bio = "15 years wiring homes and shops.",
            serviceCards = listOf(
                ServiceCard("s1", "Fan Repair", "Rs. 200"),
                ServiceCard("s2", "House Wiring", "Starting at Rs. 500")
            ),
            isVerified = true,
            averageRating = 4.6,
            reviewCount = 12
        ),
        WorkerProfile(
            id = "w2",
            name = "Lakshmi Devi",
            trade = TradeCategory.PLUMBER,
            location = "Gauribidanur",
            phone = "+91 91234 56789",
            serviceCards = listOf(
                ServiceCard("s3", "Tap Repair", "Rs. 150"),
                ServiceCard("s4", "Bathroom Fitting", "From Rs. 800")
            ),
            averageRating = 4.2,
            reviewCount = 8
        ),
        WorkerProfile(
            id = "w3",
            name = "Suresh Reddy",
            trade = TradeCategory.CARPENTER,
            location = "Bagepalli",
            phone = "+91 99887 76655",
            serviceCards = listOf(
                ServiceCard("s5", "Door Frame", "Rs. 1,200"),
                ServiceCard("s6", "Custom Shelf", "Quote on visit")
            ),
            isVerified = true,
            averageRating = 4.9,
            reviewCount = 21
        ),
        WorkerProfile(
            id = "w4",
            name = "Manjunath",
            trade = TradeCategory.PAINTER,
            location = "Sidlaghatta",
            phone = "+91 90000 11122",
            serviceCards = listOf(
                ServiceCard("s7", "Room Painting", "Rs. 12/sq ft"),
                ServiceCard("s8", "Exterior Coat", "From Rs. 3,500")
            ),
            averageRating = 3.8,
            reviewCount = 5
        )
    )

    val reviews = listOf(
        Review("r1", "w1", "Priya", 5, "Fixed our fan same day. Fair price.", System.currentTimeMillis() - 86400000),
        Review("r2", "w1", "Venkat", 4, "Good work on new wiring.", System.currentTimeMillis() - 172800000),
        Review("r3", "w3", "Anitha", 5, "Beautiful custom shelf.", System.currentTimeMillis() - 3600000)
    )
}
