package com.equivalentaccess.features.skills.domain.entities;

/**
 * One thing a player needs before buying, shown as one line "name have / need".
 *
 * @param subject a statistic, or "fact", "skill" for an earlier skill, "rank" for a closed rank
 * @param label the name to show, empty for a statistic, which the client names
 * @param icon an item id or stack JSON, empty for the usual one of the subject
 */
public record NeedEntity(
        String subject, String label, String icon, long have, long need, boolean met) {}
