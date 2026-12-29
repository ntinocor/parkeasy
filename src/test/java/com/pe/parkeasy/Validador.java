package com.pe.parkeasy;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.yaml.snakeyaml.Yaml;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Validador del taller ParkEasy (SDD + Agentes). No arranca la aplicacion:
 * revisa el codigo por reflexion y los artefactos de OpenSpec en disco.
 * Ejecutar: mvn -q test -Dtest=Validador
 */
class Validador {

    record Check(String id, String desc, int pts) {}

    interface Prueba { String run() throws Exception; }

    static final String P = "com.pe.parkeasy.";
    static final Path RAIZ = Paths.get("").toAbsolutePath();
    static int total;

    static void verificar(Check c, Prueba prueba) {
        String motivo;
        try {
            motivo = prueba.run();
        } catch (Throwable t) {
            Throwable causa = t instanceof InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            motivo = causa.getClass().getSimpleName() + (causa.getMessage() == null ? "" : ": " + causa.getMessage());
        }
        if (motivo == null) {
            total += c.pts();
            System.out.printf("  OK  %-7s %-62s +%d%n", c.id(), c.desc(), c.pts());
        } else {
            System.out.printf("  XX  %-7s %-62s  0  (%s)%n", c.id(), c.desc(), motivo);
        }
    }

    @Test
    void validar() {
        total = 0;
        System.out.println();
        System.out.println("== Validador ParkEasy - SDD + Agentes ==");
        rn1();
        rn2();
        rn3();
        rn4();
        System.out.printf("%nPUNTAJE: %d / 20%n%n", total);
    }

    // ------------------------------------------------------------ RN-1
    void rn1() {
        System.out.println("RN-1 - Configuracion de tarifas");
        verificar(new Check("RN-1.a", "ParkingProperties: precioHora, descuentoAbonado, maximoDiario BigDecimal", 1), () -> {
            Class<?> c = Class.forName(P + "infrastructure.config.ParkingProperties");
            for (String f : List.of("precioHora", "descuentoAbonado", "maximoDiario")) {
                if (!c.getDeclaredField(f).getType().equals(BigDecimal.class)) return f + " no es BigDecimal";
            }
            return null;
        });
        verificar(new Check("RN-1.b", "@ConfigurationProperties(prefix = \"parking\")", 2), () -> {
            ConfigurationProperties cp = Class.forName(P + "infrastructure.config.ParkingProperties")
                    .getAnnotation(ConfigurationProperties.class);
            if (cp == null) return "falta @ConfigurationProperties en ParkingProperties";
            String prefijo = cp.prefix().isEmpty() ? cp.value() : cp.prefix();
            return "parking".equals(prefijo) ? null : "el prefijo es \"" + prefijo + "\", se esperaba \"parking\"";
        });
        verificar(new Check("RN-1.c", "application.yml: parking 2.50 - 0.20 - 15.00", 1), () -> {
            Path yml = RAIZ.resolve("src/main/resources/application.yml");
            Map<String, Object> raiz;
            try (InputStream in = Files.newInputStream(yml)) {
                raiz = new Yaml().load(in);
            }
            Object p = raiz == null ? null : raiz.get("parking");
            if (!(p instanceof Map<?, ?> parking)) return "falta el bloque parking en application.yml";
            String[][] esperado = {{"precio-hora", "precioHora", "2.50"}, {"descuento-abonado", "descuentoAbonado", "0.20"},
                    {"maximo-diario", "maximoDiario", "15.00"}};
            for (String[] e : esperado) {
                Object v = parking.containsKey(e[0]) ? parking.get(e[0]) : parking.get(e[1]);
                if (v == null) return "falta parking." + e[0];
                if (new BigDecimal(String.valueOf(v)).compareTo(new BigDecimal(e[2])) != 0) {
                    return "parking." + e[0] + " = " + v + ", se esperaba " + e[2];
                }
            }
            return null;
        });
        verificar(new Check("RN-1.d", "domain/ no importa Spring ni Jakarta", 1), () -> {
            Path dominio = RAIZ.resolve("src/main/java/com/pe/parkeasy/domain");
            try (Stream<Path> s = Files.walk(dominio)) {
                List<String> malos = s.filter(f -> f.toString().endsWith(".java")).filter(f -> {
                    try {
                        return Files.readAllLines(f).stream().anyMatch(l -> l.startsWith("import org.springframework")
                                || l.startsWith("import jakarta"));
                    } catch (Exception e) {
                        return true;
                    }
                }).map(f -> f.getFileName().toString()).collect(Collectors.toList());
                return malos.isEmpty() ? null : "importa framework: " + malos;
            }
        });
    }

