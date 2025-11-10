
package com.volunbridge.aidlink.converter;

import com.volunbridge.aidlink.enums.Skill;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Converter
public class SkillSetConverter implements AttributeConverter<Set<Skill>, String> {

    private static final String SEPARATOR = ",";

    @Override
    public String convertToDatabaseColumn(Set<Skill> attribute) {
        // 將 Set<Skill> 轉換成逗號分隔的字串
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }
        return attribute.stream()
                .map(Skill::name)
                .collect(Collectors.joining(SEPARATOR));
    }

    @Override
    public Set<Skill> convertToEntityAttribute(String dbData) {
        // 將逗號分隔的字串轉換回 Set<Skill>
        if (dbData == null || dbData.trim().isEmpty()) {
            return Collections.emptySet();
        }
        return Arrays.stream(dbData.split(SEPARATOR))
                .map(Skill::valueOf)
                .collect(Collectors.toSet());
    }
}
