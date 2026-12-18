package com.perutravel.app.feature.destination.data

import com.perutravel.app.core.database.entity.DestinationEntity
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationCategory

/**
 * Datos iniciales locales de demostración claramente etiquetados (`isDemoData = true`).
 * Precios, horarios y disponibilidad no se incluyen hasta conectar fuentes verificadas.
 */
object DemoDestinationCatalog {
    val items: List<DestinationEntity> = listOf(
        DestinationEntity(
            id = "machu-picchu",
            name = "Machu Picchu",
            region = "Cusco",
            category = DestinationCategory.HISTORIA.name,
            summary = "Ciudadela inca rodeada de montañas y bosque nuboso.",
            description = "Patrimonio Cultural y Natural de la Humanidad ubicado en el Valle Sagrado de los Incas. Ideal para recorrer con planificación anticipada de boletos y aclimatación previa.",
            altitudeMeters = 2430,
            bestSeason = "Mayo a septiembre",
            isDemoData = true
        ),
        DestinationEntity(
            id = "lago-titicaca",
            name = "Lago Titicaca",
            region = "Puno",
            category = DestinationCategory.CULTURA.name,
            summary = "Islas flotantes de los Uros, Taquile y cultura viva del altiplano.",
            description = "El lago navegable más alto del mundo. Ofrece navegación entre islas tradicionales, paisajes de altura y experiencias comunitarias en la región Puno.",
            altitudeMeters = 3812,
            bestSeason = "Abril a octubre",
            isDemoData = true
        ),
        DestinationEntity(
            id = "canon-colca",
            name = "Cañón del Colca",
            region = "Arequipa",
            category = DestinationCategory.NATURALEZA.name,
            summary = "Miradores profundos, andenerías preincas y avistamiento de cóndores.",
            description = "Uno de los cañones más profundos del mundo, rodeado de pueblos tradicionales del valle del Colca, aguas termales y rutas de caminata de distintos niveles.",
            altitudeMeters = 3635,
            bestSeason = "Mayo a octubre",
            isDemoData = true
        ),
        DestinationEntity(
            id = "huaraz-laguna-69",
            name = "Laguna 69",
            region = "Áncash",
            category = DestinationCategory.AVENTURA.name,
            summary = "Caminata de alta montaña hacia aguas turquesas en la Cordillera Blanca.",
            description = "Ruta clásica del Parque Nacional Huascarán. Se recomienda aclimatarse en Huaraz antes de realizar el ascenso por su altitud exigente.",
            altitudeMeters = 4600,
            bestSeason = "Mayo a septiembre",
            isDemoData = true
        ),
        DestinationEntity(
            id = "lima-centro-barranco",
            name = "Lima y Barranco",
            region = "Lima",
            category = DestinationCategory.GASTRONOMIA.name,
            summary = "Centro histórico, malecón costero y escena gastronómica nacional.",
            description = "Combina arquitectura colonial, museos, vista al océano Pacífico desde Miraflores y Barranco, y una variada oferta culinaria regional.",
            altitudeMeters = 154,
            bestSeason = "Diciembre a abril",
            isDemoData = true
        ),
        DestinationEntity(
            id = "iquitos-amazonas",
            name = "Iquitos y Río Amazonas",
            region = "Loreto",
            category = DestinationCategory.NATURALEZA.name,
            summary = "Selva baja, biodiversidad amazónica y navegación fluvial.",
            description = "Puerta de entrada a reservas naturales como Pacaya Samiria, ideal para observar flora y fauna amazónica en contacto con comunidades ribereñas.",
            altitudeMeters = 106,
            bestSeason = "Junio a octubre",
            isDemoData = true
        )
    )
}

fun DestinationEntity.toDomain(): Destination = Destination(
    id = id,
    name = name,
    region = region,
    category = runCatching { DestinationCategory.valueOf(category) }
        .getOrDefault(DestinationCategory.CULTURA),
    summary = summary,
    description = description,
    altitudeMeters = altitudeMeters,
    bestSeason = bestSeason,
    isDemoData = isDemoData
)
