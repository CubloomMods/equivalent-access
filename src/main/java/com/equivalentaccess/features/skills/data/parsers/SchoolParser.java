package com.equivalentaccess.features.skills.data.parsers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.data.models.PriceModel;
import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.codex.domain.entities.PriceEntity;
import com.equivalentaccess.features.economy.data.models.FactsModel;
import com.equivalentaccess.features.economy.data.models.RequirementModel;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.skills.data.models.SchoolModel;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillButtonEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEffectEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillRequirementEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillTextEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Reads one school file. A missing or wrong setting that cannot be left out throws. */
public final class SchoolParser {
    /** Holds functions only: never made. */
    private SchoolParser() {}

    /**
     * The school of the file named {@code id}. Ranks and skills beyond the limits, repeated ids and
     * unknown ids under {@code after} are left out and listed as problems.
     */
    public static SchoolModel parse(String id, JsonObject o) {
        List<String> problems = new ArrayList<>();
        Map<String, String> facts = FactsModel.fromJson(o);
        Set<String> seen = new HashSet<>();
        List<RankEntity> ranks = new ArrayList<>();
        Set<String> rankIds = new HashSet<>();
        for (JsonElement element : array(o, "ranks")) {
            if (ranks.size() == Constants.Skills.MAX_RANKS) {
                problems.add("only " + Constants.Skills.MAX_RANKS + " ranks are shown");
                break;
            }
            JsonObject written = element.getAsJsonObject();
            String rankId = written.get("id").getAsString();
            if (rankIds.add(rankId)) {
                ranks.add(rank(written, rankId, ranks.size(), facts, seen, problems));
            } else {
                problems.add("the rank '" + rankId + "' is listed twice");
            }
        }
        ranks = knownAfter(ranks, seen, problems);
        SchoolEntity school =
                new SchoolEntity(
                        id,
                        text(o, "name").orElse(id),
                        icon(o, Constants.Skills.DEFAULT_ICON),
                        colour(o, "color", Constants.Skills.DEFAULT_COLOR, problems),
                        o.has("order") ? o.get("order").getAsInt() : Constants.Skills.DEFAULT_ORDER,
                        facts,
                        ranks);
        return new SchoolModel(school, problems);
    }

    /** One rank; {@code seen} collects the skill ids of the whole school. */
    private static RankEntity rank(
            JsonObject o,
            String id,
            int index,
            Map<String, String> facts,
            Set<String> seen,
            List<String> problems) {
        String name = text(o, "name").orElse(Integer.toString(index + 1));
        List<SkillEntity> skills = new ArrayList<>();
        for (JsonElement element : array(o, "skills")) {
            if (skills.size() == Constants.Skills.MAX_SKILLS) {
                problems.add(
                        "rank '" + name + "': only " + Constants.Skills.MAX_SKILLS + " skills fit");
                break;
            }
            SkillEntity skill = skill(element.getAsJsonObject(), facts, problems);
            if (seen.add(skill.id())) {
                skills.add(skill);
            } else {
                problems.add("the skill '" + skill.id() + "' is listed twice");
            }
        }
        Optional<SealEntity> seal =
                o.has("seal")
                        ? Optional.of(seal(name, o.getAsJsonObject("seal"), facts))
                        : Optional.empty();
        return new RankEntity(
                id,
                name,
                colour(o, "color", Constants.Skills.DEFAULT_COLOR, problems),
                seal,
                skills);
    }

    /** The seal of the rank called {@code rank}. */
    private static SealEntity seal(String rank, JsonObject o, Map<String, String> facts) {
        return new SealEntity(
                price(rank, o, facts),
                requirements(rank, o, facts),
                strings(o, "commands"),
                conditions(rank, o, "verify", facts),
                text(o, "description").orElse(""));
    }

    /** One skill; it needs an id. */
    private static SkillEntity skill(
            JsonObject o, Map<String, String> facts, List<String> problems) {
        String id = o.get("id").getAsString();
        return new SkillEntity(
                id,
                text(o, "name").orElse(id),
                icon(o, Constants.Skills.DEFAULT_ICON),
                text(o, "note"),
                price(id, o, facts),
                requirements(id, o, facts),
                strings(o, "after"),
                strings(o, "commands"),
                conditions(id, o, "verify", facts),
                o.has("reapply") && o.get("reapply").getAsBoolean(),
                text(o, "also"),
                button(id, o, problems),
                new SkillTextEntity(
                        text(o, "description").orElse(""),
                        text(o, "chant").orElse(""),
                        effects(id, o, problems),
                        optionalIcon(o, "noteIcon")));
    }

    /** The pack's button, left out with a problem when it has no words or nothing to do. */
    private static Optional<SkillButtonEntity> button(
            String id, JsonObject o, List<String> problems) {
        if (!o.has("button")) return Optional.empty();
        JsonObject written = o.getAsJsonObject("button");
        Optional<String> label = text(written, "label");
        Optional<String> school = text(written, "school");
        List<String> commands = strings(written, "commands");
        if (label.isEmpty() || (school.isEmpty() && commands.isEmpty())) {
            problems.add("the button of '" + id + "' needs a label and a school or commands");
            return Optional.empty();
        }
        if (school.isPresent() && !commands.isEmpty()) {
            problems.add("the button of '" + id + "' opens a school, so its commands never run");
            commands = List.of();
        }
        return Optional.of(new SkillButtonEntity(label.get(), school.orElse(""), commands));
    }

