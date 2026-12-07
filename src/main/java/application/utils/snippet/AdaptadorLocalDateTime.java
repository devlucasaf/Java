package application.utils.snippet;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;
import java.time.LocalDateTime;

public class AdaptadorLocalDateTime implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {

    @Override
    public JsonElement serialize(LocalDateTime data, Type tipo, JsonSerializationContext contexto) {
        return new JsonPrimitive(data.toString());
    }

    @Override
    public LocalDateTime deserialize(JsonElement elemento, Type tipo, JsonDeserializationContext contexto) throws JsonParseException {
        try {
            return LocalDateTime.parse(elemento.getAsString());
        } catch (Exception excecao) {
            throw new JsonParseException("Data e hora inválidas.", excecao);
        }
    }
}