    // ------------------------------------------------------------ RN-2
    Object detalle(String id, long min, boolean abonado, String importe) throws Exception {
        Class<?> d = Class.forName(P + "domain.model.TicketDetalle");
        return d.getConstructor(String.class, long.class, boolean.class, BigDecimal.class)
                .newInstance(id, min, abonado, new BigDecimal(importe));
    }

    Object casoDeUso(Object respuesta, boolean lanzar) throws Exception {
        Class<?> uc = Class.forName(P + "domain.port.in.ConsultarTicketUseCase");
        Class<?> exc = Class.forName(P + "domain.exception.TicketNoEncontradoException");
        return Proxy.newProxyInstance(uc.getClassLoader(), new Class<?>[]{uc}, (proxy, m, args) -> {
            if (m.getName().equals("consultar")) {
                if (lanzar) throw (Throwable) exc.getConstructor(String.class).newInstance(args[0]);
                return respuesta;
            }
            if (m.getName().equals("toString")) return "fake";
            if (m.getName().equals("hashCode")) return 0;
            return proxy == args[0];
        });
    }

    Method metodoGet(Class<?> c) {
        return Arrays.stream(c.getDeclaredMethods()).filter(m -> m.isAnnotationPresent(GetMapping.class)).findFirst().orElse(null);
    }

    Object controlador(Object uc) throws Exception {
        Class<?> c = Class.forName(P + "infrastructure.adapter.in.rest.TicketController");
        Class<?> ucType = Class.forName(P + "domain.port.in.ConsultarTicketUseCase");
        Constructor<?> k = c.getDeclaredConstructor(ucType);
        k.setAccessible(true);
        return k.newInstance(uc);
    }

