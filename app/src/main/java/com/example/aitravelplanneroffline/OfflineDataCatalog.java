package com.example.aitravelplanneroffline;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Rich offline catalog for Destinations, Hotels, Flights, and FAQs.
 * Includes both international spots from UI mockups (Paris, Dubai, Tokyo, London, New York, Bali, Turkey)
 * and northern Pakistan destinations (Hunza, Skardu, Swat, Fairy Meadows).
 */
public class OfflineDataCatalog {

    public static class Destination {
        public final String name;
        public final String country;
        public final String rating;
        public final String reviews;
        public final String bestTime;
        public final String landmark;
        public final String description;
        public final String tips;
        public final int accentColor;
        public final float mapX; // Normalized 0..1 on offline map
        public final float mapY;
        public final String airportCode;
        public final boolean isMountain;

        public Destination(String name, String country, String rating, String reviews,
                           String bestTime, String landmark, String description, String tips,
                           int accentColor, float mapX, float mapY, String airportCode, boolean isMountain) {
            this.name = name;
            this.country = country;
            this.rating = rating;
            this.reviews = reviews;
            this.bestTime = bestTime;
            this.landmark = landmark;
            this.description = description;
            this.tips = tips;
            this.accentColor = accentColor;
            this.mapX = mapX;
            this.mapY = mapY;
            this.airportCode = airportCode;
            this.isMountain = isMountain;
        }
    }

    public static class Hotel {
        public final String name;
        public final String city;
        public final String category; // Top Rated, Budget, Luxury
        public final String rating;
        public final String reviews;
        public final int pricePerNight;
        public final String amenities;

        public Hotel(String name, String city, String category, String rating, String reviews,
                     int pricePerNight, String amenities) {
            this.name = name;
            this.city = city;
            this.category = category;
            this.rating = rating;
            this.reviews = reviews;
            this.pricePerNight = pricePerNight;
            this.amenities = amenities;
        }
    }

    public static class Flight {
        public final String airline;
        public final String route;
        public final String duration;
        public final String stops;
        public final String dateLabel;
        public final int price;

        public Flight(String airline, String route, String duration, String stops, String dateLabel, int price) {
            this.airline = airline;
            this.route = route;
            this.duration = duration;
            this.stops = stops;
            this.dateLabel = dateLabel;
            this.price = price;
        }
    }

    public static List<Destination> getAllDestinations() {
        List<Destination> list = new ArrayList<>();
        list.add(new Destination(
                "Paris", "France", "4.8", "(2.1M reviews)", "April to October",
                "Eiffel Tower",
                "Iconic landmark of Paris with world-class museums, Seine river walks, and cozy cafes.",
                "Book Louvre & Eiffel slots early and save metro pass offline.",
                0xFF2F6BFF, 0.44f, 0.36f, "CDG", false
        ));
        list.add(new Destination(
                "Dubai", "UAE", "4.9", "(1.8M reviews)", "November to March",
                "Burj Khalifa",
                "Futuristic skyline, desert safaris, Dubai Mall fountains, and golden beaches.",
                "Carry light cotton wear and book desert safari for late afternoon.",
                0xFF0EA5E9, 0.62f, 0.52f, "DXB", false
        ));
        list.add(new Destination(
                "Turkey", "Istanbul & Cappadocia", "4.8", "(1.5M reviews)", "April to November",
                "Hagia Sophia & Hot Air Balloons",
                "Blend of historic bazaars, Bosphorus cruises, and sunrise balloon valleys.",
                "Keep offline tram map for Istanbul and book balloon flights early.",
                0xFFEC4899, 0.56f, 0.42f, "IST", false
        ));
        list.add(new Destination(
                "Tokyo", "Japan", "4.9", "(1.9M reviews)", "March to May",
                "Shibuya & Mount Fuji Views",
                "Vibrant neon districts, serene shrines, sushi markets, and bullet trains.",
                "Get an IC transit card and download offline rail maps.",
                0xFF8B5CF6, 0.85f, 0.40f, "HND", false
        ));
        list.add(new Destination(
                "London", "United Kingdom", "4.7", "(1.6M reviews)", "May to September",
                "Big Ben & Tower Bridge",
                "Royal palaces, British Museum, West End theatres, and Thames river walks.",
                "Carry a compact umbrella and use contactless transit.",
                0xFF2563EB, 0.40f, 0.30f, "LHR", false
        ));
        list.add(new Destination(
                "New York", "USA", "4.8", "(2.4M reviews)", "April to June",
                "Statue of Liberty & Central Park",
                "Iconic skyline, Broadway shows, museums, and diverse food neighborhoods.",
                "Walk Central Park early morning and save subway map offline.",
                0xFF1D4ED8, 0.20f, 0.38f, "JFK", false
        ));
        list.add(new Destination(
                "Bali", "Indonesia", "4.8", "(1.4M reviews)", "May to September",
                "Uluwatu Temple & Ubud Terraces",
                "Tropical beaches, lush rice terraces, waterfalls, and peaceful retreats.",
                "Rent a scooter or private driver for Ubud and coastal cliffs.",
                0xFF10B981, 0.80f, 0.68f, "DPS", false
        ));
        list.add(new Destination(
                "Hunza Valley", "Gilgit-Baltistan, Pakistan", "4.9", "(420k reviews)", "April to October",
                "Baltit Fort & Attabad Lake",
                "Majestic Karakoram peaks, turquoise lakes, apricot blossoms, and ancient forts.",
                "Carry warm layers even in summer and keep offline maps saved.",
                0xFF0F766E, 0.68f, 0.44f, "GIL", true
        ));
        list.add(new Destination(
                "Skardu", "Gilgit-Baltistan, Pakistan", "4.9", "(380k reviews)", "May to September",
                "Shangrila & Deosai Plains",
                "Alpine lakes, high-altitude cold desert, and gateway to K2.",
                "Acclimatize gently and pack UV sunglasses.",
                0xFF0284C7, 0.70f, 0.46f, "KDU", true
        ));
        list.add(new Destination(
                "Swat Valley", "KPK, Pakistan", "4.7", "(310k reviews)", "March to October",
                "Malam Jabba & Mahodand Lake",
                "Green pine valleys, crystal rivers, and family-friendly mountain resorts.",
                "Start morning drives early and carry local cash.",
                0xFF059669, 0.66f, 0.45f, "SWN", true
        ));
        return list;
    }

