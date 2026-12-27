package com.example.data

object CommunityData {
    val providers: List<CommunityProvider> = listOf(
        CommunityProvider(
            id = "comm-home-01",
            type = ProviderType.HOMESTAY,
            name = "Sarna Tribal Forest Homestay",
            village = "Mahuadanr, Near Betla",
            district = "Latehar",
            description = "Traditional mud-plastered eco-cottages surrounded by bamboo groves. Experience home-cooked rural food, solar lanterns, and village hospitality.",
            offering = "Private Mud Cottage + All 3 Tribal Meals",
            priceRange = "₹1,200 / night per guest",
            contactPlaceholder = "+91 98XXX XXXXX",
            badge = "Community Owned"
        ),
        CommunityProvider(
            id = "comm-home-02",
            type = ProviderType.HOMESTAY,
            name = "Netarhat Mist Valley Cottage",
            village = "Chiraia Village, Netarhat",
            district = "Latehar",
            description = "Cozy wooden farm cottage with views of organic pear orchards and valley fog. Managed by a local Oraon family cooperative.",
            offering = "Family Room + Campfire + Herbal Breakfast",
            priceRange = "₹1,500 / night",
            contactPlaceholder = "+91 94XXX XXXXX",
            badge = "100% Organic"
        ),
        CommunityProvider(
            id = "comm-art-01",
            type = ProviderType.ARTISAN,
            name = "Sohrai & Khovar Painting Guild",
            village = "Padma Village, Hazaribagh",
            district = "Hazaribagh",
            description = "GI-tagged indigenous tribal wall painting art passed down through generations using natural ochres, clays, and mud colors.",
            offering = "Handmade Canvas Art, Painted Terracotta & Coasters",
            priceRange = "₹350 - ₹2,500",
            contactPlaceholder = "+91 91XXX XXXXX",
            badge = "GI-Tagged Art"
        ),
        CommunityProvider(
            id = "comm-art-02",
            type = ProviderType.ARTISAN,
            name = "Malhar Dokra Bell-Metal Craftsmen",
            village = "Ghatshila Tribal Cluster",
            district = "East Singhbhum",
            description = "Ancient lost-wax bell metal casting representing tribal folklore, elephants, brass figurines, and forest jewelry.",
            offering = "Dokra Figurines & Traditional Brass Lamps",
            priceRange = "₹450 - ₹3,000",
            contactPlaceholder = "+91 93XXX XXXXX",
            badge = "Heritage Craft"
        ),
        CommunityProvider(
            id = "comm-food-01",
            type = ProviderType.FOOD,
            name = "Adivasi Rasoi - Traditional Kitchen",
            village = "Ormanjhi / Angara",
            district = "Ranchi",
            description = "Wholesome indigenous meals served on Sal leaf pattals. Featuring Chilka Roti, Dhooska with Chana curry, Madua Roti, and seasonal bamboo shoots.",
            offering = "Traditional Jharkhand Thali & Herbal Drinks",
            priceRange = "₹120 - ₹250 per plate",
            contactPlaceholder = "+91 95XXX XXXXX",
            badge = "Women SHG Run"
        ),
        CommunityProvider(
            id = "comm-trans-01",
            type = ProviderType.TRANSPORT,
            name = "Chotanagpur Rural Eco-Mobility",
            village = "Ramgarh Junction",
            district = "Ramgarh",
            description = "Local cooperative of verified drivers providing safe transit through Patratu Valley ghats and remote waterfall trails.",
            offering = "Full-day Valley Sightseeing & Station Pickups",
            priceRange = "₹1,800 - ₹2,400 / day",
            contactPlaceholder = "+91 92XXX XXXXX",
            badge = "Verified Cooperative"
        )
    )
}
