package be.kdg.konnectandgo.config;

import be.kdg.konnectandgo.domain.EventType;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class EventTypeSerializer extends JsonSerializer<EventType> {
    @Override
    public void serialize(EventType value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeStartObject();
        gen.writeStringField("name", value.name());
        gen.writeStringField("emoji", value.getEmoji());
        gen.writeEndObject();
    }
}
