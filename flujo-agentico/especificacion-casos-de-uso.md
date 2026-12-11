# Especificación del caso de uso — Cafetería The Bear · Facade

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Los jueves, su salón se convierte en **sala de cine en casa** con cuatro equipos: luces,
proyector con pantalla, receptor de audio y reproductor. El sistema modela la operación diaria para poner en
práctica el patrón estructural **Facade** (GoF).

### Actores

| Actor | Descripción |
|-------|-------------|
| Anfitrión de la noche de cine | Empieza y termina la función. |
| Técnico | Puede ajustar un equipo directamente (fuera del caso de uso principal). |

## 2. Caso de uso

### CU-15 · Organizar la noche de cine — **Facade**
- **Problema:** empezar una película requiere 12 llamadas a 4 subsistemas en un orden estricto (encender antes de configurar; reproducir al final); terminarla, 6 más.
- **Flujo principal:** 1) El anfitrión llama `iniciarPelicula(pelicula)`. 2) La fachada atenúa las luces, prepara video y audio (5.1 o estéreo según la película) y al final carga y reproduce. 3) Al terminar, llama `terminarPelicula()`: la fachada detiene, apaga, sube la pantalla y enciende las luces.
- **Flujos alternos:** A) la lámpara del proyector está fundida → la fachada informa y restaura la sala (luces al 100 %); B) iniciar con una película en curso o terminar sin película → se rechaza sin tocar los equipos.
- **Subsistemas:** `ControlLuces` (0–100 %), `SistemaVideo` (proyector y pantalla), `SistemaAudio` (volumen 0–40), `ReproductorMedios`; simulados, sin hardware.
- **Resultado esperado:** 1 llamada del cliente → 12 pasos en orden en 4 subsistemas.
- **Criterios de aceptación:** (CA1) la fachada ofrece una interfaz simple y delega en varios subsistemas existentes; (CA2) la operación coordina las acciones necesarias y la ejecución muestra su orden y resultado; (CA3) el cliente invoca una sola operación de la fachada y cada subsistema conserva una responsabilidad concreta; (CA4) el README explica qué complejidad oculta la fachada y por qué no elimina la complejidad interna ni debe concentrar todas las responsabilidades.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. UML entregado **únicamente en SVG** dentro de `docs/uml/`.
6. Equipos simulados: no se necesita hardware ni red.
