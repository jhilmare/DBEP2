package com.perutravel.app.feature.guide.data

import com.perutravel.app.core.database.entity.ChecklistItemEntity
import com.perutravel.app.feature.guide.domain.TravelTip
import com.perutravel.app.feature.guide.domain.UsefulPhrase

object GuideLocalCatalog {
    val defaultChecklist: List<ChecklistItemEntity> = listOf(
        ChecklistItemEntity("doc-dni", "Documentos", "DNI o pasaporte vigente"),
        ChecklistItemEntity("doc-tickets", "Documentos", "Copia offline de boletos y reservas"),
        ChecklistItemEntity("doc-insurance", "Documentos", "Seguro de viaje o tarjeta de asistencia"),
        ChecklistItemEntity("alt-water", "Altura y salud", "Botella reutilizable de agua"),
        ChecklistItemEntity("alt-sun", "Altura y salud", "Bloqueador solar y lentes UV"),
        ChecklistItemEntity("alt-layers", "Ropa", "Casaca abrigadora y ropa por capas"),
        ChecklistItemEntity("alt-rain", "Ropa", "Poncho o impermeable ligero"),
        ChecklistItemEntity("alt-shoes", "Ropa", "Calzado cómodo para caminatas"),
        ChecklistItemEntity("tech-battery", "Equipaje", "Batería portátil (power bank)"),
        ChecklistItemEntity("money-cash", "Equipaje", "Efectivo en soles para zonas rurales")
    )

    val tips: List<TravelTip> = listOf(
        TravelTip(
            id = "tip-altitude",
            title = "Aclimatación en altura",
            category = "Salud y montaña",
            body = "En ciudades sobre los 3 000 m s. n. m. (Puno, Cusco, Huaraz), evita esfuerzos intensos el primer día, hidrátate bien y prefiere comidas ligeras."
        ),
        TravelTip(
            id = "tip-weather",
            title = "Vestimenta por capas",
            category = "Clima andino",
            body = "En la sierra la radiación solar suele ser alta al mediodía y la temperatura baja rápido al atardecer. Llevar capas te permite adaptarte sin cargar peso extra."
        ),
        TravelTip(
            id = "tip-cash",
            title = "Efectivo en soles (PEN)",
            category = "Pagos",
            body = "En mercados tradicionales, comunidades rurales e islas del Titicaca es frecuente que solo acepten efectivo en billetes pequeños."
        ),
        TravelTip(
            id = "tip-tickets",
            title = "Boletos con anticipación",
            category = "Planificación",
            body = "Para atractivos de alta demanda como Machu Picchu, verifica horarios y disponibilidad únicamente en canales oficiales antes de cerrar transporte o alojamiento."
        ),
        TravelTip(
            id = "tip-offline",
            title = "Copia sin conexión",
            category = "Seguridad",
            body = "Guarda direcciones de hospedaje, teléfonos de emergencia y comprobantes en tu teléfono para consultarlos en tramos sin señal."
        )
    )

    val phrases: List<UsefulPhrase> = listOf(
        UsefulPhrase("ph-hello", "Hola / Buenos días", "Allillanchu", "Hello / Good morning"),
        UsefulPhrase("ph-thanks", "Muchas gracias", "Sulpayki", "Thank you very much"),
        UsefulPhrase("ph-please", "Por favor", "Ama hina kaychu", "Please"),
        UsefulPhrase("ph-price", "¿Cuánto cuesta?", "¿Hayk'ataq chanin?", "How much does it cost?"),
        UsefulPhrase("ph-water", "Agua, por favor", "Yaku, ama hina kaychu", "Water, please"),
        UsefulPhrase("ph-bye", "Hasta pronto", "Tupananchiskama", "See you soon")
    )
}
