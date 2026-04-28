package ni.edu.uam.apppractica

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions

// ════════════════════════════════════════════════════════════════
//  ESTADO GLOBAL DEL TEMA
// ════════════════════════════════════════════════════════════════
object TemaApp {
    var oscuro by mutableStateOf(true)
}

// ════════════════════════════════════════════════════════════════
//  PALETAS DE COLOR
// ════════════════════════════════════════════════════════════════
data class Paleta(
    val fondoPrincipal: Color,
    val fondoCard: Color,
    val textoPrimario: Color,
    val textoSecundario: Color,
    val borde: Color,
    val fondoIconoSuave: Color,
    val verde: Color,
    val verdeOscuro: Color,
    val acento: Color,
    val error: Color
)

val PaletaOscura = Paleta(
    fondoPrincipal   = Color(0xFF0F172A),
    fondoCard        = Color(0xFF1E293B),
    textoPrimario    = Color(0xFFFFFFFF),
    textoSecundario  = Color(0xFF94A3B8),
    borde            = Color(0xFF334155),
    fondoIconoSuave  = Color(0xFF052E16),
    verde            = Color(0xFF22C55E),
    verdeOscuro      = Color(0xFF15803D),
    acento           = Color(0xFF4ADE80),
    error            = Color(0xFFEF4444)
)

val PaletaClara = Paleta(
    fondoPrincipal   = Color(0xFFF8FAFC),
    fondoCard        = Color(0xFFFFFFFF),
    textoPrimario    = Color(0xFF0F172A),
    textoSecundario  = Color(0xFF64748B),
    borde            = Color(0xFFE2E8F0),
    fondoIconoSuave  = Color(0xFFDCFCE7),
    verde            = Color(0xFF16A34A),
    verdeOscuro      = Color(0xFF15803D),
    acento           = Color(0xFF15803D),
    error            = Color(0xFFDC2626)
)

@Composable
fun colores(): Paleta = if (TemaApp.oscuro) PaletaOscura else PaletaClara

