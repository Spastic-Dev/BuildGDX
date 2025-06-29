// This file is part of BuildGDX.
// Copyright (C) 2023-2024 Alexander Makarov-[M210] (m210-2007@mail.ru)
//
// BuildGDX is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// BuildGDX is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with BuildGDX.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.osd;

import ru.m210projects.Build.Render.Types.Color;
import ru.m210projects.Build.Types.DefaultFastColorLookup;
import ru.m210projects.Build.Types.FastColorLookup;
import ru.m210projects.Build.Types.Palette;

public enum OsdColor {

    DEFAULT("",  new Color(255, 255, 255)),
    RESET("\u001B[0m", DEFAULT.color),
    RED("\u001B[91m", new Color(255, 0, 0)),
    BLUE("\u001B[94m", new Color(0, 0, 255)),
    GREEN("\u001B[92m", new Color(0, 255, 0)),
    YELLOW("\u001B[93m", new Color(255, 255, 0)),
    BROWN("\u001B[33m", new Color(128, 64, 0)),
    WHITE("\u001B[97m", new Color(255, 255, 255)),
    PURPLE("\u001B[95m", new Color(255, 0, 255)),
    CYAN("\u001B[96m", new Color(0, 255, 255)),
    GREY("\u001B[90m", new Color(64, 64, 64));

    private int pal;
    private final String ansi;

    final Color color;
    int colorIndex; // color index for bitmap rendering

    OsdColor(String ansi, Color color) {
        this.ansi = ansi;
        this.pal = -1;
        this.color = color;
    }

    public static OsdColor findColor(int pal) {
        OsdColor[] values = OsdColor.values();
        for(OsdColor color : values) {
            if(color.pal == pal) {
                return color;
            }
        }
        return OsdColor.DEFAULT;
    }

    public int getColorIndex() {
        return colorIndex;
    }

    public int getPal() {
        return pal;
    }

    public void setPal(int pal) {
        this.pal = pal;
    }

    public static void invalidate(Palette palette) {
        FastColorLookup fastColorLookup = new DefaultFastColorLookup(palette, 30, 59, 11);
        for (OsdColor color : OsdColor.values()) {
            Color c = color.color;
            color.colorIndex = fastColorLookup.getClosestColorIndex(c.r >> 2, c.g >> 2, c.b >> 2) & 0xFF;
        }
    }

    @Override
    public String toString() {
        return ansi;
    }

}
