package com.thebear.cafeteria.cine.fachada;

import com.thebear.cafeteria.cine.Pelicula;
import com.thebear.cafeteria.cine.subsistemas.ControlLuces;
import com.thebear.cafeteria.cine.subsistemas.FalloSubsistemaException;
import com.thebear.cafeteria.cine.subsistemas.RegistroOperaciones;
import com.thebear.cafeteria.cine.subsistemas.ReproductorMedios;
import com.thebear.cafeteria.cine.subsistemas.SistemaAudio;
import com.thebear.cafeteria.cine.subsistemas.SistemaVideo;

import java.util.Objects;

/**
 * <b>Fachada</b> del cine en casa del salón de The Bear.
 *
 * <p>Ofrece dos operaciones sencillas, {@link #iniciarPelicula(Pelicula)} y
 * {@link #terminarPelicula()}, que coordinan en el orden correcto las llamadas a los
 * cuatro subsistemas. La fachada <b>no</b> sabe atenuar luces, encender un proyector ni
 * ajustar el volumen: solo sabe <em>a quién</em> pedírselo y <em>en qué orden</em>. Cada
 * subsistema conserva su responsabilidad y sus validaciones, y sigue disponible para
 * quien necesite usarlo directamente.</p>
 */
public final class CineEnCasaFachada {

    /** Entrada de video y audio que usa el reproductor. */
    public static final String ENTRADA = "HDMI 1";

    /** Nivel de luz durante la película. */
    public static final int LUZ_PELICULA = 10;

    /** Volumen para películas en el salón. */
    public static final int VOLUMEN_PELICULA = 18;

    /** Subsistema de luces. */
    private final ControlLuces luces;

    /** Subsistema de video. */
    private final SistemaVideo video;

    /** Subsistema de audio. */
    private final SistemaAudio audio;

    /** Subsistema reproductor. */
    private final ReproductorMedios reproductor;

    /** Bitácora compartida, para devolver los pasos de cada operación. */
    private final RegistroOperaciones registro;

    /**
     * Crea la fachada sobre subsistemas ya existentes.
     *
     * @param luces       control de luces
     * @param video       proyector y pantalla
     * @param audio       receptor de audio
     * @param reproductor reproductor de películas
     * @param registro    bitácora que comparten los subsistemas
     * @throws NullPointerException si falta algún subsistema
     */
    public CineEnCasaFachada(ControlLuces luces, SistemaVideo video, SistemaAudio audio,
                             ReproductorMedios reproductor, RegistroOperaciones registro) {
        this.luces = Objects.requireNonNull(luces, "Falta el control de luces");
        this.video = Objects.requireNonNull(video, "Falta el sistema de video");
        this.audio = Objects.requireNonNull(audio, "Falta el sistema de audio");
        this.reproductor = Objects.requireNonNull(reproductor, "Falta el reproductor");
        this.registro = Objects.requireNonNull(registro, "Falta el registro");
    }

    /**
     * Arma el cine del salón con equipos en buen estado.
     *
     * @param registro bitácora compartida
     * @return la fachada lista para usarse
     */
    public static CineEnCasaFachada instalarEnSalon(RegistroOperaciones registro) {
        return new CineEnCasaFachada(new ControlLuces(registro), new SistemaVideo(registro),
                new SistemaAudio(registro), new ReproductorMedios(registro), registro);
    }

    /**
     * Prepara la sala y empieza la película. Orden:
     * <ol>
     *   <li>Luces: atenuar al {@value #LUZ_PELICULA} %.</li>
     *   <li>Video: encender proyector, bajar pantalla, entrada y modo "cine".</li>
     *   <li>Audio: encender, entrada, envolvente 5.1 o estéreo según la película, volumen.</li>
     *   <li>Reproductor: encender, cargar y, al final, reproducir (cuando imagen y sonido ya
     *       están listos, para no perder el inicio).</li>
     * </ol>
     * <p>Si un equipo falla, enciende las luces, apaga lo que se haya encendido e informa.</p>
     *
     * @param pelicula película a proyectar
     * @return resultado con los pasos coordinados
     * @throws NullPointerException si {@code pelicula} es {@code null}
     */
    public ResultadoOperacion iniciarPelicula(Pelicula pelicula) {
        Objects.requireNonNull(pelicula, "Falta la película");
        int inicio = registro.contar();
        if (reproductor.estaReproduciendo()) {
            return new ResultadoOperacion(false, "Ya hay una película en reproducción; termínela primero",
                    registro.desde(inicio));
        }
        try {
            luces.atenuar(LUZ_PELICULA);

            video.encenderProyector();
            video.bajarPantalla();
            video.seleccionarEntrada(ENTRADA);
            video.ajustarModo("cine");

            audio.encender();
            audio.seleccionarEntrada(ENTRADA);
            if (pelicula.sonidoEnvolvente()) {
                audio.activarEnvolvente("5.1");
            } else {
                audio.usarEstereo();
            }
            audio.ajustarVolumen(VOLUMEN_PELICULA);

            reproductor.encender();
            reproductor.cargar(pelicula);
            reproductor.reproducir();
            return new ResultadoOperacion(true, "▶ \"" + pelicula.titulo() + "\" en reproducción",
                    registro.desde(inicio));
        } catch (FalloSubsistemaException fallo) {
            restaurarSala();
            return new ResultadoOperacion(false, "No se pudo iniciar la película: " + fallo.getMessage()
                    + "; la sala quedó con luces al 100 %", registro.desde(inicio));
        }
    }

    /**
     * Termina la función: detiene y apaga el reproductor, apaga audio y video, sube la
     * pantalla y enciende las luces.
     *
     * @return resultado con los pasos coordinados
     */
    public ResultadoOperacion terminarPelicula() {
        int inicio = registro.contar();
        if (!reproductor.estaReproduciendo()) {
            return new ResultadoOperacion(false, "No hay película en reproducción", registro.desde(inicio));
        }
        reproductor.detener();
        reproductor.apagar();
        audio.apagar();
        video.apagarProyector();
        video.subirPantalla();
        luces.encenderTodas();
        return new ResultadoOperacion(true, "■ Función terminada; sala lista con luces al 100 %",
                registro.desde(inicio));
    }

    /**
     * Estado actual de la sala, consultado a cada subsistema.
     *
     * @return resumen de una línea
     */
    public String describirSala() {
        return "luces " + luces.obtenerNivel() + " % · proyector "
                + (video.estaEncendido() ? "encendido" : "apagado")
                + ", pantalla " + (video.pantallaEstaAbajo() ? "abajo" : "arriba")
                + " · audio " + audio.obtenerModo()
                + (audio.estaEncendido() ? ", volumen " + audio.obtenerVolumen() : "")
                + " · reproductor " + (reproductor.estaReproduciendo() ? "reproduciendo" : "detenido");
    }

    /** Deja la sala en un estado seguro después de un fallo. */
    private void restaurarSala() {
        if (audio.estaEncendido()) {
            audio.apagar();
        }
        if (video.estaEncendido()) {
            video.apagarProyector();
        }
        if (video.pantallaEstaAbajo()) {
            video.subirPantalla();
        }
        luces.encenderTodas();
    }
}
