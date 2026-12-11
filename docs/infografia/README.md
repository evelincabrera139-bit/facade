# Infografía del patrón Facade

La infografía final es **[`docs/infografia_patron.png`](../infografia_patron.png)** (imagen PNG de 1200 px de ancho).
Conserva el diseño original del proyecto (logo y fotografías reales de la cafetería) e incorpora la información que
pide la actividad:

- **Definición** del patrón y su **objetivo**.
- **Problema** y **solución**, con sus listas de puntos.
- **Paso a paso (funcionamiento)** en 5 pasos.
- Tabla de **lo que hace el cliente** (1 llamada) **y lo que coordina la fachada** (12 pasos en orden).
- Participantes y **diagrama de clases**.
- **Ventajas** y **limitaciones**.
- **Código clave** y el **resultado real en consola**, con los pasos numerados en orden.
- **¿Cuándo usarlo?**, **aplicaciones reales** y **en resumen**.

![Infografía Facade](../infografia_patron.png)

## Cómo se genera

```bash
python3 docs/infografia/fuentes/generar_infografias.py
```

- `fuentes/contenido.json`: todos los textos de la infografía y los créditos de las fotos.
- `fuentes/generar_infografias.py`: arma el póster en HTML y lo captura como PNG con Chrome sin interfaz.
- `fotos/`: fotografías reales usadas, con autor y licencia en [`fotos/CREDITOS.md`](fotos/CREDITOS.md).

Requisitos para regenerarla: Python 3 con Pillow y Google Chrome o Chromium. No se necesita internet.