    void rn2() {
        System.out.println("RN-2 - Consulta de ticket y error 404");
        verificar(new Check("RN-2.a", "@RestController + @RequestMapping(\"/api/tickets\") + @GetMapping(\"/{id}\")", 1), () -> {
            Class<?> c = Class.forName(P + "infrastructure.adapter.in.rest.TicketController");
            if (!c.isAnnotationPresent(RestController.class)) return "falta @RestController en TicketController";
            RequestMapping rm = c.getAnnotation(RequestMapping.class);
            if (rm == null) return "falta @RequestMapping en TicketController";
            List<String> rutas = Stream.concat(Arrays.stream(rm.value()), Arrays.stream(rm.path())).toList();
            if (!rutas.contains("/api/tickets")) return "@RequestMapping debe ser \"/api/tickets\", hay " + rutas;
            Method m = metodoGet(c);
            if (m == null) return "no hay metodo con @GetMapping";
            GetMapping g = m.getAnnotation(GetMapping.class);
            List<String> sub = Stream.concat(Arrays.stream(g.value()), Arrays.stream(g.path())).toList();
            return sub.contains("/{id}") ? null : "@GetMapping debe ser \"/{id}\", hay " + sub;
        });
        verificar(new Check("RN-2.b", "@PathVariable(\"id\") con nombre explicito", 1), () -> {
            Method m = metodoGet(Class.forName(P + "infrastructure.adapter.in.rest.TicketController"));
            if (m == null) return "no hay metodo con @GetMapping";
            for (Parameter p : m.getParameters()) {
                PathVariable pv = p.getAnnotation(PathVariable.class);
                if (pv != null) {
                    String n = pv.value().isEmpty() ? pv.name() : pv.value();
                    return "id".equals(n) ? null : "usa @PathVariable(\"id\"), no @PathVariable sin nombre";
                }
            }
            return "el parametro no tiene @PathVariable";
        });
        verificar(new Check("RN-2.c", "T-001 -> 200 {id, duracionMinutos, abonado, importe}; no captura el 404", 1), () -> {
            Object ctl = controlador(casoDeUso(detalle("T-001", 90, false, "5.00"), false));
            Method m = metodoGet(ctl.getClass());
            if (m == null) return "no hay metodo con @GetMapping";
            m.setAccessible(true);
            Object r = m.invoke(ctl, "T-001");
            Object cuerpo = r;
            if (r instanceof ResponseEntity<?> re) {
                if (re.getStatusCode().value() != 200) return "responde " + re.getStatusCode().value() + ", se esperaba 200";
                cuerpo = re.getBody();
            }
            String json = new ObjectMapper().findAndRegisterModules().writeValueAsString(cuerpo);
            for (String parte : List.of("\"id\":\"T-001\"", "\"duracionMinutos\":90", "\"abonado\":false", "\"importe\":5.00")) {
                if (!json.contains(parte)) return "el JSON no tiene " + parte + ": " + json;
            }
            Object ctl404 = controlador(casoDeUso(null, true));
            try {
                Object r404 = m.invoke(ctl404, "T-999");
                return "el controlador captura la excepcion (devolvio " + r404 + "); dejala pasar al manejador";
            } catch (InvocationTargetException e) {
                return e.getCause().getClass().getSimpleName().equals("TicketNoEncontradoException") ? null
                        : "lanzo " + e.getCause().getClass().getSimpleName();
            }
        });
        verificar(new Check("RN-2.d", "GlobalExceptionHandler @RestControllerAdvice + @ExceptionHandler", 1), () -> {
            Class<?> h = Class.forName(P + "infrastructure.adapter.in.rest.GlobalExceptionHandler");
            if (!h.isAnnotationPresent(RestControllerAdvice.class)) return "falta @RestControllerAdvice";
            return manejador(h) == null ? "no hay @ExceptionHandler(TicketNoEncontradoException.class) que devuelva ProblemDetail" : null;
        });
        verificar(new Check("RN-2.e", "ProblemDetail 404 - \"Ticket no encontrado\" - detalle con el id", 1), () -> {
            Class<?> h = Class.forName(P + "infrastructure.adapter.in.rest.GlobalExceptionHandler");
            Method m = manejador(h);
            if (m == null) return "no hay manejador para TicketNoEncontradoException";
            Object ex = Class.forName(P + "domain.exception.TicketNoEncontradoException").getConstructor(String.class).newInstance("T-999");
            Object[] args = Arrays.stream(m.getParameterTypes()).map(t -> t.isInstance(ex) ? ex : null).toArray();
            Constructor<?> k = h.getDeclaredConstructor();
            k.setAccessible(true);
            m.setAccessible(true);
            Object r = m.invoke(k.newInstance(), args);
            if (r instanceof ResponseEntity<?> re) r = re.getBody();
            if (!(r instanceof ProblemDetail pd)) return "no devuelve ProblemDetail";
            if (pd.getStatus() != 404) return "estado " + pd.getStatus() + ", se esperaba 404";
            if (!"Ticket no encontrado".equals(pd.getTitle())) return "title \"" + pd.getTitle() + "\", se esperaba \"Ticket no encontrado\"";
            return pd.getDetail() != null && pd.getDetail().contains("T-999") ? null : "el detail no incluye el id T-999";
        });
    }

    Method manejador(Class<?> h) throws Exception {
        Class<?> exc = Class.forName(P + "domain.exception.TicketNoEncontradoException");
        for (Method m : h.getDeclaredMethods()) {
            ExceptionHandler eh = m.getAnnotation(ExceptionHandler.class);
            if (eh == null) continue;
            boolean cubre = Arrays.asList(eh.value()).contains(exc)
                    || (eh.value().length == 0 && Arrays.asList(m.getParameterTypes()).contains(exc));
            boolean tipo = ProblemDetail.class.isAssignableFrom(m.getReturnType()) || ResponseEntity.class.isAssignableFrom(m.getReturnType());
            if (cubre && tipo) return m;
        }
        return null;
    }

    // ------------------------------------------------------------ RN-3
    BigDecimal calcular(long minutos, boolean abonado) throws Exception {
        Class<?> c = Class.forName(P + "domain.model.CalculadoraTarifa");
        Object calc = c.getConstructor(BigDecimal.class, BigDecimal.class, BigDecimal.class)
                .newInstance(new BigDecimal("2.50"), new BigDecimal("0.20"), new BigDecimal("15.00"));
        return (BigDecimal) c.getMethod("calcular", long.class, boolean.class).invoke(calc, minutos, abonado);
    }

