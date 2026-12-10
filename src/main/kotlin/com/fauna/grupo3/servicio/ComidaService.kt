package com.fauna.grupo3.servicio

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Comidas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Comida
import com.fauna.grupo3.repositorio.ComidaRepository
import org.springframework.stereotype.Service

@Service
class ComidaService(private val comidaRepository: ComidaRepository) {

    fun listar(): MutableList<Comida?> = comidaRepository.leerTodasComidas()

    fun buscar(id: Int): Comida? = comidaRepository.buscarPorID(id)

    fun guardar(comida: Comida) {
        if (comida.id_comida == null || comida.id_comida == 0) {
            comidaRepository.crear(comida)
        } else {
            comidaRepository.actualizar(comida)
        }
    }

    fun borrar(id: Int) {
        comidaRepository.borrarPorId(id)
    }
}