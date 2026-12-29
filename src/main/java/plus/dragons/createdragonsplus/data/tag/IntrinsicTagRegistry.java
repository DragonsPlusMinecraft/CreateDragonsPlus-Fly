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

package plus.dragons.createdragonsplus.data.tag;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public class IntrinsicTagRegistry<T> extends TagRegistry<T> {
    private final Registry<T> values;

    public IntrinsicTagRegistry(String namespace, Registry<T> registry) {
        super(namespace, registry.key());
        values = registry;
    }

    @SuppressWarnings("unchecked")
    public IntrinsicTagRegistry(String namespace, ResourceKey<? extends Registry<T>> registry) {
        this(namespace, (Registry<T>) Objects.requireNonNull(BuiltInRegistries.REGISTRY.getValue(registry.identifier()),
                () -> "Unknown built-in registry " + registry.identifier()));
    }

    public final void add(TagKey<T> tag, T value) {
        add(tag, () -> value);
    }

    public final void add(TagKey<T> tag, Supplier<? extends T> value) {
        append(tag, appender -> appender.add(values.getResourceKey(value.get()).orElseThrow(
                () -> new IllegalArgumentException("Unregistered value for " + tag.location()))));
    }
}
