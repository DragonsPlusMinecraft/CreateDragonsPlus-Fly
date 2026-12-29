/*
 * Copyright (C) 2025  DragonsPlus
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package plus.dragons.createdragonsplus.util;

import com.google.common.base.Preconditions;
import java.util.Optional;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public class PersistentDataHelper {
    private static final String EXCEPTION_EMPTY_PATH = "Path must not be empty";

    public static CompoundTag getOrCreate(CompoundTag nbt, String... path) {
        Preconditions.checkArgument(path.length > 0, EXCEPTION_EMPTY_PATH);
        return descend(nbt, path, path.length);
    }

    public static ListTag getOrCreateList(CompoundTag nbt, int type, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        if (parent.get(key) instanceof ListTag list && list.stream().allMatch(tag -> tag.getId() == type)) {
            return list;
        }
        var list = new ListTag();
        parent.put(key, list);
        return list;
    }

    public static void put(CompoundTag nbt, Tag value, String... path) {
        parent(nbt, path).put(path[path.length - 1], value);
    }

    private static CompoundTag descend(CompoundTag nbt, String[] path, int count) {
        for (int i = 0; i < count; i++) {
            if (nbt.get(path[i]) instanceof CompoundTag child) {
                nbt = child;
            } else {
                var child = new CompoundTag();
                nbt.put(path[i], child);
                nbt = child;
            }
        }
        return nbt;
    }

    private static CompoundTag parent(CompoundTag nbt, String[] path) {
        Preconditions.checkArgument(path.length > 0, EXCEPTION_EMPTY_PATH);
        return descend(nbt, path, path.length - 1);
    }

    public static byte getByte(CompoundTag nbt, String... path) {
        return parent(nbt, path).getByteOr(path[path.length - 1], (byte) 0);
    }

    public static void putByte(CompoundTag nbt, byte value, String... path) {
        put(nbt, ByteTag.valueOf(value), path);
    }

    public static byte addByte(CompoundTag nbt, byte value, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        value += parent.getByteOr(key, (byte) 0);
        parent.putByte(key, value);
        return value;
    }

    public static short getShort(CompoundTag nbt, String... path) {
        return parent(nbt, path).getShortOr(path[path.length - 1], (short) 0);
    }

    public static void putShort(CompoundTag nbt, short value, String... path) {
        put(nbt, ShortTag.valueOf(value), path);
    }

    public static short addShort(CompoundTag nbt, short value, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        value += parent.getShortOr(key, (short) 0);
        parent.putShort(key, value);
        return value;
    }

    public static int getInt(CompoundTag nbt, String... path) {
        return parent(nbt, path).getIntOr(path[path.length - 1], 0);
    }

    public static void putInt(CompoundTag nbt, int value, String... path) {
        put(nbt, IntTag.valueOf(value), path);
    }

    public static int addInt(CompoundTag nbt, int value, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        value += parent.getIntOr(key, 0);
        parent.putInt(key, value);
        return value;
    }

    public static long getLong(CompoundTag nbt, String... path) {
        return parent(nbt, path).getLongOr(path[path.length - 1], 0L);
    }

    public static void putLong(CompoundTag nbt, long value, String... path) {
        put(nbt, LongTag.valueOf(value), path);
    }

    public static long addLong(CompoundTag nbt, long value, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        value += parent.getLongOr(key, 0L);
        parent.putLong(key, value);
        return value;
    }

    public static float getFloat(CompoundTag nbt, String... path) {
        return parent(nbt, path).getFloatOr(path[path.length - 1], 0F);
    }

    public static void putFloat(CompoundTag nbt, float value, String... path) {
        put(nbt, FloatTag.valueOf(value), path);
    }

    public static float addFloat(CompoundTag nbt, float value, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        value += parent.getFloatOr(key, 0F);
        parent.putFloat(key, value);
        return value;
    }

    public static double getDouble(CompoundTag nbt, String... path) {
        return parent(nbt, path).getDoubleOr(path[path.length - 1], 0D);
    }

    public static void putDouble(CompoundTag nbt, double value, String... path) {
        put(nbt, DoubleTag.valueOf(value), path);
    }

    public static double addDouble(CompoundTag nbt, double value, String... path) {
        CompoundTag parent = parent(nbt, path);
        String key = path[path.length - 1];
        value += parent.getDoubleOr(key, 0D);
        parent.putDouble(key, value);
        return value;
    }

    public static String getString(CompoundTag nbt, String... path) {
        return parent(nbt, path).getStringOr(path[path.length - 1], "");
    }

    public static void putString(CompoundTag nbt, String value, String... path) {
        put(nbt, StringTag.valueOf(value), path);
    }

    public static Optional<String> getOptionalString(CompoundTag nbt, String... path) {
        return parent(nbt, path).getString(path[path.length - 1]);
    }
}
