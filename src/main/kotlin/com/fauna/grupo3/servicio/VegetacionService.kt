package com.fauna.grupo3.servicio

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Vegetacion
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Vegetacion
import com.fauna.grupo3.repositorio.VegetacionRepository
import org.springframework.stereotype.Service

@Service
class VegetacionService(private val vegetacionRepository: VegetacionRepository) {

    fun listar(): MutableList<Vegetacion?> = vegetacionRepository.leerTodasVegetaciones()

    fun buscar(id: Int): Vegetacion? = vegetacionRepository.buscarPorID(id)

    fun guardar(vegetacion: Vegetacion) {
        if (vegetacion.id_vegetacion == 0) {
            vegetacionRepository.crear(vegetacion)
        } else {
            vegetacionRepository.actualizar(vegetacion)
        }
    }

    fun borrar(id: Int) {
        vegetacionRepository.borrarPorId(id)
    }
}