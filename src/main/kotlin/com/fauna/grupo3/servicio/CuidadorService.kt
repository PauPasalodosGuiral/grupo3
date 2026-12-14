package com.fauna.grupo3.servicio

/**
 * - Autor: Izan Moreno
 * - Entidad: Cuidadores
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Cuidador
import com.fauna.grupo3.repositorio.CuidadorRepository
import org.springframework.stereotype.Service

@Service
class CuidadorService(private val cuidadorRepository: CuidadorRepository) {

    fun listar(): MutableList<Cuidador?> = cuidadorRepository.leerTodosCuidadores()

    fun buscar(id: Int): Cuidador? = cuidadorRepository.buscarPorID(id)

    fun guardar(cuidador: Cuidador) {
        if (cuidador.id_cuidador == 0) {
            cuidadorRepository.crear(cuidador)
        } else {
            cuidadorRepository.actualizar(cuidador)
        }
    }

    fun borrar(id: Int) {
        cuidadorRepository.borrarPorId(id)
    }
}