    Prueba caso(long minutos, boolean abonado, String esperado) {
        return () -> {
            BigDecimal r = calcular(minutos, abonado);
            if (r == null) return "devuelve null";
            if (r.compareTo(new BigDecimal(esperado)) != 0) return "devuelve " + r + ", se esperaba " + esperado;
            return r.scale() == 2 ? null : "devuelve " + r + ": deben ser 2 decimales (" + esperado + ")";
        };
    }

    void rn3() {
        System.out.println("RN-3 - Calculo de la tarifa");
        verificar(new Check("RN-3.a", "90 min sin abono -> 5.00 (2 horas cobradas)", 2), caso(90, false, "5.00"));
        verificar(new Check("RN-3.b", "60 min con abono -> 2.00 (descuento 20 %)", 2), caso(60, true, "2.00"));
        verificar(new Check("RN-3.c", "600 min sin abono -> 15.00 (tope diario)", 1), caso(600, false, "15.00"));
    }

    // ------------------------------------------------------------ RN-4
    static String leer(Path p) throws Exception {
        return Files.readString(p);
    }

    List<Path> archivados() throws Exception {
        Path arch = RAIZ.resolve("openspec/changes/archive");
        if (!Files.isDirectory(arch)) return List.of();
        try (Stream<Path> s = Files.list(arch)) {
            return s.filter(Files::isDirectory)
                    .filter(d -> Files.exists(d.resolve("proposal.md")) && Files.exists(d.resolve("design.md"))
                            && Files.exists(d.resolve("tasks.md")))
                    .sorted().toList();
        }
    }

    List<Path> specsPrincipales() throws Exception {
        Path specs = RAIZ.resolve("openspec/specs");
        if (!Files.isDirectory(specs)) return List.of();
        try (Stream<Path> s = Files.walk(specs)) {
            return s.filter(f -> f.getFileName().toString().equals("spec.md")).toList();
        }
    }

    static int contar(String texto, String patron) {
        return texto.split(java.util.regex.Pattern.quote(patron), -1).length - 1;
    }

    void rn4() {
        System.out.println("RN-4 - Trazabilidad SDD con OpenSpec");
        verificar(new Check("RN-4.a", "ISSUES.md con issues CONFIRMADO", 1), () -> {
            Path issues = RAIZ.resolve("ISSUES.md");
            if (!Files.exists(issues)) return "falta ISSUES.md en la raiz (lo crea el agente Discovery)";
            return leer(issues).contains("CONFIRMADO") ? null : "ISSUES.md no tiene ningun issue CONFIRMADO";
        });
        verificar(new Check("RN-4.b", "cambio archivado con proposal, design y tasks", 1), () ->
                archivados().isEmpty() ? "no hay cambio en openspec/changes/archive/ (falta /openspec-archive-change)" : null);
        verificar(new Check("RN-4.c", "tasks.md del cambio archivado: todas las tareas [x]", 1), () -> {
            List<Path> a = archivados();
            if (a.isEmpty()) return "no hay cambio archivado";
            String tareas = leer(a.get(a.size() - 1).resolve("tasks.md"));
            int hechas = contar(tareas, "- [x]");
            int pendientes = contar(tareas, "- [ ]");
            if (pendientes > 0) return pendientes + " tareas sin marcar en tasks.md";
            return hechas >= 3 ? null : "tasks.md tiene " + hechas + " tareas: se esperaban al menos 3";
        });
        verificar(new Check("RN-4.d", "openspec/specs/: >= 2 Requirement y >= 4 Scenario", 1), () -> {
            List<Path> specs = specsPrincipales();
            if (specs.isEmpty()) return "no hay specs en openspec/specs/ (elige Sync now al archivar)";
            StringBuilder sb = new StringBuilder();
            for (Path s : specs) sb.append(leer(s)).append('\n');
            int req = contar(sb.toString(), "### Requirement:");
            int esc = contar(sb.toString(), "#### Scenario:");
            return req >= 2 && esc >= 4 ? null : "hay " + req + " Requirement y " + esc + " Scenario";
        });
        verificar(new Check("RN-4.e", "las specs cubren el abonado y el ticket inexistente (404)", 1), () -> {
            StringBuilder sb = new StringBuilder();
            for (Path s : specsPrincipales()) sb.append(leer(s)).append('\n');
            String t = sb.toString().toLowerCase();
            if (t.isBlank()) return "no hay specs";
            if (!t.contains("abonado")) return "ningun escenario menciona al abonado";
            return t.contains("404") ? null : "ningun escenario cubre el ticket inexistente (404)";
        });
    }
}
