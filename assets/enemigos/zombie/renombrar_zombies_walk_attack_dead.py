import re
import tkinter as tk
from tkinter import filedialog, messagebox
from pathlib import Path

# ============================================================
# CONFIGURACIÓN
# ============================================================

# Nombre base de salida.
# Resultado:
#   monster_zombies_walk0.png
#   monster_zombies_attack0.png
#   monster_zombies_dead0.png
OUTPUT_PREFIX = "monster_zombies"

# RANGOS SEGÚN EL NÚMERO ACTUAL DEL ARCHIVO
# Ejemplo:
#   monsters__zombies1.png  hasta monsters__zombies12.png  -> walk
#   monsters__zombies13.png hasta monsters__zombies25.png  -> attack
#   monsters__zombies27.png hasta monsters__zombies33.png  -> dead
RANGOS = [
    ("walk", 1, 12),
    ("attack", 13, 25),
    ("dead", 27, 33),
]

# Si es True:
#   monsters__zombies1.png -> monster_zombies_walk0.png
#   monsters__zombies2.png -> monster_zombies_walk1.png
#
# Si es False:
#   monsters__zombies1.png -> monster_zombies_walk1.png
#   monsters__zombies2.png -> monster_zombies_walk2.png
RENUMERAR_CADA_ANIMACION_DESDE_0 = True

EXTENSIONES_IMAGEN = {".png", ".jpg", ".jpeg", ".webp", ".bmp", ".gif"}


def extraer_numero(nombre_archivo: str):
    """
    Extrae el número final antes de la extensión.
    Ejemplos válidos:
      monsters__zombies0.png
      monsters__zombies12.png
      zombie_003.PNG
    """
    match = re.match(r"^(.*?)(\d+)(\.[^.]+)$", nombre_archivo)
    if not match:
        return None

    numero = int(match.group(2))
    extension = match.group(3)

    return numero, extension


def encontrar_archivos(carpeta: Path):
    archivos = []

    for archivo in carpeta.iterdir():
        if not archivo.is_file():
            continue

        resultado = extraer_numero(archivo.name)
        if resultado is None:
            continue

        numero, extension = resultado

        if extension.lower() not in EXTENSIONES_IMAGEN:
            continue

        archivos.append((numero, archivo, extension))

    archivos.sort(key=lambda x: x[0])
    return archivos


def clasificar_numero(numero: int):
    for nombre_animacion, inicio, fin in RANGOS:
        if inicio <= numero <= fin:
            if RENUMERAR_CADA_ANIMACION_DESDE_0:
                nuevo_numero = numero - inicio
            else:
                nuevo_numero = numero

            return nombre_animacion, nuevo_numero

    return None, None


def renombrar(carpeta: Path):
    archivos = encontrar_archivos(carpeta)

    if not archivos:
        raise RuntimeError(
            "No he encontrado imágenes cuyo nombre termine en número.\n\n"
            "Ejemplos válidos:\n"
            "monsters__zombies0.png\n"
            "monsters__zombies1.png\n"
            "monsters__zombies12.png"
        )

    archivos_a_renombrar = []
    archivos_ignorados = []

    for numero, archivo, extension in archivos:
        animacion, nuevo_numero = clasificar_numero(numero)

        if animacion is None:
            archivos_ignorados.append(archivo.name)
            continue

        nuevo_nombre = f"{OUTPUT_PREFIX}_{animacion}{nuevo_numero}{extension.lower()}"
        archivos_a_renombrar.append((archivo, nuevo_nombre))

    if not archivos_a_renombrar:
        raise RuntimeError(
            "He encontrado imágenes, pero ninguna entra en los rangos configurados.\n\n"
            f"Rangos actuales: {RANGOS}"
        )

    # Paso 1: renombrar a temporales para evitar choques de nombres
    temporales = []
    for i, (archivo, nuevo_nombre) in enumerate(archivos_a_renombrar):
        temp = carpeta / f"__TEMP_RENAME_ZOMBIES_{i}{archivo.suffix}"
        contador = 0

        while temp.exists():
            contador += 1
            temp = carpeta / f"__TEMP_RENAME_ZOMBIES_{i}_{contador}{archivo.suffix}"

        archivo.rename(temp)
        temporales.append((temp, nuevo_nombre))

    # Paso 2: renombrar a nombres finales
    nombres_finales = []
    for temp, nuevo_nombre in temporales:
        destino = carpeta / nuevo_nombre

        if destino.exists():
            raise RuntimeError(
                f"Ya existe un archivo con este nombre y no quiero sobrescribirlo:\n{destino.name}"
            )

        temp.rename(destino)
        nombres_finales.append(destino.name)

    return nombres_finales, archivos_ignorados


def main():
    root = tk.Tk()
    root.withdraw()

    carpeta_str = filedialog.askdirectory(
        title="Selecciona la carpeta donde están los sprites del zombie"
    )

    if not carpeta_str:
        return

    carpeta = Path(carpeta_str)

    try:
        nombres_finales, archivos_ignorados = renombrar(carpeta)

        mensaje = (
            "Renombrado completado.\n\n"
            f"Archivos renombrados: {len(nombres_finales)}\n\n"
            "Formato usado:\n"
            f"{OUTPUT_PREFIX}_walk0.png\n"
            f"{OUTPUT_PREFIX}_attack0.png\n"
            f"{OUTPUT_PREFIX}_dead0.png\n"
        )

        if archivos_ignorados:
            mensaje += (
                "\nArchivos ignorados porque no entran en los rangos "
                "1-12, 13-25 o 27-33:\n"
                + "\n".join(archivos_ignorados)
            )

        messagebox.showinfo("Listo", mensaje)

    except Exception as e:
        messagebox.showerror("Error", str(e))


if __name__ == "__main__":
    main()
