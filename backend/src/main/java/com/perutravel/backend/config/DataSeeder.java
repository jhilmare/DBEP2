package com.perutravel.backend.config;

import com.perutravel.backend.entity.*;
import com.perutravel.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Carga inicial idempotente para demostración académica en Puno y Perú.
 * No sobrescribe registros existentes.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final BusinessRepository businessRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            PlaceRepository placeRepository,
            BusinessRepository businessRepository,
            ReviewRepository reviewRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.businessRepository = businessRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedPlaces();
        seedBusinesses();
        seedReviews();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        userRepository.saveAll(List.of(
                createUser("user-admin", "Admin Perú Travel", "admin@perutravel.app", "Admin123!", Role.ADMIN),
                createUser("user-owner-puno", "Operador Turístico Puno", "negocio@perutravel.app", "Negocio123!", Role.BUSINESS_OWNER),
                createUser("user-demo", "Viajero Puno", "viajero@perutravel.app", "Viajero123!", Role.USER),
                createUser("user-visitor", "Visitante Demo", "visitante@perutravel.app", "Visitante123!", Role.VISITOR)
        ));
    }

    private UserEntity createUser(String id, String name, String email, String rawPassword, Role role) {
        UserEntity u = new UserEntity();
        u.setId(id);
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setProvider("EMAIL");
        u.setCreatedAt(Instant.now());
        return u;
    }

    private void seedPlaces() {
        if (placeRepository.count() > 0) return;

        placeRepository.saveAll(List.of(
                place("lago-titicaca", "Lago Titicaca", "Puno", "CULTURA",
                        "El lago navegable más alto del mundo y corazón cultural del altiplano.",
                        "Ofrece navegación hacia islas tradicionales, paisajes de altura y experiencias comunitarias en la región Puno.",
                        3812, "Abril a octubre", "Av. El Puerto s/n, Bahía de Puno", -15.8394, -70.0155, 98),
                place("islas-uros", "Islas Flotantes de los Uros", "Puno", "CULTURA",
                        "Islas artificiales construidas con totora sobre la bahía del Titicaca.",
                        "Comunidad ancestral que conserva técnicas de construcción en totora, artesanía y navegación lacustre.",
                        3812, "Todo el año (seco abr-oct)", "Bahía de Puno, Lago Titicaca", -15.8206, -69.9692, 95),
                place("isla-taquile", "Isla Taquile", "Puno", "CULTURA",
                        "Patrimonio textil vivo con impresionantes miradores al lago.",
                        "Reconocida por la UNESCO por su arte textil tradicional y turismo comunitario sostenible.",
                        3950, "Abril a octubre", "Isla Taquile, Lago Titicaca, Puno", -15.7746, -69.6877, 92),
                place("chullpas-sillustani", "Complejo Arqueológico de Sillustani", "Puno", "HISTORIA",
                        "Torres funerarias preincas e incas frente a la laguna Umayo.",
                        "Chullpas de piedra de la cultura Colla ubicadas a 34 km de la ciudad de Puno en una península de gran belleza.",
                        3840, "Abril a octubre", "Distrito de Atuncolla, Puno", -15.7209, -70.1583, 88),
                place("machu-picchu", "Machu Picchu", "Cusco", "HISTORIA",
                        "Ciudadela inca rodeada de montañas y bosque nuboso.",
                        "Patrimonio Cultural y Natural de la Humanidad ubicado en el Valle Sagrado de los Incas.",
                        2430, "Mayo a septiembre", "Aguas Calientes, Cusco", -13.1631, -72.5450, 100),
                place("canon-colca", "Cañón del Colca", "Arequipa", "NATURALEZA",
                        "Miradores profundos, andenerías preincas y avistamiento de cóndores.",
                        "Uno de los cañones más profundos del mundo, rodeado de pueblos tradicionales y rutas de caminata.",
                        3635, "Mayo a octubre", "Valle del Colca, Caylloma, Arequipa", -15.6122, -71.9081, 90),
                place("huaraz-laguna-69", "Laguna 69", "Áncash", "AVENTURA",
                        "Caminata de alta montaña hacia aguas turquesas en la Cordillera Blanca.",
                        "Ruta clásica del Parque Nacional Huascarán. Se recomienda aclimatarse antes de ascender.",
                        4600, "Mayo a septiembre", "Parque Nacional Huascarán, Áncash", -9.0119, -77.6108, 86),
                place("lima-centro-barranco", "Lima y Barranco", "Lima", "GASTRONOMIA",
                        "Centro histórico, malecón costero y escena gastronómica nacional.",
                        "Combina arquitectura colonial, museos, vista al Pacífico y variada oferta culinaria regional.",
                        154, "Diciembre a abril", "Plaza Mayor / Barranco, Lima", -12.0464, -77.0428, 89),
                place("iquitos-amazonas", "Iquitos y Río Amazonas", "Loreto", "NATURALEZA",
                        "Selva baja, biodiversidad amazónica y navegación fluvial.",
                        "Puerta de entrada a reservas naturales como Pacaya Samiria y comunidades ribereñas.",
                        106, "Junio a octubre", "Malecón Tarapacá, Iquitos, Loreto", -3.7491, -73.2538, 84)
        ));
    }

    private PlaceEntity place(
            String id, String name, String region, String category,
            String summary, String description, int altitude, String bestSeason,
            String address, double lat, double lng, int popularity
    ) {
        PlaceEntity p = new PlaceEntity();
        p.setId(id);
        p.setName(name);
        p.setRegion(region);
        p.setCategory(category);
        p.setSummary(summary);
        p.setDescription(description);
        p.setAltitudeMeters(altitude);
        p.setBestSeason(bestSeason);
        p.setAddress(address);
        p.setLatitude(lat);
        p.setLongitude(lng);
        p.setPopularityScore(popularity);
        p.setDemoData(true);
        return p;
    }

    private void seedBusinesses() {
        if (businessRepository.count() > 0) return;

        String ownerId = "user-owner-puno";
        businessRepository.saveAll(List.of(
                biz("biz-rest-mojsa", "Restaurante Mojsa (Demo)",
                        "Cocina novoandina e ingredientes locales como quinua, trucha y alpaca frente a la Plaza de Armas.",
                        BusinessCategory.RESTAURANTE, "Puno", "Jr. Lima 635, Puno", "Lun-Dom 11:30 - 22:00",
                        "+51 951 000 101", "contacto@mojsa-demo.pe", -15.8403, -70.0281, ownerId),
                biz("biz-hotel-titicaca", "Hotel Mirador Titicaca (Demo)",
                        "Alojamiento con vista panorámica al lago Titicaca, desayuno andino y calefacción central.",
                        BusinessCategory.HOTEL, "Puno", "Av. Sesquicentenario 1970, Puno", "Recepción 24 horas",
                        "+51 951 000 102", "reservas@miradortiticaca-demo.pe", -15.8331, -70.0110, ownerId),
                biz("biz-hosp-uros", "Hospedaje Familiar Totora Viva (Demo)",
                        "Hospedaje vivencial en la zona de los Uros con experiencia cultural guiada por familias locales.",
                        BusinessCategory.HOSPEDAJE, "Puno", "Sector Islas Uros, Puno", "Check-in 12:00 - 18:00",
                        "+51 951 000 103", "hola@totoraviva-demo.pe", -15.8215, -69.9708, ownerId),
                biz("biz-agencia-altiplano", "Agencia Altiplano Explorer (Demo)",
                        "Tours diarios a Islas Uros, Taquile, Amantaní y Chullpas de Sillustani.",
                        BusinessCategory.AGENCIA_TURISMO, "Puno", "Jr. Deustua 320, Puno", "Lun-Dom 07:00 - 20:00",
                        "+51 951 000 104", "tours@altiplanoexplorer-demo.pe", -15.8398, -70.0273, ownerId),
                biz("biz-trans-lago", "Transporte Turístico Lago Azul (Demo)",
                        "Traslados aeropuerto Juliaca - Puno y lanchas rápidas equipadas desde el puerto principal.",
                        BusinessCategory.TRANSPORTE_TURISTICO, "Puno", "Av. Titicaca 115, Puerto de Puno", "Lun-Dom 05:30 - 21:00",
                        "+51 951 000 105", "salidas@lagoazul-demo.pe", -15.8380, -70.0169, ownerId),
                biz("biz-guia-aymara", "Guías Oficiales Qollasuyo (Demo)",
                        "Guías certificados en historia colla, inca y cultura aymara/quechua (español e inglés).",
                        BusinessCategory.GUIA_TURISTICO, "Puno", "Plaza de Armas, módulo turístico, Puno", "Lun-Dom 08:00 - 18:00",
                        "+51 951 000 106", "guias@qollasuyo-demo.pe", -15.8406, -70.0278, ownerId),
                biz("biz-serv-oxigeno", "Centro de Asistencia & Souvenirs del Altiplano (Demo)",
                        "Venta de textiles de alpaca, mate de coca y orientación básica de aclimatación a la altura.",
                        BusinessCategory.SERVICIO_COMPLEMENTARIO, "Puno", "Jr. Puno 480, Puno", "Lun-Sab 09:00 - 19:30",
                        "+51 951 000 107", "info@altiplano-serv-demo.pe", -15.8415, -70.0260, ownerId)
        ));
    }

    private BusinessEntity biz(
            String id, String name, String description, BusinessCategory category,
            String region, String address, String schedule, String phone, String email,
            double lat, double lng, String ownerId
    ) {
        BusinessEntity b = new BusinessEntity();
        b.setId(id);
        b.setName(name);
        b.setDescription(description);
        b.setCategory(category);
        b.setRegion(region);
        b.setAddress(address);
        b.setSchedule(schedule);
        b.setContactPhone(phone);
        b.setContactEmail(email);
        b.setLatitude(lat);
        b.setLongitude(lng);
        b.setOwnerId(ownerId);
        b.setCreatedAt(Instant.now());
        return b;
    }

    private void seedReviews() {
        if (reviewRepository.count() > 0) return;

        reviewRepository.saveAll(List.of(
                review("rev-lt-1", "lago-titicaca", "user-demo", "Viajero Puno", 5,
                        "El amanecer sobre el lago Titicaca es inolvidable. Recomiendo llevar abrigo y bloqueador.", "2026-11-10"),
                review("rev-uros-1", "islas-uros", "user-owner-puno", "Operador Turístico Puno", 5,
                        "Muy buena experiencia cultural con las familias de los Uros, salir temprano evita filas.", "2026-11-14"),
                review("rev-taq-1", "isla-taquile", "user-demo", "Viajero Puno", 5,
                        "Los tejidos y vistas desde lo alto de Taquile valen totalmente la caminata.", "2026-11-20"),
                review("rev-sill-1", "chullpas-sillustani", "user-admin", "Admin Perú Travel", 4,
                        "Impresionante paisaje junto a la laguna Umayo al atardecer.", "2026-12-01"),
                review("rev-mp-1", "machu-picchu", "user-demo", "Viajero Puno", 5,
                        "Reservar boletos con anticipación hace toda la diferencia.", "2026-10-18")
        ));
    }

    private ReviewEntity review(
            String id, String placeId, String userId, String userName,
            int rating, String comment, String createdAtIso
    ) {
        ReviewEntity r = new ReviewEntity();
        r.setId(id);
        r.setPlaceId(placeId);
        r.setUserId(userId);
        r.setUserName(userName);
        r.setRating(rating);
        r.setComment(comment);
        r.setCreatedAtIso(createdAtIso);
        r.setUpdatedAt(Instant.now());
        return r;
    }
}
