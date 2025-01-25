// This file is part of BuildGDX.
// Copyright (C) 2017-2021  Alexander Makarov-[M210] (m210-2007@mail.ru)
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

package ru.m210projects.Build.Render.TextureHandle;

import ru.m210projects.Build.Render.TexFilter;
import ru.m210projects.Build.Render.TextureHandle.TileData.PixelFormat;
import ru.m210projects.Build.Types.collections.DynamicArray;

public class GLTileArray extends DynamicArray<GLTile> {

	public GLTileArray(int size) {
		super(size, GLTile.class, false);
	}

	public GLTile get(int picnum, int palnum, boolean clamped, int surfnum) {
		if (picnum < 0) {
			return null;
		}

		checkCapacity(picnum);
		for (GLTile pth = items[picnum]; pth != null && pth.palnum <= palnum; pth = pth.next) {
			if (pth.getPixelFormat() == PixelFormat.Pal8) {
				if (pth.isClamped() == clamped) {
					return pth;
				}
				continue;
			}

			if (pth.palnum == palnum && pth.isClamped() == clamped && pth.skyface == surfnum) {
				return pth;
			}
		}
		return null;
	}

	public void add(GLTile newNode, int dapicnum) {
		if (dapicnum < 0) {
			return;
		}

		checkCapacity(dapicnum);
		int p = newNode.compareTo(items[dapicnum]);
		if (p <= 0) {
			// addFirst
			newNode.next = items[dapicnum];
			items[dapicnum] = newNode;
			lastIndex = Math.max(dapicnum, lastIndex);
		} else {
			GLTile prev = null;
			GLTile pth = items[dapicnum];
			do {
				if (newNode.compareTo(pth) < 0) {
					newNode.next = pth;
					if (prev != null) {
						prev.next = newNode;
					}
					return;
				}

				prev = pth;
				pth = pth.next;
			} while (pth != null);

			// addLast
			prev.next = newNode;
		}
	}

	public void dispose() {
		for (int i = items.length - 1; i >= 0; i--) {
			dispose(i);
		}
		clear();
	}

	public void dispose(int tilenum) {
		if (tilenum < 0) {
			return;
		}

		checkCapacity(tilenum);
		for (GLTile pth = items[tilenum]; pth != null;) {
			GLTile next = pth.next;
			pth.delete();
			pth = next;
		}
		items[tilenum] = null;
	}

	public void setFilter(TexFilter texFilter) {
		for (int i = items.length - 1; i >= 0; i--) {
			setFilter(i, texFilter);
		}
	}

	public void setFilter(int tilenum, TexFilter texFilter) {
		if (tilenum < 0) {
			return;
		}

		checkCapacity(tilenum);
		for (GLTile pth = items[tilenum]; pth != null;) {
			GLTile next = pth.next;

			pth.bind();
			pth.setupTextureFilter(texFilter);
			if (texFilter != TexFilter.NONE) {
				pth.setInvalidated(true);
			}
			pth = next;
		}
	}

	public void invalidateall() {
		for (int j = items.length - 1; j >= 0; j--) {
			invalidate(j);
		}
	}

	public void invalidate(int tilenum) {
		if (tilenum < 0) {
			return;
		}

		checkCapacity(tilenum);
		for (GLTile pth = items[tilenum]; pth != null;) {
			GLTile next = pth.next;

			if (pth.hicr == null && pth.getPixelFormat() != PixelFormat.Pal8) {
				pth.setInvalidated(true);
			}
			pth = next;
		}
	}
}
