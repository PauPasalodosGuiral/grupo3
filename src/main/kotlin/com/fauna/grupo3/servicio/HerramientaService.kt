package com.fauna.grupo3.servicio

/**
 * - Autor: Izan Moreno
 * - Entidad: Herramientas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Herramienta
import com.fauna.grupo3.repositorio.HerramientaRepository
import org.springframework.stereotype.Service

@Service
class HerramientaService(private val herramientaRepository: HerramientaRepository) {

    fun listar(): MutableList<Herramienta?> = herramientaRepository.leerTodasHerramientas()

    fun buscar(id: Int): Herramienta? = herramientaRepository.buscarPorID(id)

    fun guardar(herramienta: Herramienta) {
        if (herramienta.id_herramienta == null || herramienta.id_herramienta == 0) {
            herramientaRepository.crear(herramienta)
        } else {
            herramientaRepository.actualizar(herramienta)
        }
    }

    fun borrar(id: Int) {
        herramientaRepository.borrarPorId(id)
    }
}
