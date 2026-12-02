package com.example.aitravelplanneroffline;

import android.content.Context;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * On-device Offline AI Assistant combining TFLite travel style classification
 * with smart offline natural-language travel guidance, packing suggestions, and budget insights.
 */
public class OfflineAiAssistant {

    public static String predictBestStyle(Context context, String destination, int days, float budget, String selectedChips) {
        if (!TextUtils.isEmpty(selectedChips)) {
            return selectedChips;
        }
        return predictWithTflite(context, destination, days, budget).style;
    }

    public static TravelModelClassifier.PredictionResult predictWithTflite(Context context, String destination, int days, float budget) {
        TravelModelClassifier classifier = null;
        try {
            classifier = new TravelModelClassifier(context);
            OfflineDataCatalog.Destination dest = OfflineDataCatalog.findDestination(destination);
            float isMountain = dest.isMountain ? 1.0f : 0.0f;
            float isCity = dest.isMountain ? 0.0f : 1.0f;
            float effectiveBudget = budget > 0 ? budget * 200f : days * 20000f;
            return classifier.predictWithConfidence((float) Math.max(1, days), effectiveBudget, isMountain, isCity);
        } catch (Exception e) {
            return new TravelModelClassifier.PredictionResult("Balanced", 84f);
        } finally {
            if (classifier != null) {
                classifier.close();
            }
        }
    }

    public static String getDashboardAiTip(Context context, String destination) {
        TravelModelClassifier.PredictionResult pred = predictWithTflite(context, destination, 5, 850f);
        return "TFLite AI recommends " + pred.formattedSummary() + " for " + destination + ". Tap to build an offline plan.";
    }

    public static List<String> getAiPackingSuggestions(Context context, String destination, int days) {
        TravelModelClassifier.PredictionResult pred = predictWithTflite(context, destination, days, 850f);
        OfflineDataCatalog.Destination dest = OfflineDataCatalog.findDestination(destination);
        List<String> items = new ArrayList<>();
        items.add("Passport, ID & Offline Boarding Pass");
        items.add("Power Bank & Universal Travel Adapter");
        items.add("First-Aid Kit & Personal Medicines");
        if (dest.isMountain || pred.style.toLowerCase(Locale.getDefault()).contains("adventure")) {
            items.add("Thermal Layers & Windproof Jacket");
            items.add("Sturdy Hiking Shoes & Trekking Socks");
            items.add("Offline Trail Flashlight & Water Bottle");
        } else if (pred.style.toLowerCase(Locale.getDefault()).contains("relax")) {
            items.add("Comfortable Resort Wear & Sunglasses");
            items.add("Travel Pillow & Offline E-Book/Playlist");
        } else {
            items.add("Comfortable Walking Sneakers");
            items.add("Light Daypack & Reusable Bottle");
            items.add("Offline City Transit Card / Cash");
        }
        return items;
    }

    public static String getBudgetInsight(double totalBudget, double travel, double food, double others) {
        double spent = travel + food + others;
        if (spent <= 0) {
            return "AI Insight: Add your first expense to track Travel, Food, and Other spending offline.";
        }
        String topCategory = "Travel";
        double max = travel;
        if (food > max) {
            max = food;
            topCategory = "Food";
        }
        if (others > max) {
            topCategory = "Others";
        }
        if (totalBudget > 0 && spent > totalBudget) {
            return String.format(Locale.getDefault(),
                    "AI Alert: Over budget by $%.0f. Highest spend is in %s — try Budget Hotels or walking tours.",
                    (spent - totalBudget), topCategory);
        }
        return String.format(Locale.getDefault(),
                "AI Insight: Total spent $%.0f. Top category: %s. Spending pace looks healthy!",
                spent, topCategory);
    }

    public static String answerUserQuery(String userMessage) {
        if (TextUtils.isEmpty(userMessage)) {
            return "Ask me about destinations, offline mode, packing, hotels, or budget tips!";
        }
        String q = userMessage.toLowerCase(Locale.getDefault());
        if (q.contains("offline") || q.contains("internet") || q.contains("firebase")) {
            return "This app uses on-device TensorFlow Lite AI and Firebase Firestore Offline Persistence. Everything saves locally on your mobile and syncs automatically when you reconnect.";
        }
        if (q.contains("paris") || q.contains("eiffel")) {
            return "Paris Tip: Visit Eiffel Tower at sunrise, spend Day 2 at Louvre Museum, and book Paris Luxury Hotel or City Stay Hotel offline in the Hotels tab.";
        }
        if (q.contains("hunza") || q.contains("skardu") || q.contains("pakistan") || q.contains("swat")) {
            return "Northern Pakistan Tip: Best season is April–October. Pack warm layers, keep cash handy, and use our AI Trip Planner with Adventure or Nature chips!";
        }
        if (q.contains("budget") || q.contains("cheap") || q.contains("money") || q.contains("expense")) {
            return "Budget Tip: Use the Expense Tracker donut chart to keep Travel under 50%, select 'Budget' hotels, and pick the Adventure/Budget style in AI Planner.";
        }
        if (q.contains("hotel") || q.contains("flight") || q.contains("book")) {
            return "You can browse Top Rated, Budget, and Luxury hotels or compare Air France & Emirates flights directly offline, then manage passes in My Bookings.";
        }
        if (q.contains("pack") || q.contains("luggage")) {
            return "Packing Tip: Open Packing List and tap 'AI Suggest' to auto-generate items for your destination and travel style offline.";
        }
        return "Offline AI Assistant: I can help with Paris, Dubai, Turkey, Tokyo, Hunza, Skardu, budgets, hotels, flights, and offline Firebase sync. Try asking about a destination!";
    }
}
