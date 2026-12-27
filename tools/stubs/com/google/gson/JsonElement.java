package com.google.gson;
public class JsonElement {
    public JsonPrimitive getAsJsonPrimitive() { return (JsonPrimitive) this; }
    public JsonArray getAsJsonArray() { return (JsonArray) this; }
    public boolean getAsBoolean() { return (Boolean) getAsJsonPrimitive().raw; }
    public double getAsDouble() { return ((Number) getAsJsonPrimitive().raw).doubleValue(); }
    public int getAsInt() { return ((Number) getAsJsonPrimitive().raw).intValue(); }
    public String getAsString() { return String.valueOf(getAsJsonPrimitive().raw); }
}
