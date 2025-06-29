//This file is part of BuildGDX.
//Copyright (C) 2017-2018  Alexander Makarov-[M210] (m210-2007@mail.ru)
//
//BuildGDX is free software: you can redistribute it and/or modify
//it under the terms of the GNU General Public License as published by
//the Free Software Foundation, either version 3 of the License, or
//(at your option) any later version.
//
//BuildGDX is distributed in the hope that it will be useful,
//but WITHOUT ANY WARRANTY; without even the implied warranty of
//MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
//GNU General Public License for more details.
//
//You should have received a copy of the GNU General Public License
//along with BuildGDX.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.Pattern.Tools;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;
import ru.m210projects.Build.Types.*;
import ru.m210projects.Build.Types.collections.*;

public class Interpolation {

    public static class ILoc {
		public int x, y, z;
		public short ang;
	}

	protected Array<IData> gInterpolationData = new Array<>(false, 16, IData.class);

	protected IntMap<IWall> gWallMap = new IntMap<>();
	protected IntMap<ISector> gSectorMap = new IntMap<>();
	protected IntMap<ISprite> gSpriteMap = new IntMap<>();
	protected Pool<IWall> gWallPool = new Pool<>(IWall::new);
	protected Pool<ISector> gSectorPool = new Pool<>(ISector::new);
	protected Pool<ISprite> gSpritePool = new Pool<>(ISprite::new);

	// COMMON METHODS

	public void dointerpolations(float smoothratio) {
		smoothratio /= 65536.0f;
		int size = gInterpolationData.size;
		for (int i = 0; i < size; i++) {
			gInterpolationData.get(i).dointerpolation(smoothratio);
		}
	}

	public void clearinterpolations() {
		gInterpolationData.clear();
		gWallMap.clear();
		gSectorMap.clear();
		gSpriteMap.clear();
		gWallPool.reset();
		gSectorPool.reset();
		gSpritePool.reset();
	}

	protected void stopinterpolation(Object obj) {
		int size = gInterpolationData.size;
		for (int i = size - 1; i >= 0; i--) {
			IData data = gInterpolationData.get(i);
			if (data.isEqualsPointer(obj)) {
				gInterpolationData.removeIndex(i);
			}
		}
	}

	// SPRITE INTERPOLATION

	public Sprite getSprite(int index) {
		return gSpriteMap.get(index);
	}

	@Deprecated
	public ILoc getsprinterpolate(int nSprite) {
//		if (gSpriteMap.containsKey(nSprite)) {
//			ISprite sprite = gSpriteMap.get(nSprite);
//			if (sprite != null) {
//				ILoc loc = new ILoc();
//				loc.x = sprite.oldx;
//				loc.y = sprite.oldy;
//				loc.z = sprite.oldz;
//				loc.ang = (short) sprite.oldang;
//				return loc;
//			}
//		}

		return null;
	}

	public boolean setsprinterpolate(int nSprite, Sprite pSprite) {
		if (!gSpriteMap.containsKey(nSprite)) {
			ISprite sprite = gSpritePool.obtain().set(pSprite);
			gInterpolationData.add(sprite);
			gSpriteMap.put(nSprite, sprite);

			return true;
		}

		return false;
	}

	public void clearspriteinterpolate(int nSprite) {
		if (gSpriteMap.containsKey(nSprite)) {
			stopinterpolation(nSprite);
			gSpriteMap.remove(nSprite);
		}
	}

	// WALL INTERPOLATION

	public IWall getWall(int nWall) {
		return gWallMap.get(nWall);
	}

	public void setwallinterpolate(int nWall, Wall pWall) {
		if (!gWallMap.containsKey(nWall)) {
			IWall iwall = gWallPool.obtain().set(pWall);
			gInterpolationData.add(iwall);
			gWallMap.put(nWall, iwall);
		}
	}

	public void clearwallinterpolate(int nWall, Wall pWall) {
		if (gWallMap.containsKey(nWall)) {
			stopinterpolation(pWall);
			gWallMap.remove(nWall);
		}
	}

	// SECTOR INTERPOLATION

	public ISector getSector(int index) {
		return gSectorMap.get(index);
	}

	public void setsectorinterpolate(int nSector, Sector pSector) {
		if (!gSectorMap.containsKey(nSector)) {
			ISector data = gSectorPool.obtain();
			data.set(pSector);

			gInterpolationData.add(data);
			gSectorMap.put(nSector, data);
		}
	}

	public void clearsectorinterpolate(int nSector, Sector pSector) {
		if (gSectorMap.containsKey(nSector)) {
			stopinterpolation(pSector);
			gSectorMap.remove(nSector);
		}
	}

