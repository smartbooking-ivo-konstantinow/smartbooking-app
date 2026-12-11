# AUT-E2E – Checklist de pruebas de extremo a extremo (manual)

## Justificación de la ejecución manual
Los flujos E2E atraviesan tres componentes: app Android, API REST (Django + JWT) y base MySQL,
y en algunos casos también el panel web de administración. Se ejecutan manualmente porque:
- Requieren el backend y la base levantados con datos controlados, lo que vuelve frágil y lenta su automatización.
- Validan la experiencia real en un dispositivo físico (red, teclado, permisos, apps externas).
- Las capas inferiores ya están automatizadas: JUnit (AUT-UNIT), MockWebServer (AUT-NET),
  Postman/Newman (AUT-API) y Espresso (AUT-UI, AUT-SYS, ACC). Esta prueba es la punta de la pirámide.

## Entorno
- Dispositivo: Samsung SM-A125M, Android 12
- Backend: Django + MySQL en Docker, datos de `crear_datos_demo`
- Usuarios: admin@smartbooking.com (ADMIN) · prueba@mail.com (USUARIO) · atacante@mail.com (USUARIO)
- Fecha de ejecución: 10/12/2026 · Ejecutó: Ivo Konstantinow

## Casos

| ID | Flujo | Pasos | Resultado esperado | Resultado | Obs. |
|----|-------|-------|--------------------|-----------|------|
| E2E-01 | Login válido | Ingresar como prueba@mail.com | Abre Home con el nombre del usuario | ✅ OK | |
| E2E-02 | Login inválido | Contraseña incorrecta | Mensaje de credenciales inválidas, no ingresa | ✅ OK | |
| E2E-03 | Crear reserva | Home → Reservas → FAB → fecha de mañana 10:00–11:00 → Guardar | Se ve en la lista; aparece en el Django Admin | ✅ OK | |
| E2E-04 | Solapamiento (RN01) | Crear otra reserva mañana 10:30–11:30 | La API la rechaza y la app muestra el mensaje | ✅ OK | |
| E2E-05 | Admin ve todas (RN05) | Logout → login como admin → Reservas | Ve la reserva de prueba@mail.com | ✅ OK | |
| E2E-06 | Sincronización | Como admin, editar la reserva a 11:00–12:00 → logout → login como prueba | prueba ve el horario modificado | ✅ OK | |
| E2E-07 | Aislamiento (RN04) | Login como atacante@mail.com → Reservas | No ve la reserva de prueba | ✅ OK | |
| E2E-08 | Eliminar reserva | Como prueba, abrir la reserva → Eliminar → confirmar | Desaparece de la lista y del Admin | ✅ OK | |
| E2E-09 | Gestión de usuarios | Como admin → Usuarios → desactivar atacante → logout → login como atacante | Login rechazado. Después reactivarlo | ✅ OK | Usuario reactivado al finalizar |
| E2E-10 | Usuario sin permisos | Como prueba, en Home | No ve la opción Usuarios (o recibe "sin permiso") | ✅ OK | |
| E2E-11 | Editar perfil | Mi perfil → cambiar nombre → Guardar → volver a Home | Home muestra el nombre nuevo (onResume) | ✅ OK | |
| E2E-12 | Intents reales | Contacto → Llamar / Email / Mapa | Abre el marcador, el cliente de mail y el mapa con los datos | ✅ OK | |
| E2E-13 | Logout | Mi perfil → Cerrar sesión → botón Atrás | Vuelve a Login y Atrás no reingresa | ✅ OK | |
| E2E-14 | Backend caído | Detener el servidor → abrir Reservas | Mensaje de error de conexión, sin cierre inesperado | ✅ OK | |

## Resumen
Total: 14 · OK: 14 · Fallidos: 0 · Defectos registrados en esta ejecución: 0
(Defectos detectados en etapas anteriores: BUG-01, BUG-02 y BUG-03, todos corregidos.)