    /** The ranks without the {@code after} ids that name no skill of the school. */
    private static List<RankEntity> knownAfter(
            List<RankEntity> ranks, Set<String> ids, List<String> problems) {
        return ranks.stream()
                .map(r ->
                        new RankEntity(
                                r.id(),
                                r.name(),
                                r.color(),
                                r.seal(),
                                r.skills().stream()
                                        .map(s -> withKnownAfter(s, ids, problems))
                                        .toList()))
                .toList();
    }

    /** The skill with only the {@code after} ids that exist. */
    private static SkillEntity withKnownAfter(
            SkillEntity s, Set<String> ids, List<String> problems) {
        if (ids.containsAll(s.after())) return s;
        problems.add("the skill '" + s.id() + "' comes after a skill that does not exist");
        return new SkillEntity(
                s.id(),
                s.name(),
                s.iconJson(),
                s.note(),
                s.price(),
                s.requires(),
                s.after().stream().filter(ids::contains).toList(),
                s.commands(),
                s.verify(),
                s.reapply(),
                s.also(),
                s.button(),
                s.text());
    }

    /** The price, free when none is written. */
    private static PriceEntity price(String id, JsonObject o, Map<String, String> facts) {
        if (!o.has("price")) return new FixedPriceEntity(0);
        return PriceModel.fromJson(id, o.get("price"), facts).toEntity();
    }

    /** The conditions of {@code requires}, each with the icon written beside it. */
    private static List<SkillRequirementEntity> requirements(
            String id, JsonObject o, Map<String, String> facts) {
        List<RequirementEntity> rules = conditions(id, o, "requires", facts);
        JsonArray written = array(o, "requires");
        List<SkillRequirementEntity> out = new ArrayList<>();
        for (int i = 0; i < rules.size(); i++) {
            JsonObject line = written.get(i).getAsJsonObject();
            String icon = optionalIcon(line, "icon");
            out.add(new SkillRequirementEntity(rules.get(i), icon));
        }
        return List.copyOf(out);
    }

    /** A list of conditions; empty when absent. */
    private static List<RequirementEntity> conditions(
            String id, JsonObject o, String key, Map<String, String> facts) {
        return RequirementModel.fromList(id, array(o, key), facts).stream()
                .map(RequirementModel::toEntity)
                .toList();
    }

    /** The stack written under {@code key}, as JSON or an item id; empty when none is. */
    private static String optionalIcon(JsonObject o, String key) {
        if (o.has(key) && o.get(key).isJsonObject()) return o.get(key).toString();
        if (key.equals("icon")) return text(o, key).orElse("");
        return text(o, key).isPresent() ? icon(o, key, "") : "";
    }

    /** The short lines about a skill; one without words is left out with a problem. */
    private static List<SkillEffectEntity> effects(String id, JsonObject o, List<String> problems) {
        List<SkillEffectEntity> out = new ArrayList<>();
        for (JsonElement element : array(o, "effects")) {
            JsonObject written = element.getAsJsonObject();
            Optional<String> words = text(written, "text");
            if (words.isEmpty()) {
                problems.add("an effect of '" + id + "' needs a text");
                continue;
            }
            String picture = icon(written, "icon", Constants.Skills.DEFAULT_ICON);
            out.add(new SkillEffectEntity(picture, words.get()));
        }
        return out;
    }

    /** An item id or a whole stack, as the JSON of a stack. */
    private static String icon(JsonObject o, String fallback) {
        return icon(o, "icon", fallback);
    }

    /** The stack written under {@code key}, as an item id or a whole stack. */
    private static String icon(JsonObject o, String key, String fallback) {
        if (o.has(key) && o.get(key).isJsonObject()) return o.get(key).toString();
        JsonObject stack = new JsonObject();
        stack.addProperty("id", text(o, key).orElse(fallback));
        stack.addProperty("count", 1);
        return stack.toString();
    }

    /** A colour written #RRGGBB, opaque; the fallback when absent or wrong. */
    private static int colour(JsonObject o, String key, int fallback, List<String> problems) {
        Optional<String> written = text(o, key);
        if (written.isEmpty()) return fallback;
        if (!written.get().matches("#\\p{XDigit}{6}")) {
            problems.add("'" + written.get() + "' is not a colour like #RRGGBB");
            return fallback;
        }
        return Constants.Skills.OPAQUE | Integer.parseInt(written.get().substring(1), 16);
    }

    /** A text setting that is present and not empty. */
    private static Optional<String> text(JsonObject o, String key) {
        return o.has(key)
                ? Optional.of(o.get(key).getAsString()).filter(t -> !t.isEmpty())
                : Optional.empty();
    }

    /** A list of texts; empty when absent. */
    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        for (JsonElement element : array(o, key)) out.add(element.getAsString());
        return List.copyOf(out);
    }

    /** A list setting, or an empty one. */
    private static JsonArray array(JsonObject o, String key) {
        return o.has(key) ? o.getAsJsonArray(key) : new JsonArray();
    }
}