    public static Destination findDestination(String query) {
        if (query != null) {
            String q = query.trim().toLowerCase(Locale.getDefault());
            for (Destination d : getAllDestinations()) {
                if (d.name.toLowerCase(Locale.getDefault()).contains(q)
                        || d.landmark.toLowerCase(Locale.getDefault()).contains(q)
                        || d.country.toLowerCase(Locale.getDefault()).contains(q)) {
                    return d;
                }
            }
        }
        return getAllDestinations().get(0);
    }

    public static List<Hotel> getHotelsForCity(String city) {
        String target = (city == null || city.trim().isEmpty()) ? "Paris" : city.trim();
        List<Hotel> list = new ArrayList<>();
        list.add(new Hotel(target + " Luxury Hotel", target, "Luxury", "4.8", "(1.2k reviews)", 120, "Free WiFi • Breakfast • City View"));
        list.add(new Hotel("City Stay Hotel " + target, target, "Budget", "4.6", "(856 reviews)", 80, "Central Location • Offline Check-in"));
        list.add(new Hotel("Grand Palace Suites", target, "Top Rated", "4.9", "(2.1k reviews)", 195, "Spa • Airport Shuttle • Rooftop"));
        list.add(new Hotel("Traveler's Cozy Inn", target, "Budget", "4.5", "(610 reviews)", 55, "24/7 Desk • Metro Access"));
        list.add(new Hotel("Horizon Boutique Stay", target, "Top Rated", "4.8", "(980 reviews)", 140, "AI Concierge • Balcony"));
        return list;
    }

    public static List<Flight> getFlightsForDestination(String destinationName) {
        Destination dest = findDestination(destinationName);
        String toCode = dest.airportCode;
        List<Flight> list = new ArrayList<>();
        list.add(new Flight("Air France", "LHR → " + toCode, "2h 20m", "Direct", "Tue, 16 Dec 2025", 450));
        list.add(new Flight("Emirates", "DXB → " + toCode, "2h 15m", "Direct", "Tue, 16 Dec 2025", 480));
        list.add(new Flight("Turkish Airlines", "IST → " + toCode, "3h 10m", "Direct", "Wed, 17 Dec 2025", 410));
        list.add(new Flight("Qatar Airways", "DOH → " + toCode, "4h 05m", "1 Stop", "Thu, 18 Dec 2025", 390));
        return list;
    }

    public static String[] getFaqs() {
        return new String[]{
                "Q: Does AI Travel Planner work completely offline?\nA: Yes! Our on-device TFLite AI model, itineraries, maps, expenses, and journal all work offline and sync to Firebase when online.",
                "Q: How does offline Firebase sync work?\nA: Firestore caches all trips, bookings, and expenses locally on your phone and automatically uploads changes once internet returns.",
                "Q: How do I generate a personalized AI trip?\nA: Open AI Trip Planner, pick preference chips like Adventure or Culture, and tap Generate Plan."
        };
    }
}
