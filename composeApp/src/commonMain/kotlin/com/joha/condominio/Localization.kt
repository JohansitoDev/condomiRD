package com.joha.condominio

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val label: String) {
    SPANISH("es", "Español"),
    ENGLISH("en", "English"),
    FRENCH("fr", "Français"),
    ITALIAN("it", "Italiano");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: SPANISH
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.SPANISH }

private val translations = mapOf(
    AppLanguage.ENGLISH to mapOf(
        "Inicio" to "Home", "Avisos" to "Announcements", "Servicios" to "Services", "Ajustes" to "Settings",
        "Servicios para residentes" to "Resident services", "Inicia sesión para gestionar pagos, visitas y reportes." to "Sign in to manage payments, visitors, and reports.",
        "Iniciar sesión" to "Sign in", "No hay pagos registrados." to "No payments found.", "Confirmar" to "Confirm",
        "Publicar aviso" to "Post announcement", "Título" to "Title", "Mensaje" to "Message", "Publicar para residentes" to "Publish for residents",
        "Reportes de averías" to "Maintenance reports", "No hay reportes." to "No reports found.", "En progreso" to "In progress",
        "Resolver" to "Resolve", "No hay paquetes registrados." to "No parcels found.", "Recibido" to "Received",
        "Visitas de hoy" to "Today's visitors", "Registra la entrada y salida desde garita." to "Check visitors in and out at the gate.",
        "No hay visitas pendientes para hoy." to "No visits scheduled for today.", "Sin placa" to "No plate",
        "Registrar entrada" to "Check in", "Registrar salida" to "Check out", "Registrar paquete" to "Register parcel",
        "Apartamento / unidad" to "Apartment / unit", "Descripción" to "Description", "Adjuntar foto" to "Attach photo",
        "Foto adjunta" to "Photo attached", "Notificar residente" to "Notify resident", "Pagos de mantenimiento" to "Maintenance payments",
        "Revisa pagos pendientes y confirma transferencias." to "Review pending payments and confirm transfers.",
        "Los pagos estarán disponibles cuando administración configure la cuota mensual." to "Payments will be available when management sets the monthly fee.",
        "Cuota mensual: " to "Monthly fee: ", "Moneda: DOP. El recibo aparece al confirmarse el pago." to "Currency: DOP. A receipt is issued once payment is confirmed.",
        "Paquetes registrados" to "Registered parcels", "Ej. A-101" to "e.g. A-101",
        "Período (AAAA-MM)" to "Period (YYYY-MM)", "Pagar con tarjeta" to "Pay by card",
        "Registrar transferencia" to "Register bank transfer", "No tienes pagos registrados." to "You have no payments yet.",
        "Recibo: " to "Receipt: ", "Registrar una visita" to "Register a visitor", "Nombre del visitante" to "Visitor name",
        "Fecha y hora ISO" to "Date and time (ISO)", "Placa (opcional)" to "License plate (optional)", "Registrar visita" to "Add visitor",
        "Reportar avería" to "Report an issue", "Enviar reporte" to "Submit report",
        "Fotos de hasta 5 MB en Android. En iOS, el selector aún no está disponible." to "Photos up to 5 MB on Android. Photo selection is not available on iOS yet.",
        "Todavía no hay paquetes registrados en garita." to "No parcels have been logged at the gate yet.",
        "No tienes notificaciones nuevas." to "You have no new notifications.", "Cambios guardados." to "Changes saved.",
        "No se pudieron cargar los servicios." to "Could not load services.", "No se pudieron cargar los avisos." to "Could not load announcements.",
        "No se pudo conectar con el servidor." to "Could not connect to the server.", "No se pudo completar la operación." to "Could not complete the action.",
        "No se pudo registrar el dispositivo." to "Could not register this device.", "No se pudo obtener el token push de Firebase." to "Could not get the Firebase push token.",
        "Correo o contraseña incorrectos" to "Incorrect email or password", "Ya existe una cuenta con ese correo" to "An account with this email already exists",
        "CONDOMINIO" to "CONDOMINIUM", "Portal de residentes" to "Resident portal", "Tu hogar.\nTu comunidad." to "Your home.\nYour community.",
        "Todo lo que necesitas, justo a la vuelta de tu puerta." to "Everything you need, right at your doorstep.",
        "Crear cuenta" to "Create account", "Registra tus datos para unirte a la comunidad." to "Enter your details to join the community.",
        "Al ingresar, aceptas los términos de uso del condominio." to "By signing in, you agree to the condominium's terms of use.",
        "Nombre completo" to "Full name", "Tu nombre" to "Your name", "Correo electrónico" to "Email address",
        "tu@correo.com" to "you@email.com", "Contraseña" to "Password", "Tu contraseña" to "Your password",
        "Ocultar contraseña" to "Hide password", "Mostrar contraseña" to "Show password",
        "Ya tengo cuenta · Iniciar sesión" to "I already have an account · Sign in",
        "¿Nuevo residente? Crear cuenta" to "New resident? Create an account", "Continuar como invitado" to "Continue as guest",
        "Acceso seguro · Versión " to "Secure access · Version ", "Bienvenido" to "Welcome", "Modo de exploración" to "Explore mode",
        "Tu espacio, tu comunidad" to "Your home, your community", "Explorar servicios" to "Explore services", "Ver avisos" to "View announcements",
        "Vive. Conecta.\nDisfruta tu hogar." to "Live. Connect.\nLove where you live.", "Tu comunidad residencial" to "Your residential community",
        " · Tu comunidad" to " · Your community", "Todo" to "All", "Comunidad" to "Community", "Ver todo" to "See all",
        "TU RESIDENCIA" to "YOUR HOME", "BIENVENIDO A" to "WELCOME TO", "Condominio" to "Condominium",
        "Explora tu comunidad" to "Explore your community", "Hogar, seguridad y comunidad." to "Home, security, and community.",
        "Tu comunidad" to "Your community", "Todo lo que necesitas, a un toque" to "Everything you need, one tap away",
        "Visitas" to "Visitors", "Invita y registra" to "Invite and check in", "Mantenimiento" to "Maintenance",
        "Pagos y recibos" to "Payments and receipts", "Averías" to "Issues", "Reporta y consulta" to "Report and track",
        "Paquetería" to "Parcels", "Avisos de garita" to "Gate notifications", "Novedades de tu comunidad" to "Community updates",
        "Avisos importantes y noticias" to "Important notices and news", "Comunicaciones de la administración" to "Management announcements",
        "Todavía no hay avisos." to "No announcements yet.", "Contenido para residentes" to "Residents-only content",
        "Inicia sesión para consultar los avisos privados de tu comunidad." to "Sign in to view private community announcements.",
        "Configuración" to "Settings", "CUENTA" to "ACCOUNT", "Invitado" to "Guest", "Modo de solo lectura" to "Read-only mode",
        "PREFERENCIAS" to "PREFERENCES", "Fondo oscuro" to "Dark theme", "Fondo claro" to "Light theme",
        "Cambia el tema de la aplicación" to "Change the app theme", "Idioma" to "Language", "Notificaciones push" to "Push notifications",
        "Inicia sesión como residente para activar notificaciones." to "Sign in as a resident to enable notifications.",
        "Activa las notificaciones nativas en este dispositivo." to "Enable native notifications on this device.",
        "Notificaciones nativas activas en este dispositivo." to "Native notifications are active on this device.",
        "Notificaciones activadas." to "Notifications enabled.", "Configura Firebase en el backend antes de activar push." to "Configure Firebase on the backend before enabling push.",
        "La conexión con Firebase / APNs se habilita al configurar las credenciales del proyecto." to "Firebase / APNs delivery needs project credentials.",
        "Salir del modo invitado" to "Exit guest mode", "Cerrar sesión" to "Sign out", "Versión " to "Version ",
        "Unidad" to "Unit", "Administrador" to "Administrator", "Seguridad" to "Security", "pending" to "Pending", "paid" to "Paid",
        "open" to "Open", "in_progress" to "In progress", "resolved" to "Resolved", "scheduled" to "Scheduled",
        "checked_in" to "Checked in", "checked_out" to "Checked out", "waiting" to "Waiting",
    ),
    AppLanguage.FRENCH to mapOf(
        "Inicio" to "Accueil", "Avisos" to "Annonces", "Servicios" to "Services", "Ajustes" to "Réglages",
        "Servicios para residentes" to "Services aux résidents", "Inicia sesión para gestionar pagos, visitas y reportes." to "Connectez-vous pour gérer paiements, visiteurs et signalements.",
        "Iniciar sesión" to "Se connecter", "No hay pagos registrados." to "Aucun paiement enregistré.", "Confirmar" to "Confirmer",
        "Publicar aviso" to "Publier une annonce", "Título" to "Titre", "Mensaje" to "Message", "Publicar para residentes" to "Publier pour les résidents",
        "Reportes de averías" to "Signalements", "No hay reportes." to "Aucun signalement.", "En progreso" to "En cours",
        "Resolver" to "Résoudre", "No hay paquetes registrados." to "Aucun colis enregistré.", "Recibido" to "Reçu",
        "Visitas de hoy" to "Visiteurs du jour", "Registra la entrada y salida desde garita." to "Enregistrez les entrées et sorties à la réception.",
        "No hay visitas pendientes para hoy." to "Aucune visite prévue aujourd'hui.", "Sin placa" to "Sans plaque",
        "Registrar entrada" to "Enregistrer l'entrée", "Registrar salida" to "Enregistrer la sortie", "Registrar paquete" to "Enregistrer un colis",
        "Apartamento / unidad" to "Appartement / unité", "Descripción" to "Description", "Adjuntar foto" to "Ajouter une photo",
        "Foto adjunta" to "Photo ajoutée", "Notificar residente" to "Notifier le résident", "Pagos de mantenimiento" to "Paiements de charges",
        "Revisa pagos pendientes y confirma transferencias." to "Consultez les paiements en attente et confirmez les virements.",
        "Los pagos estarán disponibles cuando administración configure la cuota mensual." to "Les paiements seront disponibles lorsque la gestion définira les charges mensuelles.",
        "Cuota mensual: " to "Charges mensuelles : ", "Moneda: DOP. El recibo aparece al confirmarse el pago." to "Devise : DOP. Un reçu est émis après confirmation du paiement.",
        "Paquetes registrados" to "Colis enregistrés", "Ej. A-101" to "ex. A-101",
        "Período (AAAA-MM)" to "Période (AAAA-MM)", "Pagar con tarjeta" to "Payer par carte",
        "Registrar transferencia" to "Enregistrer un virement", "No tienes pagos registrados." to "Vous n'avez aucun paiement.",
        "Recibo: " to "Reçu : ", "Registrar una visita" to "Enregistrer un visiteur", "Nombre del visitante" to "Nom du visiteur",
        "Fecha y hora ISO" to "Date et heure (ISO)", "Placa (opcional)" to "Plaque (facultatif)", "Registrar visita" to "Ajouter le visiteur",
        "Reportar avería" to "Signaler un problème", "Enviar reporte" to "Envoyer le signalement",
        "Fotos de hasta 5 MB en Android. En iOS, el selector aún no está disponible." to "Photos jusqu'à 5 Mo sur Android. La sélection de photos n'est pas encore disponible sur iOS.",
        "Todavía no hay paquetes registrados en garita." to "Aucun colis n'a encore été enregistré à l'entrée.",
        "No tienes notificaciones nuevas." to "Vous n'avez aucune nouvelle notification.", "Cambios guardados." to "Modifications enregistrées.",
        "No se pudieron cargar los servicios." to "Impossible de charger les services.", "No se pudieron cargar los avisos." to "Impossible de charger les annonces.",
        "No se pudo conectar con el servidor." to "Impossible de se connecter au serveur.", "No se pudo completar la operación." to "Impossible de terminer l'opération.",
        "No se pudo registrar el dispositivo." to "Impossible d'enregistrer cet appareil.", "No se pudo obtener el token push de Firebase." to "Impossible d'obtenir le jeton push Firebase.",
        "Correo o contraseña incorrectos" to "Adresse e-mail ou mot de passe incorrect", "Ya existe una cuenta con ese correo" to "Un compte avec cette adresse e-mail existe déjà",
        "CONDOMINIO" to "COPROPRIÉTÉ", "Portal de residentes" to "Portail des résidents", "Tu hogar.\nTu comunidad." to "Votre logement.\nVotre communauté.",
        "Todo lo que necesitas, justo a la vuelta de tu puerta." to "Tout ce dont vous avez besoin, à votre porte.",
        "Crear cuenta" to "Créer un compte", "Registra tus datos para unirte a la comunidad." to "Saisissez vos coordonnées pour rejoindre la communauté.",
        "Al ingresar, aceptas los términos de uso del condominio." to "En vous connectant, vous acceptez les conditions d'utilisation.",
        "Nombre completo" to "Nom complet", "Tu nombre" to "Votre nom", "Correo electrónico" to "Adresse e-mail",
        "tu@correo.com" to "vous@courriel.com", "Contraseña" to "Mot de passe", "Tu contraseña" to "Votre mot de passe",
        "Ocultar contraseña" to "Masquer le mot de passe", "Mostrar contraseña" to "Afficher le mot de passe",
        "Ya tengo cuenta · Iniciar sesión" to "J'ai déjà un compte · Se connecter",
        "¿Nuevo residente? Crear cuenta" to "Nouveau résident ? Créer un compte", "Continuar como invitado" to "Continuer comme invité",
        "Acceso seguro · Versión " to "Accès sécurisé · Version ", "Bienvenido" to "Bienvenue", "Modo de exploración" to "Mode découverte",
        "Tu espacio, tu comunidad" to "Votre espace, votre communauté", "Explorar servicios" to "Explorer les services", "Ver avisos" to "Voir les annonces",
        "Vive. Conecta.\nDisfruta tu hogar." to "Vivez. Connectez-vous.\nAimez votre chez-vous.", "Tu comunidad residencial" to "Votre résidence",
        " · Tu comunidad" to " · Votre communauté", "Todo" to "Tout", "Comunidad" to "Communauté", "Ver todo" to "Tout voir",
        "TU RESIDENCIA" to "VOTRE LOGEMENT", "BIENVENIDO A" to "BIENVENUE À", "Condominio" to "Copropriété",
        "Explora tu comunidad" to "Découvrez votre communauté", "Hogar, seguridad y comunidad." to "Logement, sécurité et communauté.",
        "Tu comunidad" to "Votre communauté", "Todo lo que necesitas, a un toque" to "Tout ce dont vous avez besoin, en un geste",
        "Visitas" to "Visiteurs", "Invita y registra" to "Invitez et enregistrez", "Mantenimiento" to "Charges",
        "Pagos y recibos" to "Paiements et reçus", "Averías" to "Incidents", "Reporta y consulta" to "Signalez et suivez",
        "Paquetería" to "Colis", "Avisos de garita" to "Notifications de l'entrée", "Novedades de tu comunidad" to "Actualités de la communauté",
        "Avisos importantes y noticias" to "Annonces importantes et actualités", "Comunicaciones de la administración" to "Communications de la gestion",
        "Todavía no hay avisos." to "Aucune annonce pour le moment.", "Contenido para residentes" to "Contenu réservé aux résidents",
        "Inicia sesión para consultar los avisos privados de tu comunidad." to "Connectez-vous pour consulter les annonces privées.",
        "Configuración" to "Configuration", "CUENTA" to "COMPTE", "Invitado" to "Invité", "Modo de solo lectura" to "Mode lecture seule",
        "PREFERENCIAS" to "PRÉFÉRENCES", "Fondo oscuro" to "Thème sombre", "Fondo claro" to "Thème clair",
        "Cambia el tema de la aplicación" to "Changer le thème de l'application", "Idioma" to "Langue", "Notificaciones push" to "Notifications push",
        "Inicia sesión como residente para activar notificaciones." to "Connectez-vous en tant que résident pour activer les notifications.",
        "Activa las notificaciones nativas en este dispositivo." to "Activez les notifications natives sur cet appareil.",
        "Notificaciones nativas activas en este dispositivo." to "Les notifications natives sont activées sur cet appareil.",
        "Notificaciones activadas." to "Notifications activées.", "Configura Firebase en el backend antes de activar push." to "Configurez Firebase sur le backend avant d'activer les notifications.",
        "La conexión con Firebase / APNs se habilita al configurar las credenciales del proyecto." to "L'envoi Firebase / APNs nécessite les identifiants du projet.",
        "Salir del modo invitado" to "Quitter le mode invité", "Cerrar sesión" to "Se déconnecter", "Versión " to "Version ",
        "Unidad" to "Appartement", "Administrador" to "Administrateur", "Seguridad" to "Sécurité", "pending" to "En attente", "paid" to "Payé",
        "open" to "Ouvert", "in_progress" to "En cours", "resolved" to "Résolu", "scheduled" to "Prévu",
        "checked_in" to "Entré", "checked_out" to "Sorti", "waiting" to "En attente",
    ),
    AppLanguage.ITALIAN to mapOf(
        "Inicio" to "Home", "Avisos" to "Avvisi", "Servicios" to "Servizi", "Ajustes" to "Impostazioni",
        "Servicios para residentes" to "Servizi per residenti", "Inicia sesión para gestionar pagos, visitas y reportes." to "Accedi per gestire pagamenti, visitatori e segnalazioni.",
        "Iniciar sesión" to "Accedi", "No hay pagos registrados." to "Nessun pagamento registrato.", "Confirmar" to "Conferma",
        "Publicar aviso" to "Pubblica avviso", "Título" to "Titolo", "Mensaje" to "Messaggio", "Publicar para residentes" to "Pubblica per i residenti",
        "Reportes de averías" to "Segnalazioni", "No hay reportes." to "Nessuna segnalazione.", "En progreso" to "In corso",
        "Resolver" to "Risolvi", "No hay paquetes registrados." to "Nessun pacco registrato.", "Recibido" to "Ricevuto",
        "Visitas de hoy" to "Visitatori di oggi", "Registra la entrada y salida desde garita." to "Registra entrate e uscite al cancello.",
        "No hay visitas pendientes para hoy." to "Nessuna visita prevista per oggi.", "Sin placa" to "Senza targa",
        "Registrar entrada" to "Registra ingresso", "Registrar salida" to "Registra uscita", "Registrar paquete" to "Registra pacco",
        "Apartamento / unidad" to "Appartamento / unità", "Descripción" to "Descrizione", "Adjuntar foto" to "Allega foto",
        "Foto adjunta" to "Foto allegata", "Notificar residente" to "Avvisa il residente", "Pagos de mantenimiento" to "Pagamenti condominiali",
        "Revisa pagos pendientes y confirma transferencias." to "Controlla i pagamenti in sospeso e conferma i bonifici.",
        "Los pagos estarán disponibles cuando administración configure la cuota mensual." to "I pagamenti saranno disponibili quando l'amministrazione imposterà la quota mensile.",
        "Cuota mensual: " to "Quota mensile: ", "Moneda: DOP. El recibo aparece al confirmarse el pago." to "Valuta: DOP. La ricevuta viene emessa dopo la conferma del pagamento.",
        "Paquetes registrados" to "Pacchi registrati", "Ej. A-101" to "es. A-101",
        "Período (AAAA-MM)" to "Periodo (AAAA-MM)", "Pagar con tarjeta" to "Paga con carta",
        "Registrar transferencia" to "Registra bonifico", "No tienes pagos registrados." to "Non hai pagamenti registrati.",
        "Recibo: " to "Ricevuta: ", "Registrar una visita" to "Registra un visitatore", "Nombre del visitante" to "Nome del visitatore",
        "Fecha y hora ISO" to "Data e ora (ISO)", "Placa (opcional)" to "Targa (opzionale)", "Registrar visita" to "Aggiungi visitatore",
        "Reportar avería" to "Segnala un problema", "Enviar reporte" to "Invia segnalazione",
        "Fotos de hasta 5 MB en Android. En iOS, el selector aún no está disponible." to "Foto fino a 5 MB su Android. La selezione delle foto non è ancora disponibile su iOS.",
        "Todavía no hay paquetes registrados en garita." to "Non ci sono ancora pacchi registrati al cancello.",
        "No tienes notificaciones nuevas." to "Non hai nuove notifiche.", "Cambios guardados." to "Modifiche salvate.",
        "No se pudieron cargar los servicios." to "Impossibile caricare i servizi.", "No se pudieron cargar los avisos." to "Impossibile caricare gli avvisi.",
        "No se pudo conectar con el servidor." to "Impossibile connettersi al server.", "No se pudo completar la operación." to "Impossibile completare l'operazione.",
        "No se pudo registrar el dispositivo." to "Impossibile registrare il dispositivo.", "No se pudo obtener el token push de Firebase." to "Impossibile ottenere il token push di Firebase.",
        "Correo o contraseña incorrectos" to "Email o password non corretti", "Ya existe una cuenta con ese correo" to "Esiste già un account con questa email",
        "CONDOMINIO" to "CONDOMINIO", "Portal de residentes" to "Portale residenti", "Tu hogar.\nTu comunidad." to "La tua casa.\nLa tua comunità.",
        "Todo lo que necesitas, justo a la vuelta de tu puerta." to "Tutto ciò di cui hai bisogno, proprio fuori dalla porta.",
        "Crear cuenta" to "Crea account", "Registra tus datos para unirte a la comunidad." to "Inserisci i tuoi dati per unirti alla comunità.",
        "Al ingresar, aceptas los términos de uso del condominio." to "Accedendo, accetti i termini di utilizzo del condominio.",
        "Nombre completo" to "Nome completo", "Tu nombre" to "Il tuo nome", "Correo electrónico" to "Indirizzo email",
        "tu@correo.com" to "tu@email.com", "Contraseña" to "Password", "Tu contraseña" to "La tua password",
        "Ocultar contraseña" to "Nascondi password", "Mostrar contraseña" to "Mostra password",
        "Ya tengo cuenta · Iniciar sesión" to "Ho già un account · Accedi",
        "¿Nuevo residente? Crear cuenta" to "Nuovo residente? Crea un account", "Continuar como invitado" to "Continua come ospite",
        "Acceso seguro · Versión " to "Accesso sicuro · Versione ", "Bienvenido" to "Benvenuto", "Modo de exploración" to "Modalità esplorazione",
        "Tu espacio, tu comunidad" to "La tua casa, la tua comunità", "Explorar servicios" to "Esplora i servizi", "Ver avisos" to "Vedi avvisi",
        "Vive. Conecta.\nDisfruta tu hogar." to "Vivi. Connettiti.\nAma la tua casa.", "Tu comunidad residencial" to "La tua comunità residenziale",
        " · Tu comunidad" to " · La tua comunità", "Todo" to "Tutto", "Comunidad" to "Comunità", "Ver todo" to "Vedi tutto",
        "TU RESIDENCIA" to "LA TUA CASA", "BIENVENIDO A" to "BENVENUTO A", "Condominio" to "Condominio",
        "Explora tu comunidad" to "Esplora la tua comunità", "Hogar, seguridad y comunidad." to "Casa, sicurezza e comunità.",
        "Tu comunidad" to "La tua comunità", "Todo lo que necesitas, a un toque" to "Tutto ciò che ti serve, con un tocco",
        "Visitas" to "Visitatori", "Invita y registra" to "Invita e registra", "Mantenimiento" to "Manutenzione",
        "Pagos y recibos" to "Pagamenti e ricevute", "Averías" to "Problemi", "Reporta y consulta" to "Segnala e controlla",
        "Paquetería" to "Pacchi", "Avisos de garita" to "Avvisi al cancello", "Novedades de tu comunidad" to "Novità della comunità",
        "Avisos importantes y noticias" to "Avvisi importanti e notizie", "Comunicaciones de la administración" to "Comunicazioni dell'amministrazione",
        "Todavía no hay avisos." to "Non ci sono ancora avvisi.", "Contenido para residentes" to "Contenuto per residenti",
        "Inicia sesión para consultar los avisos privados de tu comunidad." to "Accedi per consultare gli avvisi privati della comunità.",
        "Configuración" to "Impostazioni", "CUENTA" to "ACCOUNT", "Invitado" to "Ospite", "Modo de solo lectura" to "Modalità di sola lettura",
        "PREFERENCIAS" to "PREFERENZE", "Fondo oscuro" to "Tema scuro", "Fondo claro" to "Tema chiaro",
        "Cambia el tema de la aplicación" to "Cambia il tema dell'app", "Idioma" to "Lingua", "Notificaciones push" to "Notifiche push",
        "Inicia sesión como residente para activar notificaciones." to "Accedi come residente per attivare le notifiche.",
        "Activa las notificaciones nativas en este dispositivo." to "Attiva le notifiche native su questo dispositivo.",
        "Notificaciones nativas activas en este dispositivo." to "Le notifiche native sono attive su questo dispositivo.",
        "Notificaciones activadas." to "Notifiche attivate.", "Configura Firebase en el backend antes de activar push." to "Configura Firebase nel backend prima di attivare le notifiche.",
        "La conexión con Firebase / APNs se habilita al configurar las credenciales del proyecto." to "Le notifiche Firebase / APNs richiedono le credenziali del progetto.",
        "Salir del modo invitado" to "Esci dalla modalità ospite", "Cerrar sesión" to "Esci", "Versión " to "Versione ",
        "Unidad" to "Unità", "Administrador" to "Amministratore", "Seguridad" to "Sicurezza", "pending" to "In sospeso", "paid" to "Pagato",
        "open" to "Aperto", "in_progress" to "In corso", "resolved" to "Risolto", "scheduled" to "Programmato",
        "checked_in" to "Entrato", "checked_out" to "Uscito", "waiting" to "In attesa",
    ),
)

