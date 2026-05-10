# Guía de Importación desde Booking

## 📥 Cómo Descargar Reservas desde Booking

### Paso 1: Acceder a Booking.com
1. Inicia sesión en tu cuenta de Booking.com
2. Ve a tu Panel de Control (Host)
3. Selecciona la propiedad que deseas sincronizar

### Paso 2: Exportar Reservas

#### Opción A: Exportar como CSV
1. Navega a "Reservas" o "Properties"
2. Busca la opción "Exportar" o "Descargar"
3. Selecciona formato **CSV**
4. Descarga el archivo (ej: `bookings.csv`)

#### Opción B: Exportar como ICS (Calendario)
1. En tu propiedad, busca "Calendario" o "Calendar"
2. Selecciona "Exportar calendario"
3. Descarga el archivo en formato **ICS**
4. Guarda como (ej: `calendar.ics`)

## 📱 Importar en la Aplicación

### Paso 1: Abrir la App
- Abre la aplicación en tu dispositivo Android

### Paso 2: Ir a Importar
- Toca el icono de importación (📥) en la esquina superior derecha
- O selecciona "Importar Reservas" del menú

### Paso 3: Seleccionar Archivo
1. Toca el botón "📁 Importar CSV" o "📅 Importar ICS"
2. Selecciona el archivo descargado de tu dispositivo
3. La app procesará automáticamente el archivo

### Paso 4: Confirmar
- Verás un mensaje de éxito con el número de reservas importadas
- Las reservas aparecerán en el calendario automáticamente

## 📊 Formatos Soportados

### CSV
El archivo CSV debe contener las siguientes columnas:
```
Reservation ID,Name,Email,Check-in,Check-out,Status,Notes
123456,Juan García,juan@email.com,2026-05-15,2026-05-22,confirmed,Sin mascotas
```

**Formatos de fecha soportados en CSV:**
- `yyyy-MM-dd` (2026-05-15)
- `dd/MM/yyyy` (15/05/2026)
- `dd-MM-yyyy` (15-05-2026)
- `yyyy/MM/dd` (2026/05/15)
- `yyyyMMdd` (20260515)

### ICS (iCalendar)
```
BEGIN:VCALENDAR
VERSION:2.0
PRODID:-//Booking//Calendar
BEGIN:VEVENT
SUMMARY:Juan García
DTSTART:20260515
DTEND:20260522
DESCRIPTION:Sin mascotas
STATUS:CONFIRMED
END:VEVENT
END:VCALENDAR
```

## 🎨 Estados de Reserva

La aplicación asigna automáticamente colores según el estado:

| Estado en Booking | Color | Significado |
|---|---|---|
| Confirmed | 🟠 Naranja | Reservado |
| Pending | 🟡 Amarillo | Pendiente de confirmación |
| Cancelled | 🔵 Azul | Disponible nuevamente |
| Maintenance | 🟢 Verde | Mantenimiento |

## ⚠️ Solución de Problemas

### Error: "No se encontraron reservas"
- **Causa**: El archivo está vacío o tiene formato incorrecto
- **Solución**: Verifica que el CSV/ICS tiene datos y el formato es correcto

### Error: "Formato de fecha no reconocido"
- **Causa**: El formato de fecha no es soportado
- **Solución**: Usa uno de los formatos listados arriba

### El archivo no se abre
- **Causa**: Archivo dañado o corrompido
- **Solución**: Descarga nuevamente de Booking

### Permisos de archivo
- **Causa**: La app no tiene permisos para acceder a archivos
- **Solución**: 
  1. Ve a Configuración del dispositivo
  2. Busca "Permisos de aplicaciones"
  3. Encuentra "Calendario de Reservas"
  4. Activa "Acceso a archivos" o "Almacenamiento"

## 📝 Notas Importantes

✅ Los datos se guardan localmente en tu dispositivo
✅ Puedes importar múltiples veces (se agregarán nuevas reservas)
✅ La sincronización es manual - importa cuando necesites actualizar
✅ Los datos no se pierden si actualizas la app

## 🔄 Sincronizar Regularmente

Para mantener tu calendario actualizado:
1. Descarga las reservas actualizadas de Booking
2. Importa el nuevo archivo cada semana o cada vez que haya cambios
3. La app automáticamente gestiona duplicados

¿Necesitas ayuda? Verifica que:
- El archivo está completo
- El formato es correcto
- Tu dispositivo tiene permisos de lectura
