package com.aspman.rentalclub.util;

import com.google.gson.*;

import com.aspman.rentalclub.model.Desktop;
import com.aspman.rentalclub.model.Item;
import com.aspman.rentalclub.model.Laptop;

import java.lang.reflect.Type;

public class ItemTypeAdapter implements JsonSerializer<Item>, JsonDeserializer<Item> {

    @Override
    public JsonElement serialize(Item item, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject jsonObject = new JsonObject();

        if (item instanceof Desktop) {
            jsonObject.addProperty("type", "Desktop");
        } else if (item instanceof Laptop) {
            jsonObject.addProperty("type", "Laptop");
        }

        JsonElement itemElement = context.serialize(item, item.getClass());

        for (var entry : itemElement.getAsJsonObject().entrySet()) {
            jsonObject.add(entry.getKey(), entry.getValue());
        }

        return jsonObject;
    }

    @Override
    public Item deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        String type = jsonObject.get("type").getAsString();

        if (type.equals("Desktop")) {
            return context.deserialize(jsonObject, Desktop.class);
        } else if (type.equals("Laptop")) {
            return context.deserialize(jsonObject, Laptop.class);
        } else {
            throw new JsonParseException("Unknown item type: " + type);
        }
    }
}