fun localizedText(value: String, language: AppLanguage): String {
    if (language == AppLanguage.SPANISH) return value
    val dictionary = translations[language].orEmpty()
    dictionary[value]?.let { return it }
    if (value.startsWith("Hola, ")) {
        val greeting = when (language) {
            AppLanguage.ENGLISH -> "Hello, "
            AppLanguage.FRENCH -> "Bonjour, "
            AppLanguage.ITALIAN -> "Ciao, "
            AppLanguage.SPANISH -> "Hola, "
        }
        return greeting + value.removePrefix("Hola, ")
    }
    if (value.startsWith("Unidad ")) {
        return dictionary["Unidad"]?.plus(value.removePrefix("Unidad")) ?: value
    }
    val reminder = Regex("""Recordatorio: tu cuota vence en (\d+) día\(s\), el (.+)\.""").matchEntire(value)
    if (reminder != null) {
        val days = reminder.groupValues[1]
        val dueDate = reminder.groupValues[2]
        return when (language) {
            AppLanguage.ENGLISH -> "Reminder: your maintenance fee is due in $days day(s), on $dueDate."
            AppLanguage.FRENCH -> "Rappel : vos charges sont dues dans $days jour(s), le $dueDate."
            AppLanguage.ITALIAN -> "Promemoria: la quota scade tra $days giorno/i, il $dueDate."
            AppLanguage.SPANISH -> value
        }
    }
    dictionary.entries
        .filter { it.key.endsWith(" ") && value.startsWith(it.key) }
        .maxByOrNull { it.key.length }
        ?.let { return it.value + value.removePrefix(it.key) }
    if (value.startsWith("Administrador · ")) {
        return dictionary["Administrador"] + value.removePrefix("Administrador")
    }
    var localized = value
    listOf("in_progress", "checked_out", "checked_in", "scheduled", "pending", "paid", "resolved", "waiting", "open")
        .forEach { status -> localized = localized.replace(status, dictionary[status] ?: status) }
    return localized
}
