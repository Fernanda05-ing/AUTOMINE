package com.automine.notificaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.automine.common.Fmt;
import com.automine.common.MailService;
import com.automine.common.MailService.Correo;
import com.automine.common.ParametroService;
import com.automine.common.Roles;
import com.automine.config.AppProperties;
import com.automine.empleados.Empleado;
import com.automine.inventario.Maquinaria;
import com.automine.inventario.Producto;
import com.automine.security.Usuario;
import com.automine.security.UsuarioRepository;

import lombok.RequiredArgsConstructor;

/**
 * Avisos por correo de los eventos del negocio. Se apagan con el parametro
 * NOTIFICACIONES_CORREO = 0. Los correos de cuenta (bienvenida, recuperacion)
 * se envian siempre.
 */
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final MailService mail;
    private final UsuarioRepository usuarios;
    private final ParametroService parametros;
    private final Producto.Repo productos;
    private final Maquinaria.Repo maquinas;
    private final AppProperties props;
    private final com.automine.push.PushService push;

    // ------------------------------ Cuenta ------------------------------

    public void bienvenida(String email, String nombre, String passwordTemporal) {
        mail.enviar(email, Correo.de("Active su cuenta de AUTOMINE", "Hola, " + primerNombre(nombre),
                "Activar mi cuenta", props.publicUrl() + "/login",
                "Se creó su cuenta en AUTOMINE, la plataforma de gestión de la empresa.",
                "Usuario: " + email + "\nContraseña temporal: " + passwordTemporal,
                "Al ingresar por primera vez el sistema le pedirá crear una contraseña personal. "
                        + "También puede usar la aplicación móvil con los mismos datos."));
    }

    public void recuperacion(String email, String nombre, String enlace) {
        mail.enviar(email, Correo.de("Recuperación de contraseña", "Restablezca su contraseña",
                "Crear nueva contraseña", enlace,
                "Hola, " + primerNombre(nombre) + ". Recibimos una solicitud para restablecer su contraseña de AUTOMINE.",
                "El enlace es válido durante 30 minutos. Si usted no hizo la solicitud, ignore este mensaje: "
                        + "su contraseña actual sigue funcionando."));
    }

    /** Aviso de seguridad: si la persona no hizo el cambio, puede reaccionar. */
    public void passwordCambiada(String email, String nombre) {
        mail.enviar(email, Correo.de("Su contraseña de AUTOMINE fue cambiada", "Contraseña actualizada",
                "Ingresar a AUTOMINE", props.publicUrl() + "/login",
                "Hola, " + primerNombre(nombre) + ". La contraseña de su cuenta se cambió correctamente.",
                "Si usted no hizo este cambio, recupere su contraseña de inmediato y avise al administrador."));
    }

    /** Aviso de seguridad cada vez que alguien entra a la cuenta. */
    public void inicioSesion(String email, String nombre, String medio, String ip, String equipo) {
        String cuando = java.time.ZonedDateTime.now(java.time.ZoneId.of("America/Bogota"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' hh:mm a"));
        mail.enviar(email, Correo.de("Nuevo inicio de sesión en AUTOMINE", "Se inició sesión en su cuenta",
                "Ingresar a AUTOMINE", props.publicUrl() + "/login",
                "Hola, " + primerNombre(nombre) + ". Se inició sesión en su cuenta de AUTOMINE " + medio
                        + " el " + cuando + ".",
                "Dirección IP: " + (ip == null ? "desconocida" : ip) + "\nEquipo: " + (equipo == null ? "desconocido" : equipo),
                "Si fue usted, no tiene que hacer nada. Si no lo reconoce, cambie su contraseña de inmediato y avise al administrador."));
    }

    /** El administrador asigno una contrasena temporal a la cuenta. */
    public void passwordRestablecida(String email, String nombre, String passwordTemporal) {
        mail.enviar(email, Correo.de("Nueva contraseña temporal de AUTOMINE", "Su contraseña fue restablecida",
                "Ingresar a AUTOMINE", props.publicUrl() + "/login",
                "Hola, " + primerNombre(nombre) + ". El administrador le asignó una contraseña temporal.",
                "Usuario: " + email + "\nContraseña temporal: " + passwordTemporal,
                "Al ingresar el sistema le pedirá crear una contraseña personal."));
    }

    /** Aviso de chat, sin el contenido del mensaje. */
    public void mensajeNuevo(String email, String nombre, String remitente) {
        if (!activas()) {
            return;
        }
        mail.enviar(email, Correo.de("Tiene un mensaje nuevo de " + remitente, "Tiene un mensaje nuevo",
                "Ver mensaje", props.publicUrl() + "/mensajes",
                "Hola, " + primerNombre(nombre) + ". " + remitente + " le escribió en el chat de AUTOMINE."));
    }

    // ------------------------------ Negocio ------------------------------

    public void accidenteReportado(String tipo, String gravedad, String lugar, String trabajador, String descripcion) {
        if (!activas()) {
            return;
        }
        String titulo = ("ACCIDENTE".equals(tipo) ? "Accidente" : "Incidente") + " reportado: " + gravedad.toLowerCase();
        Correo c = Correo.de("SG-SST: " + titulo, titulo, "Ver en SG-SST", props.publicUrl() + "/sgsst",
                "Lugar: " + lugar + (trabajador == null ? "" : "\nTrabajador: " + trabajador),
                descripcion,
                "Registre la investigación y las acciones correctivas en el módulo SG-SST.");
        aRoles(c, Roles.SGSST, Roles.GERENTE);
    }

    public void nominaPorAprobar(int anio, int mes, int liquidaciones, BigDecimal neto) {
        if (!activas()) {
            return;
        }
        Correo c = Correo.de("Nómina de " + Fmt.mes(mes) + " " + anio + " lista para aprobar",
                "Nómina pendiente de aprobación", "Revisar nómina", props.publicUrl() + "/nomina",
                "Se liquidó la nómina de " + Fmt.mes(mes) + " " + anio + ": " + liquidaciones + " empleados por "
                        + Fmt.money(neto) + " netos.",
                "Revise las novedades y apruébela para habilitar las consignaciones.");
        aRoles(c, Roles.CONTADOR);
    }

    /** A cada empleado del periodo: su desprendible ya esta disponible. */
    public void nominaAprobada(int anio, int mes, List<Empleado> empleados) {
        empleados.forEach(e -> push.aEmpleado(e.getId(), "Desprendible de " + Fmt.mes(mes) + " disponible",
                "Ya puede consultar su pago de nómina de " + Fmt.mes(mes) + " " + anio + ".", "pagos"));
        if (!activas()) {
            return;
        }
        for (Empleado e : empleados) {
            mail.enviar(correoDe(e), Correo.de("Su desprendible de " + Fmt.mes(mes) + " está disponible",
                    "Desprendible de " + Fmt.mes(mes) + " " + anio, "Ver mis pagos", props.publicUrl() + "/mi-portal",
                    "Hola, " + e.getNombres() + ". La nómina de " + Fmt.mes(mes) + " " + anio
                            + " fue aprobada. Ya puede consultar y descargar su desprendible de pago.",
                    "También lo encuentra en la aplicación móvil AUTOMINE, en la sección Mis pagos."));
        }
    }

    public void pagoAprobado(Empleado e, BigDecimal valor, String banco, String cuenta, LocalDate fecha, String referencia) {
        push.aEmpleado(e.getId(), "Pago consignado", "Se consignaron " + Fmt.money(valor) + " en su cuenta " + banco + ".", "pagos");
        if (!activas()) {
            return;
        }
        mail.enviar(correoDe(e), Correo.de("Pago consignado: " + Fmt.money(valor), "Su pago fue consignado",
                "Ver mis pagos", props.publicUrl() + "/mi-portal",
                "Hola, " + e.getNombres() + ". Se consignó su pago de nómina.",
                "Valor: " + Fmt.money(valor) + "\nBanco: " + banco + " " + cuenta + "\nFecha: " + Fmt.date(fecha)
                        + "\nReferencia: " + referencia));
    }

    /** A SG-SST y Talento Humano: hay una incapacidad por revisar. */
    public void incapacidadRegistrada(com.automine.incapacidades.Incapacidad i) {
        if (!activas()) {
            return;
        }
        Empleado e = i.getEmpleado();
        Correo c = Correo.de("Incapacidad por revisar: " + e.getNombreCompleto(), "Nueva incapacidad registrada",
                "Revisar incapacidad", props.publicUrl() + "/incapacidades",
                "Trabajador: " + e.getNombreCompleto() + " (" + e.getCedula() + ")\nTipo: " + etiqueta(i.getTipo())
                        + "\nDel " + Fmt.date(i.getFechaInicio()) + " al " + Fmt.date(i.getFechaFin()) + " ("
                        + i.getDias() + " días)",
                "Revise el certificado adjunto y apruebe o rechace la incapacidad en AUTOMINE.");
        aRoles(c, Roles.SGSST, Roles.RRHH);
    }

    /** Al trabajador: su incapacidad fue aprobada o rechazada. */
    public void incapacidadRevisada(com.automine.incapacidades.Incapacidad i) {
        push.aEmpleado(i.getEmpleado().getId(), "Incapacidad " + i.getEstado().toLowerCase(),
                com.automine.incapacidades.Incapacidad.APROBADA.equals(i.getEstado()) ? "Su incapacidad fue aprobada."
                        : "Revise el motivo y suba de nuevo el certificado: " + i.getMotivoRechazo(), "novedades");
        if (!activas()) {
            return;
        }
        Empleado e = i.getEmpleado();
        boolean aprobada = com.automine.incapacidades.Incapacidad.APROBADA.equals(i.getEstado());
        String periodo = "del " + Fmt.date(i.getFechaInicio()) + " al " + Fmt.date(i.getFechaFin());
        mail.enviar(correoDe(e), Correo.de(
                aprobada ? "Su incapacidad fue aprobada" : "Su incapacidad necesita corrección",
                aprobada ? "Incapacidad aprobada" : "Incapacidad rechazada", "Ver mis incapacidades",
                props.publicUrl() + "/incapacidades",
                "Hola, " + e.getNombres() + ". Su incapacidad " + periodo + " fue "
                        + (aprobada ? "aprobada y se tendrá en cuenta en su nómina." : "rechazada."),
                aprobada ? "No necesita hacer nada más."
                        : "Motivo: " + i.getMotivoRechazo()
                                + "\nPuede subir de nuevo el certificado desde AUTOMINE (web o aplicación móvil)."));
    }

    /** A Talento Humano: hay una solicitud de vacaciones. */
    public void vacacionesSolicitadas(com.automine.prestaciones.Vacacion v) {
        if (!activas()) {
            return;
        }
        Empleado e = v.getEmpleado();
        Correo c = Correo.de("Solicitud de vacaciones: " + e.getNombreCompleto(), "Nueva solicitud de vacaciones",
                "Revisar solicitud", props.publicUrl() + "/vacaciones",
                "Trabajador: " + e.getNombreCompleto() + " (" + e.getCedula() + ")\n" + v.getDiasHabiles()
                        + " días hábiles: del " + Fmt.date(v.getFechaInicio()) + " al " + Fmt.date(v.getFechaFin())
                        + "\nRegresa el " + Fmt.date(v.getFechaRegreso()),
                "Apruebe o rechace la solicitud en AUTOMINE.");
        aRoles(c, Roles.RRHH);
    }

    /** Al trabajador: respuesta a su solicitud de vacaciones. */
    public void vacacionesRevisadas(com.automine.prestaciones.Vacacion v) {
        push.aEmpleado(v.getEmpleado().getId(), "Vacaciones " + v.getEstado().toLowerCase(),
                com.automine.prestaciones.Vacacion.APROBADA.equals(v.getEstado())
                        ? "Del " + Fmt.date(v.getFechaInicio()) + " al " + Fmt.date(v.getFechaFin()) + ". Regresa el " + Fmt.date(v.getFechaRegreso()) + "."
                        : "Motivo: " + v.getMotivoRechazo(), "novedades");
        if (!activas()) {
            return;
        }
        Empleado e = v.getEmpleado();
        boolean ok = com.automine.prestaciones.Vacacion.APROBADA.equals(v.getEstado());
        mail.enviar(correoDe(e), Correo.de(ok ? "Sus vacaciones fueron aprobadas" : "Su solicitud de vacaciones fue rechazada",
                ok ? "Vacaciones aprobadas" : "Vacaciones rechazadas", "Ver mis vacaciones", props.publicUrl() + "/vacaciones",
                "Hola, " + e.getNombres() + ". " + (ok
                        ? "Disfrute sus " + v.getDiasHabiles() + " días hábiles de vacaciones del " + Fmt.date(v.getFechaInicio())
                                + " al " + Fmt.date(v.getFechaFin()) + ". Debe regresar el " + Fmt.date(v.getFechaRegreso()) + "."
                        : "Su solicitud de vacaciones desde el " + Fmt.date(v.getFechaInicio()) + " fue rechazada."),
                ok ? "El pago de las vacaciones se incluye en la nómina del mes." : "Motivo: " + v.getMotivoRechazo()));
    }

    /** A SG-SST: examenes medicos vencidos, por vencer o faltantes. */
    public void examenesPendientes(List<String> lineas) {
        if (!activas() || lineas.isEmpty()) {
            return;
        }
        Correo c = Correo.de("Exámenes médicos pendientes (" + lineas.size() + ")", "Evaluaciones médicas por gestionar",
                "Ver salud ocupacional", props.publicUrl() + "/salud",
                String.join("\n", lineas.size() > 40 ? lineas.subList(0, 40) : lineas)
                        + (lineas.size() > 40 ? "\n... y " + (lineas.size() - 40) + " más" : ""),
                "Programe las evaluaciones con la IPS y registre el concepto de aptitud en AUTOMINE.");
        aRoles(c, Roles.SGSST);
    }

    /** A almacen, supervision y SG-SST: un equipo quedo NO APTO en la inspeccion preoperacional. */
    public void equipoNoApto(String equipo, String inspector, List<String> fallas) {
        if (!activas()) {
            return;
        }
        Correo c = Correo.de("Equipo NO APTO: " + equipo, "Equipo fuera de operación", "Ver inspecciones",
                props.publicUrl() + "/inspecciones",
                "La inspección preoperacional de " + equipo + " (por " + inspector + ") encontró fallas críticas:\n"
                        + String.join("\n", fallas),
                "El equipo quedó en mantenimiento. No debe operarse hasta corregir las fallas.");
        aRoles(c, Roles.ALMACENISTA, Roles.SUPERVISOR, Roles.SGSST);
    }

    private static String etiqueta(String codigo) {
        String t = codigo.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    /** Resumen diario (6:30 a. m.) de stock bajo y mantenimientos proximos para almacen. */
    @Scheduled(cron = "0 30 6 * * *", zone = "America/Bogota")
    @Transactional(readOnly = true)
    public void resumenDiarioAlmacen() {
        if (!activas()) {
            return;
        }
        List<Producto> bajos = productos.bajoStock();
        List<Maquinaria> mant = maquinas.mantenimientoProximo(LocalDate.now().plusDays(7));
        if (bajos.isEmpty() && mant.isEmpty()) {
            return;
        }
        StringBuilder stock = new StringBuilder();
        bajos.forEach(p -> stock.append("• ").append(p.getNombre()).append(": ").append(Fmt.num(p.getCantidad()))
                .append(' ').append(p.getUnidad()).append(" (mínimo ").append(Fmt.num(p.getStockMinimo())).append(")\n"));
        StringBuilder maq = new StringBuilder();
        mant.forEach(m -> maq.append("• ").append(m.getCodigo()).append(' ').append(m.getNombre()).append(": ")
                .append(Fmt.date(m.getProximoMantenimiento())).append('\n'));
        Correo c = Correo.de("Alertas de inventario y maquinaria", "Resumen diario de alertas", "Abrir inventario",
                props.publicUrl() + "/inventario",
                bajos.isEmpty() ? "Sin productos bajo el stock mínimo." : "Productos bajo el stock mínimo:\n" + stock.toString().trim(),
                mant.isEmpty() ? "Sin mantenimientos en los próximos 7 días."
                        : "Mantenimientos vencidos o en los próximos 7 días:\n" + maq.toString().trim());
        aRoles(c, Roles.ALMACENISTA, Roles.ADMIN);
    }

    /** Aviso generico a un trabajador (correo y celular) sobre algo que le paso en AUTOMINE. */
    public void alEmpleado(Empleado e, String asunto, String titulo, String ruta, String... parrafos) {
        if (e == null || !activas()) {
            return;
        }
        push.aEmpleado(e.getId(), asunto, parrafos.length > 0 ? parrafos[0] : titulo, "inicio");
        String destino = correoDe(e);
        if (destino == null) {
            return;
        }
        String[] cuerpo = new String[parrafos.length + 1];
        cuerpo[0] = "Hola, " + e.getNombres() + ".";
        System.arraycopy(parrafos, 0, cuerpo, 1, parrafos.length);
        mail.enviar(destino, Correo.de(asunto, titulo, "Abrir AUTOMINE", props.publicUrl() + ruta, cuerpo));
    }

    // ------------------------------ Utilidades ------------------------------

    /** Mientras se cargan datos de demostracion no se envian correos de negocio. */
    private static volatile boolean suspendidas = false;

    public static void suspender(boolean valor) {
        suspendidas = valor;
        com.automine.push.PushService.suspender(valor);
    }

    private boolean activas() {
        if (suspendidas) {
            return false;
        }
        try {
            return parametros.decimal("NOTIFICACIONES_CORREO").signum() > 0;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private void aRoles(Correo c, String... roles) {
        Set<String> destinos = new LinkedHashSet<>();
        usuarios.findByRolCodigoInAndEstado(List.of(roles), Usuario.ACTIVO).forEach(u -> destinos.add(u.getEmail()));
        if (destinos.isEmpty()) {
            log.debug("Sin destinatarios para '{}'", c.asunto());
        }
        destinos.forEach(d -> mail.enviar(d, c));
    }

    private String correoDe(Empleado e) {
        if (e.getEmail() != null && !e.getEmail().isBlank()) {
            return e.getEmail();
        }
        return usuarios.findFirstByEmpleadoId(e.getId()).map(Usuario::getEmail).orElse(null);
    }

    private static String primerNombre(String nombre) {
        return nombre == null ? "" : nombre.trim().split("\\s+")[0];
    }
}
