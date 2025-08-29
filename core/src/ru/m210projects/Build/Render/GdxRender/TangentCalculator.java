// "Build Engine & Tools" Copyright (c) 1993-1997 Ken Silverman
// Ken Silverman's official web site: "http://www.advsys.net/ken"
// See the included license file "BUILDLIC.TXT" for license info.
//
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

package ru.m210projects.Build.Render.GdxRender;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

public class TangentCalculator extends Vector3 {
    public final Vector3 binormal = new Vector3();

    private final Vector3 edge1 = new Vector3();
    private final Vector3 edge2 = new Vector3();
    private final Vector2 delta1 = new Vector2();
    private final Vector2 delta2 = new Vector2();
    private final Vector3 temp = new Vector3();
    private final Vector3[] pos = { new Vector3(), new Vector3(), new Vector3() };
    private final Vector2[] uv = { new Vector2(), new Vector2(), new Vector2() };
    private final Vector3 normal = new Vector3();

    private int positionsCount = 0;
    private int uvsCount = 0;

    public void addPos(float x, float y, float z) {
        if (positionsCount < 3) {
            pos[positionsCount].set(x, y, z);
            positionsCount++;
        }
    }

    public void addUV(float u, float v) {
        if (uvsCount < 3) {
            uv[uvsCount].set(u, v);
            uvsCount++;
        }
    }

    public void setNormal(float x, float y, float z) {
        normal.set(x, y, z);
    }

    public void reset() {
        positionsCount = 0;
        uvsCount = 0;
    }

    public void compute() {
        edge1.set(pos[1]).sub(pos[0]);
        edge2.set(pos[2]).sub(pos[0]);
        delta1.set(uv[1]).sub(uv[0]);
        delta2.set(uv[2]).sub(uv[0]);

        float div = delta1.x * delta2.y - delta2.x * delta1.y;
        if (div == 0.0f)
            return; // zero division guard

        // Tangent
        temp.set(edge2).scl(delta1.y);
        this.set(edge1).scl(delta2.y).sub(temp).scl(1.0f / div).nor();

        // Bitangent
        temp.set(edge1).scl(delta2.x);
        binormal.set(edge2).scl(delta1.x).sub(temp).scl(1.0f / div).nor();
    }
}