	// DEPRECATED

	@Deprecated
	public void setceilinterpolate(int nSector, Sector pSector) {
		setsectorinterpolate(nSector, pSector);
	}

	@Deprecated
	public void setfloorinterpolate(int nSector, Sector pSector) {
		setsectorinterpolate(nSector, pSector);
	}

	@Deprecated
	public void setcheinuminterpolate(int nSector, Sector pSector) {
		setsectorinterpolate(nSector, pSector);
	}

	@Deprecated
	public void setfheinuminterpolate(int nSector, Sector pSector) {
		setsectorinterpolate(nSector, pSector);
	}

	public interface IData {

		void dointerpolation(float smoothratio);

		boolean isEqualsPointer(Object obj);

	}

	public static class IWall extends Wall implements Interpolation.IData, Pool.Poolable {

		Wall ptr;
		int oldposx, oldposy;

		@Override
		public IWall set(Wall src) {
			super.set(src);

			this.ptr = src;
			this.oldposx = src.getX();
			this.oldposy = src.getY();

			return this;
		}

		@Override
		public void dointerpolation(float smoothratio) {
			this.setX((int) (oldposx + (ptr.getX() - oldposx) * smoothratio));
			this.setY((int) (oldposy + (ptr.getY() - oldposy) * smoothratio));
		}

		@Override
		protected void notifyListeners() {
		}

		@Override
		public boolean isEqualsPointer(Object obj) {
			if (obj instanceof Wall) {
				return obj == ptr;
			}
			return false;
		}

		@Override
		public void reset() {
			this.ptr = null;
			this.index = -1;

			this.oldposx = 0;
			this.oldposy = 0;
		}
	}

	public static class ISprite extends Sprite implements Interpolation.IData, Pool.Poolable {

		Sprite ptr;
		int oldx, oldy, oldz;
		int oldang;

		@Override
		public ISprite set(Sprite src) {
			super.set(src);

			this.ptr = src;
			this.oldx = src.getX();
			this.oldy = src.getY();
			this.oldz = src.getZ();
			this.oldang = src.getAng();

			return this;
		}

		@Override
		public void reset() {
			this.ptr = null;
			this.oldx = 0;
			this.oldy = 0;
			this.oldz = 0;
			this.oldang = 0;
		}

		@Override
		public void dointerpolation(float smoothratio) {
			this.setX((int) (oldx + (ptr.getX() - oldx) * smoothratio));
			this.setY((int) (oldy + (ptr.getY() - oldy) * smoothratio));
			this.setZ((int) (oldz + (ptr.getZ() - oldz) * smoothratio));
			this.setAng((int) (oldang + (((ptr.getAng() - oldang + 1024) & 0x7FF) - 1024) * smoothratio));
		}

		@Override
		public boolean isEqualsPointer(Object obj) {
			if (obj instanceof Sprite) {
				return obj == ptr;
			}
			return false;
		}
	}

	public static class ISector extends Sector implements Interpolation.IData, Pool.Poolable {

		Sector ptr;
		int oldfloorz, oldceilz;
		int oldfloorheinum, oldceilingheinum;

		public void set(Sector src) {
			super.set(src);

			this.ptr = src;
			this.oldfloorz = src.getFloorz();
			this.oldfloorheinum = src.getFloorheinum();
			this.oldceilz = src.getCeilingz();
			this.oldceilingheinum = src.getCeilingheinum();
		}

		@Override
		public void dointerpolation(float smoothratio) {
			if (oldfloorz != ptr.getFloorz()) {
				this.setFloorz((int) (oldfloorz + (ptr.getFloorz() - oldfloorz) * smoothratio));
			}

			if (oldfloorheinum != ptr.getFloorheinum()) {
				this.setFloorheinum((int) (oldfloorheinum + (ptr.getFloorheinum() - oldfloorheinum) * smoothratio));
			}

			if (oldceilz != ptr.getCeilingz()) {
				this.setCeilingz((int) (oldceilz + (ptr.getCeilingz() - oldceilz) * smoothratio));
			}

			if (oldceilingheinum != ptr.getCeilingheinum()) {
				this.setCeilingheinum((int) (oldceilingheinum + (ptr.getCeilingheinum() - oldceilingheinum) * smoothratio));
			}
		}

		@Override
		public void setAsBroken() {
		}

		@Override
		public boolean isEqualsPointer(Object obj) {
			if (obj instanceof Sector) {
				return obj == ptr;
			}
			return false;
		}

		@Override
		public void reset() {
			index = -1;

			this.oldfloorz = 0;
			this.oldfloorheinum = 0;
			this.oldceilz = 0;
			this.oldceilingheinum = 0;
		}
	}
}