// ════════════════════════════════════════════════════════════════
//  VALIDACIONES
// ════════════════════════════════════════════════════════════════
object Validador {
    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.length < 3 -> "Minimo 3 caracteres"
        valor.length > 50 -> "Maximo 50 caracteres"
        !valor.all { it.isLetter() || it.isWhitespace() } -> "Solo letras y espacios"
        else -> null
    }

    fun correo(valor: String): String? {
        val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return when {
            valor.isBlank() -> "El correo es obligatorio"
            !regex.matches(valor) -> "Formato de correo invalido"
            else -> null
        }
    }

    fun password(valor: String): String? = when {
        valor.isBlank() -> "La contrasena es obligatoria"
        valor.length < 8 -> "Minimo 8 caracteres"
        !valor.any { it.isDigit() } -> "Debe incluir al menos un numero"
        !valor.any { it.isUpperCase() } -> "Debe incluir una mayuscula"
        else -> null
    }

    fun peso(valor: String): String? {
        val num = valor.toDoubleOrNull()
        return when {
            valor.isBlank() -> "Peso obligatorio"
            num == null -> "Solo numeros"
            num < 30 -> "Minimo 30 kg"
            num > 300 -> "Maximo 300 kg"
            else -> null
        }
    }

    fun altura(valor: String): String? {
        val num = valor.toIntOrNull()
        return when {
            valor.isBlank() -> "Altura obligatoria"
            num == null -> "Solo numeros enteros"
            num < 100 -> "Minimo 100 cm"
            num > 250 -> "Maximo 250 cm"
            else -> null
        }
    }

    fun fuerzaPassword(valor: String): Triple<Float, String, Color> {
        var puntos = 0
        if (valor.length >= 8) puntos++
        if (valor.any { it.isDigit() }) puntos++
        if (valor.any { it.isUpperCase() }) puntos++
        if (valor.any { it.isLowerCase() }) puntos++
        if (valor.any { !it.isLetterOrDigit() }) puntos++

        return when (puntos) {
            0, 1 -> Triple(0.2f, "Muy debil", Color(0xFFEF4444))
            2 -> Triple(0.4f, "Debil", Color(0xFFF59E0B))
            3 -> Triple(0.6f, "Aceptable", Color(0xFFEAB308))
            4 -> Triple(0.8f, "Fuerte", Color(0xFF22C55E))
            else -> Triple(1f, "Muy fuerte", Color(0xFF15803D))
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  COMPONENTE: SWITCH DE TEMA
// ════════════════════════════════════════════════════════════════
@Composable
fun BotonTema() {
    val c = colores()
    IconButton(
        onClick = { TemaApp.oscuro = !TemaApp.oscuro },
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(c.fondoIconoSuave)
    ) {
        Icon(
            if (TemaApp.oscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
            contentDescription = "Cambiar tema",
            tint = c.verde,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ════════════════════════════════════════════════════════════════
//  PANTALLA 1 — LOGIN / REGISTRO CON VALIDACIONES
// ════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(onNavegar: () -> Unit) {
    val c = colores()

    // Estados
    var nombre       by remember { mutableStateOf("") }
    var correo       by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var verPassword  by remember { mutableStateOf(false) }
    var peso         by remember { mutableStateOf("") }
    var altura       by remember { mutableStateOf("") }
    var objetivo     by remember { mutableStateOf("Perder peso") }
    val objetivos    = listOf("Perder peso", "Ganar musculo", "Mantenimiento")
    var expandido    by remember { mutableStateOf(false) }

    // Tracking de campos tocados (para no mostrar errores antes de tiempo)
    var nombreTocado    by remember { mutableStateOf(false) }
    var correoTocado    by remember { mutableStateOf(false) }
    var passwordTocado  by remember { mutableStateOf(false) }
    var pesoTocado      by remember { mutableStateOf(false) }
    var alturaTocado    by remember { mutableStateOf(false) }
    var intentoEnviar   by remember { mutableStateOf(false) }

    // Errores calculados
    val errorNombre   = if (nombreTocado || intentoEnviar) Validador.nombre(nombre) else null
    val errorCorreo   = if (correoTocado || intentoEnviar) Validador.correo(correo) else null
    val errorPassword = if (passwordTocado || intentoEnviar) Validador.password(password) else null
    val errorPeso     = if (pesoTocado || intentoEnviar) Validador.peso(peso) else null
    val errorAltura   = if (alturaTocado || intentoEnviar) Validador.altura(altura) else null

    val formularioValido = errorNombre == null && errorCorreo == null &&
            errorPassword == null && errorPeso == null && errorAltura == null &&
            nombre.isNotBlank() && correo.isNotBlank() &&
            password.isNotBlank() && peso.isNotBlank() && altura.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.fondoPrincipal)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.fondoCard)
                .padding(32.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) { BotonTema() }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.verde),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FitnessCenter, null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("FitTrack Pro", color = c.textoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Tu entrenador personal digital",
                    color = c.textoSecundario, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {

            Text("Crear cuenta", color = c.textoPrimario, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "Completa tu perfil para comenzar",
                color = c.textoSecundario, fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // ── NOMBRE ───────────────────────────────────────────
            CampoValidado(
                valor = nombre,
                onCambio = { nombre = it; nombreTocado = true },
                etiqueta = "Nombre completo",
                icono = Icons.Default.Person,
                error = errorNombre,
                exito = nombreTocado && errorNombre == null && nombre.isNotBlank()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // ── CORREO ───────────────────────────────────────────
            CampoValidado(
                valor = correo,
                onCambio = { correo = it; correoTocado = true },
                etiqueta = "Correo electronico",
                icono = Icons.Default.Email,
                error = errorCorreo,
                exito = correoTocado && errorCorreo == null && correo.isNotBlank(),
                tipoTeclado = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(12.dp))

            // ── PASSWORD ─────────────────────────────────────────
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; passwordTocado = true },
                label = { Text("Contrasena", color = c.textoSecundario) },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = c.verde) },
                trailingIcon = {
                    IconButton(onClick = { verPassword = !verPassword }) {
                        Icon(
                            if (verPassword) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            null, tint = c.textoSecundario
                        )
                    }
                },
                visualTransformation = if (verPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
                isError = errorPassword != null,
                supportingText = {
                    if (errorPassword != null) {
                        Text(errorPassword, color = c.error, fontSize = 11.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = coloresTextField(errorPassword != null)
            )

            // ── INDICADOR DE FUERZA DE PASSWORD ──────────────────
            if (password.isNotBlank()) {
                val (fuerza, etiquetaFuerza, colorFuerza) = Validador.fuerzaPassword(password)
                Column(modifier = Modifier.padding(top = 6.dp, start = 4.dp)) {
                    LinearProgressIndicator(
                        progress = { fuerza },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = colorFuerza,
                        trackColor = c.borde
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Fuerza: $etiquetaFuerza",
                        color = colorFuerza,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            FilaDivider("Datos fisicos")
            Spacer(modifier = Modifier.height(16.dp))

            // ── PESO Y ALTURA ────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoValidado(
                    valor = peso,
                    onCambio = { peso = it; pesoTocado = true },
                    etiqueta = "Peso (kg)",
                    icono = Icons.Default.MonitorWeight,
                    error = errorPeso,
                    exito = pesoTocado && errorPeso == null && peso.isNotBlank(),
                    tipoTeclado = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                CampoValidado(
                    valor = altura,
                    onCambio = { altura = it; alturaTocado = true },
                    etiqueta = "Altura (cm)",
                    icono = Icons.Default.Height,
                    error = errorAltura,
                    exito = alturaTocado && errorAltura == null && altura.isNotBlank(),
                    tipoTeclado = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // ── OBJETIVO ─────────────────────────────────────────
            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = !expandido }
            ) {
                OutlinedTextField(
                    value = objetivo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Objetivo fitness", color = c.textoSecundario) },
                    leadingIcon = { Icon(Icons.Default.Flag, null, tint = c.verde) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp),
                    colors = coloresTextField()
                )
                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false },
                    modifier = Modifier.background(c.fondoCard)
                ) {
                    objetivos.forEach { op ->
                        DropdownMenuItem(
                            text = { Text(op, color = c.textoPrimario) },
                            onClick = { objetivo = op; expandido = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── RESUMEN DE ERRORES ───────────────────────────────
            if (intentoEnviar && !formularioValido) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = c.error.copy(alpha = 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = c.error, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Corrige los errores antes de continuar",
                            color = c.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── BOTÓN ENVIAR ─────────────────────────────────────
            Button(
                onClick = {
                    intentoEnviar = true
                    nombreTocado = true
                    correoTocado = true
                    passwordTocado = true
                    pesoTocado = true
                    alturaTocado = true
                    if (formularioValido) onNavegar()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (formularioValido) c.verde else c.borde,
                    disabledContainerColor = c.borde
                )
            ) {
                Icon(
                    if (formularioValido) Icons.Default.CheckCircle
                    else Icons.Default.ArrowForward,
                    null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (formularioValido) "Crear cuenta" else "Comenzar ahora",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Ya tienes cuenta? Inicia sesion",
                color = c.verde,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  COMPONENTE: CAMPO CON VALIDACIÓN
// ════════════════════════════════════════════════════════════════
@Composable
fun CampoValidado(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String?,
    exito: Boolean,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    val c = colores()
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta, color = c.textoSecundario) },
        leadingIcon = { Icon(icono, null, tint = c.verde) },
        trailingIcon = {
            when {
                error != null -> Icon(Icons.Default.Error, null, tint = c.error)
                exito -> Icon(Icons.Default.CheckCircle, null, tint = c.verde)
                else -> null
            }
        },
        isError = error != null,
        supportingText = {
            if (error != null) {
                Text(error, color = c.error, fontSize = 11.sp)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = coloresTextField(error != null)
    )
}

// ════════════════════════════════════════════════════════════════
//  PANTALLA 2 — DASHBOARD
// ════════════════════════════════════════════════════════════════
@Composable
fun PantallaDashboard(onNavegar: () -> Unit) {
    val c = colores()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.fondoPrincipal)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.fondoCard)
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Buenos dias 💪", color = c.textoSecundario, fontSize = 13.sp)
                Text("Oscar Alvarado", color = c.textoPrimario, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            BotonTema()
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier.size(46.dp).clip(CircleShape).background(c.verde),
                contentAlignment = Alignment.Center
            ) {
                Text("OA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = c.verdeOscuro)
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Racha de 7 dias!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Completa hoy para seguir la racha", color = Color(0xFFBBF7D0), fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Hoy", color = c.textoPrimario, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaStat(Modifier.weight(1f), "🏃", "6,240", "Pasos", 0.62f)
                TarjetaStat(Modifier.weight(1f), "🔥", "480", "kcal", 0.48f)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaStat(Modifier.weight(1f), "💧", "1.8 L", "Agua", 0.72f)
                TarjetaStat(Modifier.weight(1f), "😴", "7h 20m", "Sueno", 0.85f)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Rutina de hoy", color = c.textoPrimario, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            EjercicioItem("💪", "Press de banca", "4 series x 10 reps", true)
            EjercicioItem("🦵", "Sentadillas", "4 series x 12 reps", true)
            EjercicioItem("🏋️", "Peso muerto", "3 series x 8 reps", false)
            EjercicioItem("💪", "Curl de biceps", "3 series x 15 reps", false)
            EjercicioItem("🔄", "Plancha", "3 x 45 segundos", false)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onNavegar,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.fondoCard)
            ) {
                Icon(Icons.Default.Person, null, tint = c.verde)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver mi perfil", fontSize = 15.sp, color = c.textoPrimario, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Default.ArrowForward, null, tint = c.textoSecundario)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  PANTALLA 3 — PERFIL
// ════════════════════════════════════════════════════════════════
@Composable
fun PantallaPerfil(onNavegar: () -> Unit) {
    val c = colores()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.fondoPrincipal)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().background(c.fondoCard).padding(28.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) { BotonTema() }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(c.verde),
                    contentAlignment = Alignment.Center
                ) {
                    Text("OA", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Oscar Alvarado", color = c.textoPrimario, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("oscar@uam.edu.ni", color = c.textoSecundario, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = c.verdeOscuro) {
                    Text(
                        "🏆 Ganar musculo",
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatFisico(Modifier.weight(1f), "75 kg", "Peso")
                StatFisico(Modifier.weight(1f), "178 cm", "Altura")
                StatFisico(Modifier.weight(1f), "23.7", "IMC")
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Logros", color = c.textoPrimario, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LogroCard(Modifier.weight(1f), "🔥", "7 dias", "Racha actual")
                LogroCard(Modifier.weight(1f), "💪", "48", "Entrenos")
                LogroCard(Modifier.weight(1f), "⚡", "12.4k", "kcal quemadas")
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Progreso semanal", color = c.textoPrimario, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = c.fondoCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val dias = listOf("L" to 0.9f, "M" to 0.6f, "X" to 1f, "J" to 0.4f, "V" to 0.8f, "S" to 0.3f, "D" to 0f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        dias.forEach { (dia, pct) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height((80 * pct).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (pct > 0f) c.verde else c.borde)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(dia, color = c.textoSecundario, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Configuracion", color = c.textoPrimario, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            OpcionMenu(Icons.Default.Notifications, "Notificaciones", "Recordatorios de entreno")
            OpcionMenu(Icons.Default.BarChart, "Historial completo", "Ver todos los entrenos")
            OpcionMenu(Icons.Default.Restaurant, "Plan nutricional", "Calorias y macros")
            OpcionMenu(Icons.Default.Settings, "Ajustes", "Cuenta y preferencias")

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = onNavegar,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.verde)
            ) {
                Icon(Icons.Default.Home, null, tint = c.verde)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Volver al inicio", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  COMPONENTES REUTILIZABLES
// ════════════════════════════════════════════════════════════════

@Composable
fun coloresTextField(esError: Boolean = false): TextFieldColors {
    val c = colores()
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor       = c.textoPrimario,
        unfocusedTextColor     = c.textoPrimario,
        focusedBorderColor     = if (esError) c.error else c.verde,
        unfocusedBorderColor   = if (esError) c.error else c.borde,
        errorBorderColor       = c.error,
        cursorColor            = c.verde,
        focusedContainerColor  = c.fondoCard,
        unfocusedContainerColor = c.fondoCard,
        errorContainerColor    = c.fondoCard
    )
}

@Composable
fun FilaDivider(texto: String) {
    val c = colores()
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = c.borde)
        Text(texto, color = c.textoSecundario, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp))
        HorizontalDivider(modifier = Modifier.weight(1f), color = c.borde)
    }
}

@Composable
fun TarjetaStat(modifier: Modifier, icono: String, valor: String, etiqueta: String, progreso: Float) {
    val c = colores()
    Card(modifier = modifier, shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = c.fondoCard)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(icono, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(valor, color = c.textoPrimario, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(etiqueta, color = c.textoSecundario, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = c.verde,
                trackColor = c.borde
            )
        }
    }
}

@Composable
fun EjercicioItem(icono: String, nombre: String, detalle: String, terminado: Boolean) {
    val c = colores()
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (terminado) c.fondoIconoSuave else c.fondoCard
        )
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icono, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(nombre, color = c.textoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(detalle, color = c.textoSecundario, fontSize = 12.sp)
            }
            if (terminado) {
                Icon(Icons.Default.CheckCircle, null, tint = c.verde, modifier = Modifier.size(22.dp))
            } else {
                Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(c.borde))
            }
        }
    }
}

@Composable
fun StatFisico(modifier: Modifier, valor: String, etiqueta: String) {
    val c = colores()
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = c.fondoCard)) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor, color = c.verde, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(etiqueta, color = c.textoSecundario, fontSize = 11.sp)
        }
    }
}

@Composable
fun LogroCard(modifier: Modifier, icono: String, valor: String, etiqueta: String) {
    val c = colores()
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = c.fondoCard)) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icono, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(valor, color = c.textoPrimario, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(etiqueta, color = c.textoSecundario, fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun OpcionMenu(icono: ImageVector, titulo: String, subtitulo: String) {
    val c = colores()
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = c.fondoCard)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(c.fondoIconoSuave),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, null, tint = c.verde, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, color = c.textoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitulo, color = c.textoSecundario, fontSize = 11.sp)
            }
            Icon(Icons.Default.KeyboardArrowRight, null, tint = c.textoSecundario)
        }
    }
}