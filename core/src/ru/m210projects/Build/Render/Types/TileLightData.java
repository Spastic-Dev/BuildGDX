package ru.m210projects.Build.Render.Types;

public class TileLightData extends LightData {

    private int tile;
    private int type;
    private float ox, oy, oz;
    private Boolean st;

    public TileLightData(int tile, int type,
                         float radius, float intensity,
                         int r, int g, int b,
                         float ox, float oy, float oz,
                         Boolean st) {
        super(r / 255.0f, g / 255.0f, b / 255.0f, intensity, radius);
        this.tile = tile;
        this.type = type;
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        this.st = st;
    }

    public int getTile() {
        return tile;
    }

    public int getType() {
        return type;
    }

    public float getOx() {
        return ox;
    }

    public float getOy() {
        return oy;
    }

    public float getOz() {
        return oz;
    }

    public Boolean isStatic() {
        return st;
    }
}
