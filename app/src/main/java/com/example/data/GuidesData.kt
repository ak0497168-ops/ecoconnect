package com.example.data

object GuidesData {
    val guides: List<Guide> = listOf(
        Guide(
            id = "guide-patratu-001",
            name = "Amit Kumar",
            hindiName = "अमित कुमार",
            location = "Patratu Valley, Jharkhand",
            district = "Ramgarh",
            languages = listOf("Hindi", "English"),
            specialization = "Nature Tourism & Scenic Sightseeing",
            services = listOf(
                "Patratu Valley sightseeing",
                "Scenic viewpoint guidance",
                "Photography spots",
                "Local sightseeing assistance"
            ),
            pricePerDay = 800,
            experienceYears = 5,
            isDemo = true,
            about = "Hello! I am Amit, a born-and-raised local enthusiast of the Ramgarh plateau. For over five years, I have guided travellers through Patratu's 36 hairpin curves, hidden lake coves, and prime sunrise photography spots. I also assist tourists with boating arrangements and introducing genuine rural street food.",
            photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
            destinationIds = listOf("patratu-valley"),
            rating = 4.9f,
            reviewsCount = 112,
            contactPhonePlaceholder = "+91 98XXX XXXXX",
            isVillageCertified = true,
            category = GuideCategory.LOCAL_SIGHTSEEING
        ),
        Guide(
            id = "guide-hundru-002",
            name = "Birsa Munda Jr.",
            hindiName = "बिरसा मुंडा",
            location = "Angara, Ranchi District",
            district = "Ranchi",
            languages = listOf("Hindi", "Mundari", "English"),
            specialization = "Waterfall Trekking & Tribal Lore",
            services = listOf(
                "Safe canyon and rock descent",
                "Subarnarekha River lore & storytelling",
                "Wild medicinal plant identification",
                "Village homestay and artisanal crafts introduction"
            ),
            pricePerDay = 750,
            experienceYears = 6,
            isDemo = true,
            about = "Native to the Angara tribal belt near Hundru Falls. Passionate about showing travellers the hidden geological marvels of the canyon while sharing oral folklore of our indigenous communities and sacred Sarna groves.",
            photoUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
            destinationIds = listOf("hundru-falls"),
            rating = 4.8f,
            reviewsCount = 84,
            contactPhonePlaceholder = "+91 94XXX XXXXX",
            isVillageCertified = true,
            category = GuideCategory.ADVENTURE
        ),
        Guide(
            id = "guide-dassam-003",
            name = "Sunita Oraon",
            hindiName = "सुनीता उरांव",
            location = "Bundu / Taimara, Ranchi",
            district = "Ranchi",
            languages = listOf("Hindi", "Kurmali", "English"),
            specialization = "Forest Trails & Indigenous Culture",
            services = listOf(
                "Dassam 10-stream viewpoint discovery",
                "Tribal women SHG handicraft center visits",
                "Traditional organic forest food tasting",
                "Eco-friendly picnic area facilitation"
            ),
            pricePerDay = 700,
            experienceYears = 4,
            isDemo = true,
            about = "Community coordinator and certified eco-tour guide. I love sharing how our indigenous Oraon culture protects sacred trees and mountain waters.",
            photoUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
            destinationIds = listOf("dassam-falls"),
            rating = 4.7f,
            reviewsCount = 65,
            contactPhonePlaceholder = "+91 97XXX XXXXX",
            isVillageCertified = true,
            category = GuideCategory.CULTURAL
        ),
        Guide(
            id = "guide-betla-004",
            name = "Rajesh Soren",
            hindiName = "राजेश सोरेन",
            location = "Betla, Latehar District",
            district = "Latehar",
            languages = listOf("Hindi", "Santhali", "English"),
            specialization = "Wildlife Tracking & Chero Dynasty History",
            services = listOf(
                "Betla jungle wildlife spotting (Elephants, Gaur)",
                "Palamu Fort architectural history tours",
                "Bird watching & animal call identification",
                "Latehar forest night patrol awareness"
            ),
            pricePerDay = 950,
            experienceYears = 8,
            isDemo = true,
            about = "Senior wildlife tracker trained in Betla Tiger Reserve buffer zones. I have guided photographers, researchers, and families through Palamu's ancient Sal forests for 8+ years.",
            photoUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
            destinationIds = listOf("betla-national-park"),
            rating = 4.95f,
            reviewsCount = 142,
            contactPhonePlaceholder = "+91 91XXX XXXXX",
            isVillageCertified = true,
            category = GuideCategory.WILDLIFE
        ),
        Guide(
            id = "guide-netarhat-005",
            name = "Vikas Tirkey",
            hindiName = "विकास तिर्की",
            location = "Netarhat, Latehar District",
            district = "Latehar",
            languages = listOf("Hindi", "English"),
            specialization = "Hill Ecology, Pine Forest Walks & Sunset Photography",
            services = listOf(
                "Magnolia Point sunset guidance & history",
                "Koel viewpoint & pine forest treks",
                "Ghaghri waterfalls hidden trail access",
                "Stargazing & local herbal tea walks"
            ),
            pricePerDay = 850,
            experienceYears = 5,
            isDemo = true,
            about = "Netarhat native dedicated to eco-friendly mountain tourism. I help visitors experience the peaceful rhythm of the hills without harming delicate forest flora.",
            photoUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&w=400&q=80",
            destinationIds = listOf("netarhat"),
            rating = 4.9f,
            reviewsCount = 98,
            contactPhonePlaceholder = "+91 96XXX XXXXX",
            isVillageCertified = true,
            category = GuideCategory.NATURE
        ),
        Guide(
            id = "guide-deoghar-006",
            name = "Manoj Jha",
            hindiName = "मनोज झा",
            location = "Deoghar, Santhal Parganas",
            district = "Deoghar",
            languages = listOf("Hindi", "Maithili", "English"),
            specialization = "Spiritual Heritage & Trikut Hills Trekking",
            services = listOf(
                "Baidyanath Dham temple history & darshan queue guidance",
                "Trikut Pahar cable car & hermitage cave walk",
                "Tapovan natural boulder caves trail",
                "Authentic local Peda cooperative food stops"
            ),
            pricePerDay = 650,
            experienceYears = 7,
            isDemo = true,
            about = "Certified cultural heritage guide in Deoghar. Helping pilgrims and travellers understand the rich spiritual lore and natural beauty of the Santhal Pargana hills.",
            photoUrl = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=400&q=80",
            destinationIds = listOf("deoghar"),
            rating = 4.8f,
            reviewsCount = 130,
            contactPhonePlaceholder = "+91 93XXX XXXXX",
            isVillageCertified = true,
            category = GuideCategory.CULTURAL
        )
    )

    fun getById(id: String): Guide? {
        return guides.find { it.id == id }
    }

    fun getGuidesForDestination(destinationId: String): List<Guide> {
        return guides.filter { it.destinationIds.contains(destinationId) }
    }
}
