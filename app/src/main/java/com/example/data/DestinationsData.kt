package com.example.data

object DestinationsData {
    val destinations: List<Destination> = listOf(
        Destination(
            id = "patratu-valley",
            name = "Patratu Valley",
            hindiName = "पतरातू घाटी",
            location = "Ramgarh District, Jharkhand",
            district = "Ramgarh",
            category = DestinationCategory.SCENIC_VALLEY,
            shortDescription = "Scenic serpentine hairpin roads winding through lush Chotanagpur plateau hills and the sparkling Patratu Dam reservoir.",
            fullDescription = "Patratu Valley is one of Jharkhand's most celebrated scenic mountain passes. Situated near Ranchi and Ramgarh, the meandering ghat road with sharp S-curves provides breathtaking views of emerald green forests and the expansive Patratu Dam waters. It is renowned for breathtaking sunrise and sunset vistas, cool mountain breezes, lakeside boating, and roadside stalls selling local tribal forest honey and rural delicacies.",
            imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80",
            highlights = listOf(
                "36 Scenic hairpin bends with panorama viewpoints",
                "Patratu Lake Resort & Eco-Island",
                "Sunrise and sunset photography decks",
                "Serene speed boating & pedal boats"
            ),
            activities = listOf(
                "Ghat road scenic drive & cycling",
                "Lakeside boating & water sports",
                "Landscape photography",
                "Village walk & local snacks (Chilka Roti, Dhooska)"
            ),
            suggestedDuration = "Full Day / 1-2 Days",
            bestTimeToVisit = "October to March",
            entryFee = "Free access (Boating: ₹100-₹300)",
            responsibleTips = listOf(
                "Do not throw plastic or food wrappers along the scenic ghat turns.",
                "Maintain safe driving speeds; avoid stopping on blind hairpin curves.",
                "Purchase fresh local forest produce directly from roadside tribal vendors.",
                "Keep lake waters pristine; refrain from littering near boating docks."
            ),
            guideIds = listOf("guide-patratu-001"),
            rating = 4.9f,
            reviewsCount = 312
        ),
        Destination(
            id = "hundru-falls",
            name = "Hundru Falls",
            hindiName = "हुंडरू जलप्रपात",
            location = "Ranchi District, Jharkhand",
            district = "Ranchi",
            category = DestinationCategory.WATERFALL,
            shortDescription = "Majestic 320-foot cascading waterfall on the Subarnarekha River, tumbling over ancient metamorphic rock formations.",
            fullDescription = "Hundru Falls is one of the highest and most awe-inspiring waterfalls in Jharkhand. Formed by the course of the holy Subarnarekha River, the water plunges from a height of 98 meters (322 feet) into an emerald natural pool surrounded by dense forests. The unique rock erosion patterns and misty spray create an unforgettable spectacle for nature enthusiasts and trekkers.",
            imageUrl = "https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=800&q=80",
            highlights = listOf(
                "98-meter vertical plunge of Subarnarekha River",
                "Spectacular rocky pool and gorge canyon",
                "Dense Sal forest trekking trails",
                "Monsoon and post-monsoon roaring cascades"
            ),
            activities = listOf(
                "Nature trekking down the gorge steps",
                "Waterfall photography and misty spray relaxation",
                "Tasting freshly prepared local Dhooska and Ghugni",
                "Bird watching along riverbanks"
            ),
            suggestedDuration = "Half Day / 4-5 Hours",
            bestTimeToVisit = "July to February",
            entryFee = "₹20 per person",
            responsibleTips = listOf(
                "Never cross security barricades or swim in turbulent deep rapids.",
                "Carry back all plastic bottles and snack pouches.",
                "Respect local tribal sacred groves (Sarna sthal) near the river.",
                "Hire local youth guides for safe descent through rock pathways."
            ),
            guideIds = listOf("guide-hundru-002"),
            rating = 4.7f,
            reviewsCount = 245
        ),
        Destination(
            id = "dassam-falls",
            name = "Dassam Falls",
            hindiName = "दसम जलप्रपात",
            location = "Taimara, Ranchi District",
            district = "Ranchi",
            category = DestinationCategory.WATERFALL,
            shortDescription = "Spectacular 144-foot waterfall on the Kanchi River, renowned for its ten thunderous converging streams.",
            fullDescription = "Also known as Dassam Ghagh, this dramatic waterfall is located on the Kanchi River, a tributary of the Subarnarekha. The word 'Da-song' in the local Mundari language signifies pouring water like a musical drum. Falling from a height of 44 meters, the water splits into ten streams cascading across rugged granite cliffs.",
            imageUrl = "https://images.unsplash.com/photo-1437482078695-dc3923a91f5c?auto=format&fit=crop&w=800&q=80",
            highlights = listOf(
                "Ten converging water streams tumbling across rock steps",
                "Pristine natural swimming pools in summer safe zones",
                "Quiet woodland picnic spots under canopy of Mahua trees",
                "Rich Mundari and Kurmali indigenous folklore"
            ),
            activities = listOf(
                "Rock-step viewpoints observation",
                "Forest trail walking & listening to cascading sounds",
                "Meeting local bamboo craft artisans",
                "Sampling fresh forest jackfruit and tamarind"
            ),
            suggestedDuration = "Half Day / 3-4 Hours",
            bestTimeToVisit = "September to March",
            entryFee = "₹15 per person",
            responsibleTips = listOf(
                "Avoid loud music or bluetooth speakers that disturb forest wildlife.",
                "Stay strictly on marked viewing platforms.",
                "Support tribal women self-help groups (SHGs) selling herbal tea and snacks.",
                "Do not carve names or paint on natural rock surfaces."
            ),
            guideIds = listOf("guide-dassam-003"),
            rating = 4.6f,
            reviewsCount = 189
        ),
        Destination(
            id = "betla-national-park",
            name = "Betla National Park",
            hindiName = "बेतला राष्ट्रीय उद्यान",
            location = "Latehar & Palamu Districts",
            district = "Latehar",
            category = DestinationCategory.WILDLIFE,
            shortDescription = "Historic national park featuring wild Asian elephants, leopards, sloth bears, and 16th-century Chero dynasty forest forts.",
            fullDescription = "Betla National Park was one of the earliest wildlife reserves declared under Project Tiger in India. Spanning lush Sal and bamboo forests across the Chotanagpur Plateau, Betla is sanctuary to majestic wild elephant herds, gaur (Indian bison), chital, sloth bears, and rare hornbills. Hidden deep within the wilderness stand the historic ruins of the 16th-century Palamu Forts built by the indigenous Chero rulers.",
            imageUrl = "https://images.unsplash.com/photo-1547471080-7cc2caa01a7e?auto=format&fit=crop&w=800&q=80",
            highlights = listOf(
                "Open Jeep safaris with trained tribal trackers",
                "Ancient Palamu Chero Forts deep in the forest",
                "Natural elephant bathing waterholes",
                "Over 170 bird species and rich indigenous flora"
            ),
            activities = listOf(
                "Early morning jungle safari drive",
                "Heritage exploration of Palamu Fort ruins",
                "Eco-lodge stay near jungle boundary",
                "Evening tribal dance and folk storytelling"
            ),
            suggestedDuration = "2-3 Days",
            bestTimeToVisit = "November to April",
            entryFee = "₹50 per person (Jeep Safari: ₹1500-₹2200)",
            responsibleTips = listOf(
                "Maintain silence inside the safari zones; no sudden movements or flash photography.",
                "Do not alight from safari vehicles outside designated watchtowers.",
                "Opt for homestays managed by the local Oraon and Chero tribal families.",
                "Never feed monkeys or wild animals encountered along paths."
            ),
            guideIds = listOf("guide-betla-004"),
            rating = 4.8f,
            reviewsCount = 410
        ),
        Destination(
            id = "netarhat",
            name = "Netarhat",
            hindiName = "नेतरहाट (छोटानागपुर की रानी)",
            location = "Latehar District, Jharkhand",
            district = "Latehar",
            category = DestinationCategory.SCENIC_VALLEY,
            shortDescription = "The 'Queen of Chotanagpur' perched at 3,600 feet, famed for Magnolia Point sunset, pine forests, and cool hill breeze.",
            fullDescription = "Perched at an altitude of over 1,070 meters above sea level, Netarhat is Jharkhand's premier hill station. Surrounded by dense pine and Sal woodlands, fragrant pear orchards, and misty valleys, Netarhat offers sublime weather year-round. The legendary Magnolia Point provides an unforgettable vista of the sun dipping behind undulating hill ridges.",
            imageUrl = "https://images.unsplash.com/photo-1519681393784-d120267933ba?auto=format&fit=crop&w=800&q=80",
            highlights = listOf(
                "Magnolia Point sunset panoramic cliff",
                "Koel View Point with winding river below",
                "Lush colonial pine forests and pear orchards",
                "Upper Ghaghri and Lower Ghaghri forest waterfalls"
            ),
            activities = listOf(
                "Pine forest walks and meditation",
                "Sunset viewing with hot roasted spiced corn",
                "Visiting Netarhat Residential School & heritage bungalow",
                "Stargazing under clear unpolluted night skies"
            ),
            suggestedDuration = "2 Days",
            bestTimeToVisit = "September to March",
            entryFee = "Free access",
            responsibleTips = listOf(
                "Do not light open campfires in dry pine needle groves.",
                "Support village homestays and taste organic madua (finger millet) rotis.",
                "Respect the tranquility of the hill station; avoid revving engines.",
                "Carry reusable water containers to minimize single-use plastics."
            ),
            guideIds = listOf("guide-netarhat-005"),
            rating = 4.9f,
            reviewsCount = 378
        ),
        Destination(
            id = "deoghar",
            name = "Deoghar",
            hindiName = "देवघर (बाबा बैद्यनाथ धाम)",
            location = "Santhal Parganas Division, Jharkhand",
            district = "Deoghar",
            category = DestinationCategory.SPIRITUAL,
            shortDescription = "Ancient holy city housing Baba Baidyanath Jyotirlinga, Trikut Pahar cable car, and serene spiritual heritage.",
            fullDescription = "Deoghar, meaning 'Abode of Gods', is home to the venerable Baidyanath Jyotirlinga temple, one of the 12 sacred Jyotirlingas in India. Beyond temple pilgrimage, Deoghar boasts the scenic Trikut Pahar hill peaks, Tapovan hermit caves, and Nandan Pahar park. The region is also famous for its delicious Peda sweet confection made fresh by local cow-herder milk cooperatives.",
            imageUrl = "https://images.unsplash.com/photo-1544735716-392fe2489ffa?auto=format&fit=crop&w=800&q=80",
            highlights = listOf(
                "Baba Baidyanath Dham Jyotirlinga Temple complex",
                "Trikut Pahar three-peak trek and ropeway",
                "Tapovan natural boulder caves of Valmiki legend",
                "World-famous Deoghar Peda authentic sweet markets"
            ),
            activities = listOf(
                "Early morning peaceful temple darshan",
                "Climbing or ropeway ride on Trikut Hills",
                "Exploring local lac bangle and handicraft bazaars",
                "Spiritual heritage walk through old ashrams"
            ),
            suggestedDuration = "1-2 Days",
            bestTimeToVisit = "October to March",
            entryFee = "Free access (Ropeway/VIP passes separate)",
            responsibleTips = listOf(
                "Dress modestly when entering temple precincts.",
                "Purchase genuine Peda directly from local cooperative shops.",
                "Use biodegradable cloth bags when shopping at temple markets.",
                "Respect local spiritual rituals and queues without pushing."
            ),
            guideIds = listOf("guide-deoghar-006"),
            rating = 4.8f,
            reviewsCount = 520
        )
    )

    fun getById(id: String): Destination? {
        return destinations.find { it.id == id }
    }
}
