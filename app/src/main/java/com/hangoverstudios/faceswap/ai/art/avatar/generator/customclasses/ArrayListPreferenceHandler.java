package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

/**
 * A utility class for managing String ArrayList storage and retrieval using SharedPreferences.
 */
public class ArrayListPreferenceHandler {

    // Constants for SharedPreferences file name and key
    private static final String PREFS_NAME = "_new_arraylist_prefs";
    private static final String KEY_STRING_LIST = "_new_string_arraylist";

    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    /**
     * Constructor to initialize SharedPreferences and Gson instances.
     *
     * @param context The application context.
     * @throws IllegalArgumentException if the provided context is null.
     */
    public ArrayListPreferenceHandler(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson(); // Initialize Gson instance
    }

    /**
     * Save a String ArrayList to SharedPreferences.
     *
     * @param list The ArrayList<String> to be saved. If null, the method does nothing.
     */
    public void saveStringArrayList(ArrayList<String> list) {
        if (list == null) {
            // Log a warning instead of crashing
            System.out.println("saveStringArrayList: Provided list is null, nothing to save.");
            return;
        }
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String json = gson.toJson(list); // Convert ArrayList to JSON string
            editor.putString(KEY_STRING_LIST, json);
            editor.apply();
        } catch (Exception e) {
            // Log the exception to prevent app crash
            e.printStackTrace();
        }
    }

    /**
     * Retrieve a String ArrayList from SharedPreferences.
     *
     * @return The saved ArrayList<String>. Returns an empty list if no data is found or an error occurs.
     */
    public ArrayList<String> getStringArrayList() {
        try {
            String json = sharedPreferences.getString(KEY_STRING_LIST, null);
            if (json != null) {
                Type type = new TypeToken<ArrayList<String>>() {
                }.getType(); // Define type
                Log.e("finalArrayAfterPurchase", "in getStringArrayList: "+  gson.fromJson(json, type));
                return gson.fromJson(json, type); // Convert JSON string back to ArrayList
            }
        } catch (Exception e) {
            // Log the exception and return an empty list
            e.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list if no data is found or error occurs
    }

    /**
     * Clear the saved String ArrayList from SharedPreferences.
     */
    public void clearStringArrayList() {
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove(KEY_STRING_LIST); // Remove specific key
            editor.apply();
        } catch (Exception e) {
            // Log the exception to prevent app crash
            e.printStackTrace();
        }
    }

    /**
     * Check if the String ArrayList exists in SharedPreferences.
     *
     * @return true if the key exists, false otherwise.
     */
    public boolean hasStringArrayList() {
        try {
            return sharedPreferences.contains(KEY_STRING_LIST);
        } catch (Exception e) {
            // Log the exception and return false
            e.printStackTrace();
        }
        return false;
    }
}
