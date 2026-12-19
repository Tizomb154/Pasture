package com.farm.cattlemanager.core.database.entity

import androidx.room.TypeConverter

class FarmConverters {
    @TypeConverter fun memberRoleToString(value: MemberRole?) = value?.name
    @TypeConverter fun stringToMemberRole(value: String?) = value?.let(MemberRole::valueOf)
    @TypeConverter fun eventTypeToString(value: EventType?) = value?.name
    @TypeConverter fun stringToEventType(value: String?) = value?.let(EventType::valueOf)
    @TypeConverter fun shiftToString(value: Shift?) = value?.name
    @TypeConverter fun stringToShift(value: String?) = value?.let(Shift::valueOf)
    @TypeConverter fun reproStatusToString(value: ReproStatus?) = value?.name
    @TypeConverter fun stringToReproStatus(value: String?) = value?.let(ReproStatus::valueOf)
}
