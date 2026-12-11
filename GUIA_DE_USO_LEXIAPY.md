# Guía Instructiva Integral de Contenido y Uso — LexiaPy (LexIAParaguay)

**Versión vigente:** Diciembre de 2026  
**Titular / Responsable:** Abg. Cristhian Paranderi (C.I. 4.556.546 · RUC 4556546-5)  
**Contacto ARCO y Soporte:** abgparanderi1@gmail.com · WhatsApp +595 983 649 896  
**Asunción, República del Paraguay**

---

## 1. Arquitectura General y Servicios en Tiempo Real

LexiaPy es una plataforma LegalTech para la República del Paraguay construida con almacenamiento híbrido (base local Room + sincronización bidireccional en tiempo real con **Cloud Firestore** por usuario autenticado) e inteligencia artificial **Gemini** con recuperación aumentada híbrida (**RAG jurídico paraguayo**).

Servicios activos en tiempo real:
- **Sincronización en la nube por UID:** clientes, expedientes, documentos, análisis contractuales, plazos procesales, alertas, conversaciones y registro de auditoría persistente.
- **Streaming de IA jurídico:** respuestas progresivas en vivo con conmutación automática a modelo de respaldo y botón para detener la generación en curso.
- **Cálculo procesal vivo:** actualización automática cada minuto de los días hábiles restantes (excluyendo sábados y domingos) y despacho automático de notificaciones del sistema cuando el permiso está habilitado.
- **Lectura en voz alta (Gemini TTS):** reproducción completa de respuestas jurídicas con manejo de búfer sin recortes finales.

---

## 2. Primeros Pasos, Consentimiento y Barra Superior

### Contenido
- **Ingreso con Google (Credential Manager):** vincula cada sesión a un identificador único (`uid`) en Firebase Auth y App Check.
- **Consentimiento Normativo Obligatorio:** exige aceptación expresa de la Política de Privacidad (Ley N° 6534/2020 y Art. 135 CN), Aviso Legal de IA y Términos de Uso.
- **Barra Superior (`LexiaTopBar`):**
  - Selector de perfil: **Profesional** (redacción forense técnica) / **Ciudadano** (explicación clara sin tecnicismos excesivos).
  - Selector de tema: **Modo Claro** (papel cálido y azul marino) / **Modo Oscuro** (azul marino nocturno y acentos dorados).
  - Acceso al panel **Seguridad, Roles & Cuenta** (ícono de escudo).

### Método de uso
1. Inicie sesión con su cuenta de Google en la pantalla principal.
2. Lea los cuatro apartados del Marco Legal Integral, marque la casilla de aceptación y pulse **Aceptar y continuar**.
3. Alterne entre perfil **Profesional** y **Ciudadano** o entre **Modo Claro / Oscuro** en cualquier momento desde la barra superior.

---

## 3. Módulo 1: Asistente Jurídico IA (`Chat`)

### Contenido
- **6 Modos de Análisis (`Analizar`):**
  1. **Búsqueda web:** consultas rápidas con respaldo normativo paraguayo y fuentes oficiales (BACN, PJ, CSJ).
  2. **Explicar:** explicación pedagógica y estructurada de figuras legales.
  3. **Investigación profunda:** razonamiento jurídico extendido con análisis comparado y jurisprudencial.
  4. **Analizar contrato:** revisión de riesgos, cláusulas abusivas y recomendaciones prácticas.
  5. **Estructurar escrito:** bosquejo o redacción preliminar de escritos procesales paraguayos.
  6. **Resumir expediente:** síntesis estratégica de antecedentes, documentos y consultas vinculadas.
- **Filtro por Fuero (`...` → Fuero):** General, Civil y Comercial, Penal, Laboral, Niñez y Adolescencia, Constitucional, Contencioso Administrativo, Agrario y Registral.
- **Dictamen Estructurado JSON (`...` → Dictamen estructurado):** entrega respuestas divididas en *Título, Resumen Ejecutivo, Normativa Aplicable, Análisis Jurídico y Advertencia Profesional* (compatible con texto y archivos adjuntos multimodales).
- **Adjuntos Multimodales (ícono clip):** imágenes desde galería (Photo Picker) y archivos **PDF, DOCX o TXT** desde almacenamiento (hasta 15 MB para análisis binario completo).
- **Dictado por voz (micrófono `es-PY`)** y **lectura por voz (`Gemini TTS`)**.
- **Acciones por cada respuesta:** Copiar, Reproducir/Detener audio, **Verificar citas**, **Guardar Borrador** y **Agendar Plazo**.
- **Chat Temporal (ícono superior derecho):** sesión confidencial que no persiste mensajes en historial guardado ni registra la consulta en auditoría.

