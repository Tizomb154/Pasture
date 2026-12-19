package com.farm.cattlemanager.core.database.entity

enum class MemberRole { ADMIN, WORKER }

enum class EventType { MILKING, MEDICATION, AI, HEAT_CHECK, PREG_CHECK, DRY_OFF, CALVING }

enum class Shift { AM, PM }
enum class ReproStatus { OPEN, PREGNANT, FAILED }

val EventType.displayName: String
    get() = when (this) {
        EventType.MILKING -> "Ordeño"
        EventType.MEDICATION -> "Medicación"
        EventType.AI -> "Inseminación Artificial"
        EventType.HEAT_CHECK -> "Control de Celos"
        EventType.PREG_CHECK -> "Diagnóstico de Gestación"
        EventType.DRY_OFF -> "Secado"
        EventType.CALVING -> "Parto"
    }
