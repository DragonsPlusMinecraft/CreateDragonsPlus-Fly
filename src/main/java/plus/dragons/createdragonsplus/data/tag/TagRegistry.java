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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** Collects tag data for a Fabric tag provider and translation provider. */
public class TagRegistry<T> {
    protected final String namespace;
    protected final ResourceKey<? extends Registry<T>> registry;
    private final Map<TagKey<T>, List<Consumer<TagAppender<ResourceKey<T>, T>>>> entries = new LinkedHashMap<>();
    private final Map<TagKey<T>, String> localizations = new LinkedHashMap<>();

    public TagRegistry(String namespace, ResourceKey<? extends Registry<T>> registry) {
        this.namespace = namespace;
        this.registry = registry;
    }

    public final TagKey<T> tag(String path) {
        return TagKey.create(registry, Identifier.fromNamespaceAndPath(namespace, path));
    }

    public final TagKey<T> tag(String path, String localization) {
        var tag = tag(path);
        localizations.put(tag, localization);
        return tag;
    }

    protected final void append(TagKey<T> tag, Consumer<TagAppender<ResourceKey<T>, T>> action) {
        entries.computeIfAbsent(tag, ignored -> new ArrayList<>()).add(action);
    }

    public final void add(TagKey<T> tag, ResourceKey<T> value) {
        append(tag, appender -> appender.add(value));
    }

    public final void addOptional(TagKey<T> tag, Identifier value) {
        append(tag, appender -> appender.addOptional(ResourceKey.create(registry, value)));
    }

    public final void addTag(TagKey<T> tag, TagKey<T> value) {
        append(tag, appender -> appender.addTag(value));
    }

    public final void addOptionalTag(TagKey<T> tag, Identifier value) {
        append(tag, appender -> appender.addOptionalTag(TagKey.create(registry, value)));
    }

    public void generate(Function<TagKey<T>, TagAppender<ResourceKey<T>, T>> provider) {
        entries.forEach((tag, contributions) -> {
            var appender = provider.apply(tag);
            contributions.forEach(contribution -> contribution.accept(appender));
        });
    }

    public void generate(BiConsumer<String, String> translations) {
        String prefix = "tag." + registry.identifier().toShortLanguageKey();
        localizations.forEach((tag, name) -> translations.accept(tag.location().toLanguageKey(prefix), name));
    }
}