### Método de uso
1. Seleccione el modo de análisis (ícono de chispas) y, si desea acotar materia o pedir formato de dictamen, abra el menú **`...`**.
2. Para dotar a la IA de memoria sobre una causa específica, abra el menú lateral izquierdo (≡) → **Vincular Expediente**.
3. Escriba su consulta, pulse el **micrófono** para dictar en español paraguayo o toque el **clip** para adjuntar una foto, contrato o cédula de notificación.
4. Pulse **Enviar**; mientras la IA redacta, el botón cambia a **Detener** (■) por si desea interrumpir el flujo.
5. Una vez generada la respuesta:
   - Pulse **Verificar citas** para contrastar artículos contra el catálogo verificado y reportar cualquier inconsistencia.
   - Pulse **Guardar Borrador** para enviar el texto a los documentos del expediente vinculado (o a *Borradores IA* si aún no creó un expediente).
   - Pulse **Agendar Plazo** para convertir la recomendación en un vencimiento procesal directo en su Agenda.

---

## 4. Módulo 2: Leyes y Jurisprudencia (`Leyes`)

### Contenido
- Catálogo jurídico paraguayo curado y consultable sin conexión: Constitución Nacional (1992), Código Civil (Ley 1183/85), Código Procesal Civil (Ley 1337/88), Código Penal (Ley 1160/97), Código Procesal Penal (Ley 1286/98), Código del Trabajo (Ley 213/93), Ley N° 6534/2020 de Protección de Datos Personales Crediticios y precedentes relevantes de la Corte Suprema de Justicia.
- Enlaces verificados a fuentes oficiales:
  - `https://www.bacn.gov.py/leyes-paraguayas`
  - `https://www.pj.gov.py/`
  - `https://www.csj.gov.py/portal`
  - `https://www.csj.gov.py/jurisprudencia/`

### Método de uso
1. Escriba el número de artículo, ley o término jurídico en el buscador superior.
2. Filtre por fuero mediante los chips horizontales.
3. Toque una norma para desplegar su contenido completo y pulse **Consultar con IA sobre este artículo** para abrir el chat con la cita precargada, o utilice los botones de acceso directo a BACN y CSJ.

---

## 5. Módulo 3: Expedientes, CRM, Plantillas y Contratos (`Expedientes`)

*(Requiere Bóveda Judicial desbloqueada con PIN; en rol **Cliente** funciona en modo estricto de solo lectura).*

### Contenido
- **Visor de Expedientes:** búsqueda por carátula, partes, juzgado o número, y filtros por estado procesal (*Abierto, En trámite, Autos para sentencia, Apelación, Plazo urgente, Concluido*).
- **CRM de Clientes (`Clientes/CRM`):** alta, edición y eliminación de personas físicas/jurídicas, documento (C.I./R.U.C.), teléfono, correo, dirección, estado CRM y honorarios en Guaraníes.
- **Borradores IA (`Borradores IA`):** bandeja para borradores guardados desde el chat sin expediente asignado; permite editar, versionar, exportar en PDF/DOCX o vincularlos posteriormente a cualquier expediente.
- **Gestión Documental y Plantillas IA (dentro de cada causa):**
  - Carga de PDF/DOCX/TXT originales con cálculo de huella **SHA-256**.
  - Generador de escritos desde plantillas jurídicas paraguayas con precarga automática de *CLIENTE, DEMANDADO, JUZGADO, CARATULA, EXPEDIENTE_NRO y CIUDAD*, y refinamiento opcional con Gemini.
  - Editor con control de versiones (`v1, v2...`), comparación línea a línea entre versiones, restauración, aprobación profesional (*Revisado/Aprobado*) y exportación binaria **PDF** (multipágina) y **DOCX** real.
- **Analizador de Contratos con IA (`Contratos IA`):** evalúa riesgo general (*ALTO, MEDIO, BAJO*), resume hallazgos por cláusula y registra la revisión del abogado sobre texto pegado o archivos PDF/DOCX/TXT.

