package com.example.aitravelplanneroffline;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.google.firebase.firestore.Source;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unified Offline-First Firebase Manager.
 * Works 100% offline using Firestore persistent local disk cache + SharedPreferences mirror,
 * and queues writes automatically to sync with Firebase Cloud whenever internet becomes available.
 */
public class OfflineFirebaseManager {

    private static final String PREFS_NAME = "TravelPlannerPrefs";
    private static final String KEY_SAVED_TRIPS = "saved_trips_list";
    private static final String KEY_BOOKINGS = "bookings_list";
    private static final String KEY_EXPENSES = "expenses_list";
    private static final String KEY_JOURNAL = "journal_entries_list";
    private static final String KEY_NOTIFICATIONS = "notifications_list";
    private static final String KEY_RECENT_SEARCHES = "recent_searches_list";
    private static final String KEY_SAVED_PLACES = "saved_places_list";
    private static final String KEY_PACKING_LIST = "packing_list";

    private static volatile OfflineFirebaseManager instance;
    private final Context appContext;
    private final SharedPreferences prefs;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private boolean initialized = false;

    private OfflineFirebaseManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static OfflineFirebaseManager getInstance(Context context) {
        if (instance == null) {
            synchronized (OfflineFirebaseManager.class) {
                if (instance == null) {
                    instance = new OfflineFirebaseManager(context);
                }
            }
        }
        return instance;
    }

