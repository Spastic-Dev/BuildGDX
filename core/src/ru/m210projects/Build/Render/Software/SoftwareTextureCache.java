package ru.m210projects.Build.Render.Software;

import ru.m210projects.Build.Types.collections.DynamicArray;
import ru.m210projects.Build.filehandle.art.ArtEntry;

public class SoftwareTextureCache extends DynamicArray<byte[]> {

    public SoftwareTextureCache(int capacity) {
        super(capacity, byte[].class, false);
    }

    public boolean isLoaded(ArtEntry pic) {
        return get(pic.getNum()) != null;
    }

    public byte[] getBytes(ArtEntry pic) {
        final int tilenum = pic.getNum();
        byte[] buffer = get(tilenum);
        if (buffer == null) {
            buffer = pic.getBytes();
            set(tilenum, buffer);
        }
        return buffer;
    }
}