### Método de uso
1. Desbloquee la bóveda ingresando su PIN (inicial `1234`).
2. Abra **Clientes/CRM** para registrar a su cliente; luego pulse **`+`** para crear el expediente vinculado.
3. Toque la tarjeta del expediente y navegue por sus 4 pestañas: **Resumen**, **Documentos**, **Contratos IA** y **Consultas**.
4. Para redactar desde una plantilla, en *Documentos* pulse **Plantilla IA**, revise las variables autocompletadas y genere el borrador; posteriormente podrá aprobarlo y exportarlo a PDF o DOCX.

---

## 6. Módulo 4: Agenda de Plazos y Audiencias (`Agenda`)

*(Requiere Bóveda Judicial desbloqueada).*

### Contenido
- Registro de plazos procesales, audiencias, diligencias y vencimientos vinculados al expediente.
- Cómputo de fecha de vencimiento por **días hábiles** (excluye sábados y domingos) y cuenta regresiva actualizada automáticamente cada 60 segundos.
- Bandera de **Plazo Fatal / Perentorio (Art. 145 C.P.C.)**, alerta visual de términos críticos (≤ 3 días hábiles) y despacho automático de notificaciones locales Android.

### Método de uso
1. Pulse **`+`** para agendar una actuación, seleccione tipo de evento, expediente vinculado, días hábiles, hora y días de anticipación del aviso.
2. Pulse **Activar Avisos / Alertar** en el encabezado para conceder permiso de notificaciones (`POST_NOTIFICATIONS`) y verificar alertas pendientes.
3. Cuando cumpla una actuación, marque el ícono circular derecho para moverla a *Plazos Cumplidos* (y actualizar el porcentaje de cumplimiento en Analítica).

---

## 7. Módulo 5: Analítica BI, Exportación y Auditoría (`Analítica`)

*(Requiere Bóveda Judicial desbloqueada).*

### Contenido
- Indicadores en tiempo real: total de expedientes, clientes CRM, términos críticos, tasa de cumplimiento, honorarios totales en Gs., documentos revisados/borradores y contratos analizados.
- Distribución gráfica por Fuero y por Estado Procesal.
- **Exportación:** archivo **Excel (CSV UTF-8 con BOM)** e **Informe PDF multipágina real** con resumen de causas y agenda.
- **Estado de servicios y portales CSJ:** acceso directo a Portal CSJ, Gestión CSJ, Ingresos Judiciales y Poder Judicial.
- **Registro de Auditoría Persistente:** bitácora sincronizada en tiempo real con Firestore que registra inicios de sesión, consultas IA, verificaciones de citas, exportaciones, cambios de rol, bloqueos y validaciones MFA.

### Método de uso
1. Ingrese a **Analítica** para revisar las métricas actualizadas del estudio.
2. Pulse **Excel (CSV)** o **Informe PDF** para generar y compartir el reporte mediante el selector del sistema Android.
3. Desde la parte inferior puede abrir en cualquier momento esta **Guía Instructiva** o el **Marco Legal Integral**.

---

## 8. Módulo 6: Seguridad, Roles RBAC, Bóveda PIN y MFA

### Contenido y Método de Uso
1. Pulse el ícono de **Escudo** en la barra superior (disponible desde cualquier pantalla).
2. **Control de Acceso por Rol (RBAC):** elija entre *Abogado Titular, Asociado, Procurador* o *Cliente (Solo lectura)*. El rol *Cliente* bloquea creación, edición, aprobación y borrado tanto en la interfaz como en la capa lógica.
3. **Bóveda Judicial y Cambio de PIN:** bloquee manualmente la bóveda cuando deje el dispositivo, o elija **Cambiar PIN de Bóveda** (4 a 6 dígitos) para reemplazar el PIN inicial `1234` por uno propio almacenado con hash SHA-256 + sal aleatoria.
4. **MFA / Token TOTP Dinámico:** genere o regenere un código de 6 dígitos (ícono de actualización) e ingréselo para validar el segundo factor; cada validación queda asentada en auditoría.
5. **Derechos ARCO y Privacidad (Ley N° 6534/2020):** consulte el Marco Legal Integral o escriba directamente a `abgparanderi1@gmail.com` / WhatsApp `+595 983 649 896` (plazo legal de respuesta: 10 días hábiles).
6. **Cierre de Sesión Seguro:** al pulsar **Cerrar Sesión de Google**, se detienen lecturas activas, se limpia la caché local de Room del usuario anterior y se revoca el estado de Credential Manager.
