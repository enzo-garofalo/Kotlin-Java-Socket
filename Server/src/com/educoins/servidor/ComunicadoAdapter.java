package com.educoins.servidor;

import com.google.gson.*;
import java.lang.reflect.Type;

class ComunicadoAdapter implements JsonDeserializer<Comunicado> {
    @Override
    public Comunicado deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) 
            throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();
        
        if (jsonObject.has("type")) {
            String type = jsonObject.get("type").getAsString();
            
            switch (type) {
                case "PedidoDeOperacao":
                    return context.deserialize(json, PedidoDeOperacao.class);
                case "PedidoDeResultado":
                    return context.deserialize(json, PedidoDeResultado.class);
                case "Resultado":
                    return context.deserialize(json, Resultado.class);
                case "PedidoParaSair":
                    return context.deserialize(json, PedidoParaSair.class);
            }
        }
        
        throw new JsonParseException("Tipo de Comunicado desconhecido: " + json);
    }
}