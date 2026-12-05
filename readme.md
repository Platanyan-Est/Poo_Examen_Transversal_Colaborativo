# GameForge Store & Lab - Sistema de Gestión de Servicio Técnico

Aplicación de escritorio diseñada para gestionar el flujo de trabajo del servicio técnico especializado de **GameForge Store & Lab**. Permite registrar equipos gamer ingresados para diagnóstico, reparación o mantenimiento, controlar el avance de sus estados y calcular automáticamente los presupuestos de servicio, reemplazando las planillas manuales y evitando errores de duplicidad o pérdida de historial.

---

## Integrantes del Proyecto
* **Karina Inostroza**
* **Angelo Jimenez**

---

## Arquitectura y Modelo de Datos

El sistema está diseñado bajo los principios de la Programación Orientada a Objetos (POO), estructurado de la siguiente manera:

### 1. Entidad Principal: `EquipoGamer` (Clase Abstracta)
Representa cualquier equipo ingresado al taller.
* **Código de orden** (`String`): Identificador único e inmutable.
* **Marca** (`String`): *Sony, Microsoft, Nintendo, Logitech, Razer, Asus, Otro*.
* **Modelo** (`String`): Modelo específico del equipo.
* **Precio base de revisión** (`int`): Rango entre `$5.000` y `$150.000`.

#### Subclases Especializadas:
1. **`Consola`**
   * **Tipo de almacenamiento:** *Lector de discos, Solo digital, Híbrida*.
   * **Capacidad (GB):** Entero entre `32` y `4096`.
2. **`Periferico`**
   * **Categoría:** *Control / Mando, Audífonos, Teclado, Mouse*.
   * **Tipo de conexión:** *Cableado, Inalámbrico*.
3. **`VideojuegoFisico`** *(Servicio de pulido/restauración de disco o cartucho)*
   * **Plataforma:** *PlayStation, Xbox, Nintendo*.
   * **Año de lanzamiento:** Entero entre `1985` y `2026`.

### 2. Entidad Relacionada: `Cliente`
Representa al propietario de los equipos (Relación `1 a N`: un cliente puede asociar múltiples equipos).
* **RUT** (`String`): Validado con formato y dígito verificador chileno.
* **Nombre completo** (`String`): Campo obligatorio.
* **Contacto** (`String`): Correo electrónico o teléfono de 9 dígitos (obligatorio).

---

## Reglas de Negocio y Lógica

### Cálculo de Costo de Servicio (`calcularCostoServicio()`)
Método polimórfico que determina el presupuesto estimado según el tipo de equipo y sus características:

| Tipo de Equipo | Tarifa Base | Recargos Aplicables |
| :--- | :---: | :--- |
| **Consola** | `$25.000` | • `+$8.000` si posee *Lector de discos* (limpieza/calibración de lente)<br>• `+$5.000` si la capacidad es superior a `1000 GB` |
| **Periférico** | `$12.000` | • `+$4.000` si es *Inalámbrico* (revisión de batería/módulo Bluetooth)<br>• `+$3.000` si es *Control / Mando* |
| **Videojuego Físico** | `$6.000` | • `+$4.000` si es considerado *retro* (año anterior a `2010`) |

### Gestión de Garantías (Interfaz `Garantizable`)
Define el contrato mediante los métodos `int obtenerDiasGarantia()` y `String generarDetalleGarantia()`:
* **`Consola`**: Implementa la interfaz otorgando **90 días** de garantía por reparación de hardware.
* **`Periferico`**: Implementa la interfaz otorgando **30 días** de garantía por cambio de componentes.
* **`VideojuegoFisico`**: *No implementa* la interfaz, ya que el pulido de medios ópticos no incluye garantía posterior.

### Formato de Identificador Único
El código de orden se genera automáticamente y **no es editable** tras su creación. Sigue la expresión regular `^GF-[A-Z]{2}-[0-9]{4}$`:
* Prefijo fijo: `GF-`
* Código de tipo: `CO` (Consola), `PE` (Periférico), `VJ` (Videojuego).
* Correlativo numérico: 4 dígitos.
* **Ejemplos válidos:** `GF-CO-1042`, `GF-PE-0895`.

### Ciclo de Vida de la Orden (Estados)
El flujo de trabajo sigue estrictamente el siguiente orden secuencial:
1. `Ingresado` *(Estado inicial por defecto)*
2. `En diagnóstico`
3. `Listo para retiro`
4. `Entregado` *(Estado final)*

### Restricciones y Capacidad del Taller
* **Límite por cliente:** Máximo **4 equipos** registrados por un mismo cliente.
* **Capacidad máxima activa en taller** *(excluyendo equipos en estado `Entregado`)*:
  * **Consolas:** Máximo `8` unidades.
  * **Periféricos:** Máximo `15` unidades.
  * **Videojuegos Físicos:** Máximo `20` unidades.