package com.example.carauditor.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель профиля пользователя для персонализации подбора авто.
 */
public class UserProfile {
    private String userName;
    private List<String> preferredFeatures = new ArrayList<>();

    public UserProfile(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public List<String> getPreferredFeatures() {
        return preferredFeatures;
    }

    public void setPreferredFeatures(List<String> preferredFeatures) {
        this.preferredFeatures = preferredFeatures;
    }

    /**
     * Рассчитывает процент соответствия автомобиля предпочтениям пользователя
     */
    public int calculateMatchPercentage(List<String> carFeatures) {
        if (preferredFeatures.isEmpty()) return 0;
        
        int matches = 0;
        for (String pref : preferredFeatures) {
            if (carFeatures.contains(pref)) {
                matches++;
            }
        }
        
        return (int) ((double) matches / preferredFeatures.size() * 100);
    }
}
