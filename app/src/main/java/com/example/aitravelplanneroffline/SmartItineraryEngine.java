package com.example.aitravelplanneroffline;

import android.text.TextUtils;

import java.util.Locale;

public class SmartItineraryEngine {

    public static String generateOfflinePlan(String destination, int days, String style, double budget) {
        String dest = TextUtils.isEmpty(destination) ? "Your Destination" : destination.trim();
        int totalDays = Math.max(1, days);
        String travelStyle = TextUtils.isEmpty(style) ? "Balanced" : style.trim();

        double perDayBudget = budget > 0 ? (budget / totalDays) : 0;

        StringBuilder plan = new StringBuilder();
        plan.append("AI Predicted Travel Style: ").append(travelStyle).append("\n");
        plan.append("Destination: ").append(dest).append(" | Duration: ").append(totalDays).append(" Day(s)\n");
        if (budget > 0) {
            plan.append(String.format(Locale.getDefault(),
                    "Budget: %.2f (~%.2f / day)\n", budget, perDayBudget));
        }
        plan.append("--------------------------------------------------\n");

        for (int day = 1; day <= totalDays; day++) {
            plan.append("\nDay ").append(day).append(":\n");
            if (day == 1) {
                plan.append("• Morning: Arrive in ").append(dest)
                        .append(", check in, and keep offline maps/notes handy.\n");
                plan.append("• Afternoon: Explore central area & local food (")
                        .append(travelStyle).append(" style).\n");
                plan.append("• Evening: Light walk, dinner, and plan next day's expenses.\n");
            } else if (day == totalDays) {
                plan.append("• Morning: Breakfast, check packing list, and pick small keepsakes.\n");
                plan.append("• Afternoon: Wrap up remaining spots in ").append(dest)
                        .append(" and review spending.\n");
                plan.append("• Evening: Safe return journey & save trip summary offline.\n");
            } else {
                plan.append("• Morning: Visit main spots in ").append(dest)
                        .append(" while weather is fresh.\n");
                plan.append("• Afternoon: Meal break + ").append(styleActivity(travelStyle, dest)).append("\n");
                plan.append("• Evening: Scenic viewpoint or relaxed evening rest.\n");
            }
        }

        plan.append("\nOffline AI Tips:\n");
        plan.append("• Track every expense in Budget Tracker and tick items in Packing List.\n");
        return plan.toString();
    }

    private static String styleActivity(String style, String dest) {
        String lower = style.toLowerCase(Locale.getDefault());
        if (lower.contains("budget")) {
            return "budget-friendly local eateries, walking routes, and free viewpoints in " + dest + ".";
        } else if (lower.contains("adventure")) {
            return "outdoor trail, hike, or active sightseeing around " + dest + ".";
        } else if (lower.contains("relax")) {
            return "calm cafe stop, scenic rest, and slow-paced exploration in " + dest + ".";
        }
        return "key attractions and local culture spots in " + dest + ".";
    }
}