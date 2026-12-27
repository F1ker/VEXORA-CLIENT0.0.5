package com.google.gson;
public class JsonArray extends JsonElement implements Iterable<JsonElement> {
    private final java.util.List<JsonElement> list = new java.util.ArrayList<>();
    public void add(String s) { list.add(new JsonPrimitive(s)); }
    public java.util.Iterator<JsonElement> iterator() { return list.iterator(); }
}
