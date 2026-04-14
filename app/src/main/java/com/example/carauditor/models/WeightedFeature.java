package com.example.carauditor.models;

public class WeightedFeature {
    private String name;
    private int weight; // 1 - Низкий, 2 - Средний, 3 - Высокий

    public WeightedFeature(String name, int weight) {
        this.name = name;
        this.weight = weight;
    }

    public String getName() { return name; }
    public int getWeight() { return weight; }

    public String getWeightLabel() {
        switch (weight) {
            case 3: return "Высокая";
            case 2: return "Средняя";
            default: return "Низкая";
        }
    }

    @Override
    public String toString() {
        return name + ":" + weight;
    }

    public static WeightedFeature fromString(String str) {
        String[] parts = str.split(":");
        if (parts.length == 2) {
            return new WeightedFeature(parts[0], Integer.parseInt(parts[1]));
        }
        return new WeightedFeature(str, 1);
    }
}
