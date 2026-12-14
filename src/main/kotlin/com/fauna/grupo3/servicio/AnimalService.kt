package com.fauna.grupo3.servicio

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Animales
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Animal
import com.fauna.grupo3.repositorio.AnimalRepository
import org.springframework.stereotype.Service

@Service
class AnimalService(private val animalRepository: AnimalRepository) {

    fun listar(): MutableList<Animal?> = animalRepository.leerTodosAnimales()

    fun buscar(id: Int): Animal? = animalRepository.buscarPorID(id)

    fun guardar(animal: Animal) {
        if (animal.id_animal == null || animal.id_animal == 0) {
            animalRepository.crear(animal)
        } else {
            animalRepository.actualizar(animal)
        }
    }

    fun borrar(id: Int) {
        animalRepository.borrarPorId(id)
    }
    // En AnimalService.kt (o donde te marque la línea en rojo)
    fun obtenerTodos(): List<Animal> {
        return animalRepository.leerTodosAnimales().filterNotNull()
    }
}