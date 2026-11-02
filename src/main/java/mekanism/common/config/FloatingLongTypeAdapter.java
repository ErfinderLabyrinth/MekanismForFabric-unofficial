package mekanism.common.config;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import mekanism.api.math.FloatingLong;

import java.io.IOException;

public class FloatingLongTypeAdapter extends TypeAdapter<FloatingLong> {
    @Override
    public FloatingLong read(JsonReader in) throws IOException {
        return FloatingLong.parseFloatingLong(in.nextString(), true);
    }

    @Override
    public void write(JsonWriter out, FloatingLong value) throws IOException {
        out.value(value.toString());
    }
}
