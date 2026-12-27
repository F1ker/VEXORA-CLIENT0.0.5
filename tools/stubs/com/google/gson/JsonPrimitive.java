package com.google.gson;
public class JsonPrimitive extends JsonElement {
    final Object raw;
    public JsonPrimitive(Boolean v) { raw = v; }
    public JsonPrimitive(Number v) { raw = v; }
    public JsonPrimitive(String v) { raw = v; }
    public boolean isBoolean() { return raw instanceof Boolean; }
}
