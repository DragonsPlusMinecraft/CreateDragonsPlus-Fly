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

package plus.dragons.createdragonsplus.common.registrate.builder;

import java.util.function.BiConsumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import plus.dragons.createdragonsplus.api.registry.CDPRegistryEntry;

public final class CustomStatBuilder {
    private final Identifier id;
    private StatFormatter formatter = StatFormatter.DEFAULT;
    private String name;

    public CustomStatBuilder(Identifier id) {
        this.id = id;
    }

    public CustomStatBuilder lang(String name) {
        this.name = name;
        return this;
    }

    public CustomStatBuilder formatter(StatFormatter formatter) {
        this.formatter = formatter;
        return this;
    }

    public void generate(BiConsumer<String, String> translations) {
        if (name != null) {
            translations.accept(id.toLanguageKey("stat"), name);
        }
    }

    public CDPRegistryEntry<Identifier> register() {
        var value = Registry.register(BuiltInRegistries.CUSTOM_STAT, id, id);
        Stats.CUSTOM.get(value, formatter);
        return new CDPRegistryEntry<>(id, () -> value);
    }
}