    public synchronized void init() {
        if (initialized) return;
        initialized = true;
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext);
            }
            firestore = FirebaseFirestore.getInstance();
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                            PersistentCacheSettings.newBuilder()
                                    .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                                    .build()
                    )
                    .build();
            firestore.setFirestoreSettings(settings);

            auth = FirebaseAuth.getInstance();
            if (auth.getCurrentUser() == null) {
                auth.signInAnonymously();
            }
            warmCacheFromFirestore();
        } catch (Exception ignored) {
        }
    }

    /**
     * Reads from Firestore local persistent cache (works 100% offline) and keeps mirror up-to-date.
     */
    public void warmCacheFromFirestore() {
        if (firestore == null) return;
        String uid = getActiveUserId();
        try {
            firestore.collection("trips")
                    .whereEqualTo("userId", uid)
                    .get(Source.CACHE)
                    .addOnSuccessListener(snapshots -> {
                        if (snapshots != null && !snapshots.isEmpty() && readJsonArray(KEY_SAVED_TRIPS).length() == 0) {
                            JSONArray arr = new JSONArray();
                            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                                JSONObject obj = new JSONObject();
                                try {
                                    obj.put("title", doc.getString("title"));
                                    obj.put("content", doc.getString("content"));
                                    obj.put("destination", doc.getString("destination"));
                                    Long d = doc.getLong("days");
                                    obj.put("days", d != null ? d.intValue() : 3);
                                    obj.put("style", doc.getString("style"));
                                    Long s = doc.getLong("savedAt");
                                    obj.put("savedAt", s != null ? s : System.currentTimeMillis());
                                    arr.put(obj);
                                } catch (JSONException ignored) { }
                            }
                            if (arr.length() > 0) {
                                prefs.edit().putString(KEY_SAVED_TRIPS, arr.toString()).apply();
                            }
                        }
                    });
        } catch (Exception ignored) { }
    }

    public String getFirebaseStatusLabel() {
        boolean isFirestoreReady = (firestore != null);
        boolean hasFirebaseUser = (auth != null && auth.getCurrentUser() != null);
        if (isFirestoreReady && hasFirebaseUser) {
            return "Firebase Offline Cache + TFLite AI Active";
        } else if (isFirestoreReady) {
            return "Firestore Offline Cache + TFLite AI Ready";
        }
        return "Local Offline Storage + TFLite AI Active";
    }

    public String getActiveUserId() {
        if (auth != null && auth.getCurrentUser() != null) {
            return auth.getCurrentUser().getUid();
        }
        String localId = prefs.getString("local_uid", "");
        if (TextUtils.isEmpty(localId)) {
            localId = "offline_user_" + System.currentTimeMillis();
            prefs.edit().putString("local_uid", localId).apply();
        }
        return localId;
    }

    public String getUserName() {
        String name = prefs.getString("user_name", "");
        return TextUtils.isEmpty(name) ? "Traveler" : name;
    }

    public String getUserEmail() {
        return prefs.getString("user_email", "");
    }

    // --- Hybrid Offline-First Authentication ---

    public void registerUserOfflineFirst(String name, String email, String password) {
        prefs.edit()
                .putString("user_name", name)
                .putString("user_email", email)
                .putString("user_password_" + email.toLowerCase(), password)
                .putBoolean("is_logged_in", true)
                .apply();

        addNotification("Welcome " + name + "!", "Your offline AI travel profile is ready.", "Just now", "welcome");

        Map<String, Object> profile = new HashMap<>();
        profile.put("name", name);
        profile.put("email", email);
        profile.put("uid", getActiveUserId());
        profile.put("updatedAt", System.currentTimeMillis());
        syncDocument("users", getActiveUserId(), profile);

        if (auth != null) {
            try {
                auth.createUserWithEmailAndPassword(email, password)
                        .addOnFailureListener(e -> { /* Offline fallback already saved */ });
            } catch (Exception ignored) { }
        }
    }

    public boolean loginUserOfflineFirst(String email, String password) {
        String savedPass = prefs.getString("user_password_" + email.toLowerCase(), "");
        if (!TextUtils.isEmpty(savedPass) && !savedPass.equals(password)) {
            return false;
        }
        String existingName = prefs.getString("user_name", "");
        if (TextUtils.isEmpty(existingName)) {
            int at = email.indexOf('@');
            String derived = at > 0 ? email.substring(0, at) : "Traveler";
            if (!derived.isEmpty()) {
                derived = derived.substring(0, 1).toUpperCase() + derived.substring(1);
            }
            prefs.edit().putString("user_name", derived).apply();
        }
        prefs.edit()
                .putString("user_email", email)
                .putBoolean("is_logged_in", true)
                .apply();

        if (auth != null) {
            try {
                auth.signInWithEmailAndPassword(email, password)
                        .addOnFailureListener(e -> { /* Offline mode continues smoothly */ });
            } catch (Exception ignored) { }
        }
        return true;
    }

    public void loginWithGoogleOffline(String displayName, String email) {
        prefs.edit()
                .putString("user_name", displayName)
                .putString("user_email", email)
                .putBoolean("is_logged_in", true)
                .apply();

        Map<String, Object> profile = new HashMap<>();
        profile.put("name", displayName);
        profile.put("email", email);
        profile.put("provider", "google_offline");
        profile.put("updatedAt", System.currentTimeMillis());
        syncDocument("users", getActiveUserId(), profile);
    }

    public void logoutUser() {
        prefs.edit().putBoolean("is_logged_in", false).apply();
        if (auth != null) {
            try {
                auth.signOut();
            } catch (Exception ignored) { }
        }
    }

    public void recordPasswordReset(String email, String otpCode) {
        prefs.edit()
                .putString("pending_reset_email", email)
                .putString("pending_otp_code", otpCode)
                .apply();

        Map<String, Object> resetDoc = new HashMap<>();
        resetDoc.put("email", email);
        resetDoc.put("requestedAt", System.currentTimeMillis());
        syncCollection("password_resets", resetDoc);

        if (auth != null) {
            try {
                auth.sendPasswordResetEmail(email)
                        .addOnFailureListener(e -> { /* Offline OTP fallback active */ });
            } catch (Exception ignored) { }
        }
    }

    // --- Trips (Offline Firestore + Local JSON) ---

    public void saveTrip(String title, String content, String destination, int days, String style) {
        JSONArray array = readJsonArray(KEY_SAVED_TRIPS);
        JSONArray updated = new JSONArray();
        long now = System.currentTimeMillis();

        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject existing = array.optJSONObject(i);
                if (existing != null && !title.equals(existing.optString("title"))) {
                    updated.put(existing);
                }
            }
            JSONObject tripObj = new JSONObject();
            tripObj.put("title", title);
            tripObj.put("content", content);
            tripObj.put("destination", destination);
            tripObj.put("days", days);
            tripObj.put("style", style);
            tripObj.put("savedAt", now);
            updated.put(tripObj);
            prefs.edit().putString(KEY_SAVED_TRIPS, updated.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("userEmail", getUserEmail());
        map.put("title", title);
        map.put("content", content);
        map.put("destination", destination);
        map.put("days", days);
        map.put("style", style);
        map.put("savedAt", now);
        syncCollection("trips", map);

        addNotification("Trip Saved: " + destination, days + "-day " + style + " itinerary cached offline.", "Just now", "trip");
    }

    public void updateTripAt(int index, String updatedTitle, String updatedContent) {
        JSONArray array = readJsonArray(KEY_SAVED_TRIPS);
        if (index < 0 || index >= array.length()) return;
        try {
            JSONObject obj = array.optJSONObject(index);
            if (obj == null) obj = new JSONObject();
            obj.put("title", updatedTitle);
            obj.put("content", updatedContent);
            obj.put("savedAt", System.currentTimeMillis());
            array.put(index, obj);
            prefs.edit().putString(KEY_SAVED_TRIPS, array.toString()).commit();

            Map<String, Object> map = new HashMap<>();
            map.put("userId", getActiveUserId());
            map.put("title", updatedTitle);
            map.put("content", updatedContent);
            map.put("updatedAt", System.currentTimeMillis());
            syncCollection("trips_updates", map);
        } catch (JSONException ignored) { }
    }

    public void deleteTripAt(int index) {
        JSONArray array = readJsonArray(KEY_SAVED_TRIPS);
        if (index < 0 || index >= array.length()) return;
        JSONArray updated = new JSONArray();
        String deletedTitle = "";
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (i == index && obj != null) {
                deletedTitle = obj.optString("title", "");
            } else if (obj != null) {
                updated.put(obj);
            }
        }
        prefs.edit().putString(KEY_SAVED_TRIPS, updated.toString()).commit();
        if (!TextUtils.isEmpty(deletedTitle)) {
            Map<String, Object> log = new HashMap<>();
            log.put("userId", getActiveUserId());
            log.put("deletedTitle", deletedTitle);
            log.put("deletedAt", System.currentTimeMillis());
            syncCollection("trips_deletions", log);
        }
    }

    public JSONArray getSavedTrips() {
        return readJsonArray(KEY_SAVED_TRIPS);
    }

    // --- Saved Places ---

    public void savePlace(String name, String region, String bestTime, String highlights, String tips) {
        JSONArray array = readJsonArray(KEY_SAVED_PLACES);
        JSONArray updated = new JSONArray();
        long now = System.currentTimeMillis();
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject existing = array.optJSONObject(i);
                if (existing != null && !name.equals(existing.optString("name"))) {
                    updated.put(existing);
                }
            }
            JSONObject obj = new JSONObject();
            obj.put("name", name);
            obj.put("region", region);
            obj.put("best_time", bestTime);
            obj.put("highlights", highlights);
            obj.put("tips", tips);
            obj.put("savedAt", now);
            updated.put(obj);
            prefs.edit().putString(KEY_SAVED_PLACES, updated.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("name", name);
        map.put("region", region);
        map.put("bestTime", bestTime);
        map.put("savedAt", now);
        syncCollection("saved_places", map);
    }

    public JSONArray getSavedPlaces() {
        return readJsonArray(KEY_SAVED_PLACES);
    }

    public void clearSavedPlaces() {
        prefs.edit().putString(KEY_SAVED_PLACES, "[]").commit();
    }

    // --- Packing List ---

    public JSONArray getPackingItems() {
        return readJsonArray(KEY_PACKING_LIST);
    }

    public void savePackingItems(JSONArray array) {
        prefs.edit().putString(KEY_PACKING_LIST, array.toString()).commit();
        Map<String, Object> doc = new HashMap<>();
        doc.put("userId", getActiveUserId());
        doc.put("itemsJson", array.toString());
        doc.put("updatedAt", System.currentTimeMillis());
        syncDocument("packing_lists", getActiveUserId(), doc);
    }

    // --- Bookings (Trips / Hotels / Flights) ---

    public void ensureDefaultBookingIfEmpty() {
        JSONArray arr = readJsonArray(KEY_BOOKINGS);
        if (arr.length() == 0) {
            addBooking("Paris Trip", "Paris, France", "16 Dec - 22 Dec 2025",
                    "Upcoming", "Air France • AF 218", "Paris Luxury Hotel", "$1,290", false);
        }
    }

    public void addBooking(String title, String destination, String dateRange, String status,
                           String flightInfo, String hotelInfo, String price, boolean notify) {
        JSONArray arr = readJsonArray(KEY_BOOKINGS);
        long now = System.currentTimeMillis();
        try {
            JSONObject obj = new JSONObject();
            obj.put("id", "bk_" + now);
            obj.put("title", title);
            obj.put("destination", destination);
            obj.put("dateRange", dateRange);
            obj.put("status", status);
            obj.put("flightInfo", flightInfo);
            obj.put("hotelInfo", hotelInfo);
            obj.put("price", price);
            obj.put("createdAt", now);
            arr.put(obj);
            prefs.edit().putString(KEY_BOOKINGS, arr.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("title", title);
        map.put("destination", destination);
        map.put("dateRange", dateRange);
        map.put("status", status);
        map.put("flightInfo", flightInfo);
        map.put("hotelInfo", hotelInfo);
        map.put("price", price);
        map.put("createdAt", now);
        syncCollection("bookings", map);

        if (notify) {
            addNotification("Booking Confirmed!", "Your " + title + " (" + dateRange + ") is confirmed!", "Just now", "booking");
        }
    }

    public List<JSONObject> getBookingsByStatus(String statusFilter) {
        ensureDefaultBookingIfEmpty();
        JSONArray arr = readJsonArray(KEY_BOOKINGS);
        List<JSONObject> list = new ArrayList<>();
        for (int i = arr.length() - 1; i >= 0; i--) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj != null) {
                String st = obj.optString("status", "Upcoming");
                if (TextUtils.isEmpty(statusFilter) || statusFilter.equalsIgnoreCase(st)) {
                    list.add(obj);
                }
            }
        }
        return list;
    }

    public void updateBookingStatus(String bookingId, String newStatus) {
        JSONArray arr = readJsonArray(KEY_BOOKINGS);
        try {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj != null && bookingId.equals(obj.optString("id"))) {
                    obj.put("status", newStatus);
                    break;
                }
            }
            prefs.edit().putString(KEY_BOOKINGS, arr.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("bookingId", bookingId);
        map.put("status", newStatus);
        map.put("updatedAt", System.currentTimeMillis());
        syncCollection("booking_updates", map);
    }

    // --- Expenses ---

    public void addExpense(String title, String category, double amount) {
        JSONArray arr = readJsonArray(KEY_EXPENSES);
        long now = System.currentTimeMillis();
        try {
            JSONObject obj = new JSONObject();
            obj.put("title", title);
            obj.put("category", category);
            obj.put("amount", amount);
            obj.put("createdAt", now);
            arr.put(obj);
            prefs.edit().putString(KEY_EXPENSES, arr.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("title", title);
        map.put("category", category);
        map.put("amount", amount);
        map.put("createdAt", now);
        syncCollection("expenses", map);
    }

    public JSONArray getExpenses() {
        return readJsonArray(KEY_EXPENSES);
    }

    public void seedDefaultExpensesIfEmpty() {
        JSONArray arr = readJsonArray(KEY_EXPENSES);
        if (arr.length() == 0) {
            addExpense("Flight & Transit", "Travel", 450);
            addExpense("Local Dining & Cafe", "Food", 200);
            addExpense("Museums & Souvenirs", "Others", 200);
        }
    }

    // --- Travel Journal ---

    public void addJournalEntry(String title, String experience, String photoPath) {
        JSONArray arr = readJsonArray(KEY_JOURNAL);
        long now = System.currentTimeMillis();
        try {
            JSONObject obj = new JSONObject();
            obj.put("id", "jr_" + now);
            obj.put("title", title);
            obj.put("experience", experience);
            obj.put("photoPath", photoPath == null ? "" : photoPath);
            obj.put("createdAt", now);
            arr.put(obj);
            prefs.edit().putString(KEY_JOURNAL, arr.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("title", title);
        map.put("experience", experience);
        map.put("hasPhoto", !TextUtils.isEmpty(photoPath));
        map.put("createdAt", now);
        syncCollection("journal_entries", map);
    }

    public List<JSONObject> getJournalEntries() {
        JSONArray arr = readJsonArray(KEY_JOURNAL);
        List<JSONObject> list = new ArrayList<>();
        for (int i = arr.length() - 1; i >= 0; i--) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj != null) list.add(obj);
        }
        return list;
    }

    // --- Recent Searches ---

    public void addRecentSearch(String query) {
        if (TextUtils.isEmpty(query)) return;
        String clean = query.trim();
        JSONArray arr = readJsonArray(KEY_RECENT_SEARCHES);
        JSONArray updated = new JSONArray();
        updated.put(clean);
        for (int i = 0; i < arr.length(); i++) {
            String item = arr.optString(i, "");
            if (!TextUtils.isEmpty(item) && !item.equalsIgnoreCase(clean)) {
                updated.put(item);
            }
        }
        prefs.edit().putString(KEY_RECENT_SEARCHES, updated.toString()).commit();
    }

    public List<String> getRecentSearches() {
        JSONArray arr = readJsonArray(KEY_RECENT_SEARCHES);
        if (arr.length() == 0) {
            addRecentSearch("Turkey");
            arr = readJsonArray(KEY_RECENT_SEARCHES);
        }
        List<String> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            String item = arr.optString(i, "");
            if (!TextUtils.isEmpty(item)) list.add(item);
        }
        return list;
    }

    public void clearRecentSearches() {
        prefs.edit().putString(KEY_RECENT_SEARCHES, "[]").commit();
    }

    // --- Notifications ---

    public void ensureDefaultNotifications() {
        JSONArray arr = readJsonArray(KEY_NOTIFICATIONS);
        if (arr.length() == 0) {
            addNotification("Your trip to Paris is confirmed!", "Itinerary and hotel pass cached offline.", "2m ago", "trip");
            addNotification("Flight reminder: Check-in opens", "Air France AF 218 boarding pass ready.", "1h ago", "flight");
            addNotification("Special offer: Get 20% off flights!", "Offline AI found budget deals for your next trip.", "1d ago", "offer");
        }
    }

    public void addNotification(String title, String message, String timeLabel, String type) {
        JSONArray arr = readJsonArray(KEY_NOTIFICATIONS);
        try {
            JSONObject obj = new JSONObject();
            obj.put("title", title);
            obj.put("message", message);
            obj.put("time", timeLabel);
            obj.put("type", type);
            obj.put("createdAt", System.currentTimeMillis());
            arr.put(obj);
            prefs.edit().putString(KEY_NOTIFICATIONS, arr.toString()).commit();
        } catch (JSONException ignored) { }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", getActiveUserId());
        map.put("title", title);
        map.put("message", message);
        map.put("type", type);
        map.put("createdAt", System.currentTimeMillis());
        syncCollection("notifications", map);
    }

    public List<JSONObject> getNotifications() {
        ensureDefaultNotifications();
        JSONArray arr = readJsonArray(KEY_NOTIFICATIONS);
        List<JSONObject> list = new ArrayList<>();
        for (int i = arr.length() - 1; i >= 0; i--) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj != null) list.add(obj);
        }
        return list;
    }

    // --- Generic Offline Firestore Helpers ---

    public void syncCollection(String collection, Map<String, Object> data) {
        if (firestore == null) return;
        try {
            firestore.collection(collection).add(data);
        } catch (Exception ignored) { }
    }

    public void syncDocument(String collection, String docId, Map<String, Object> data) {
        if (firestore == null || TextUtils.isEmpty(docId)) return;
        try {
            firestore.collection(collection).document(docId).set(data);
        } catch (Exception ignored) { }
    }

    private JSONArray readJsonArray(String key) {
        String raw = prefs.getString(key, "[]");
        if (raw.trim().isEmpty()) return new JSONArray();
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }
}
