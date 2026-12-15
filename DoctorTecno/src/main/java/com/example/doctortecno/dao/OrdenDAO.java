package com.example.doctortecno.dao;

import com.example.doctortecno.model.Equipo;

import java.util.List;

/**
 * Contrato de acceso a datos de las órdenes de reparación de DoctorTecno.
 * <p>
 * Define qué operaciones de almacenamiento necesita la aplicación, sin indicar
 * dónde ni cómo se guarda la información. Cada forma de almacenamiento
 * corresponde a una clase que implementa esta interfaz.
 * <p>
 * Si una operación no puede completarse, la implementación debe lanzar una
 * {@link PersistenciaException} con un mensaje que explique el problema.
 * <p>
 * Esta interfaz no debe modificarse.
 */
public interface OrdenDAO {

    /**
     * Obtiene todas las órdenes almacenadas. Cada orden se entrega como
     * objeto de su tipo real (Notebook o Celular), con todos sus datos y su
     * identificador.
     *
     * @return lista de órdenes; vacía si no hay registros
     * @throws PersistenciaException si no es posible leer la información
     */
    List<Equipo> obtenerTodos();

    /**
     * Obtiene las órdenes almacenadas cuyo código o RUT de cliente coincide
     * con el filtro indicado.
     *
     * @param filtro texto a buscar en el código de la orden o RUT del cliente
     * @return lista de órdenes coincidentes; vacía si no hay registros
     * @throws PersistenciaException si no es posible leer la información
     */
    List<Equipo> buscarPorCodigoORut(String filtro);

    /**
     * Verifica si existe una orden almacenada con el código indicado.
     *
     * @param codigo código de la orden a verificar
     * @return true si el código ya existe; false en caso contrario
     * @throws PersistenciaException si no es posible leer la información
     */
    boolean existeCodigo(String codigo);

    /**
     * Almacena una orden nueva con todos sus datos. El identificador de la
     * orden lo genera el almacenamiento.
     *
     * @param orden orden a almacenar
     * @throws PersistenciaException si no es posible almacenar la orden
     */
    void insertar(Equipo orden);

    /**
     * Reemplaza los datos almacenados de la orden cuyo identificador
     * coincide con el de la orden recibida.
     *
     * @param orden orden con los datos actualizados
     * @throws PersistenciaException si no es posible actualizar la orden
     */
    void actualizar(Equipo orden);

    /**
     * Elimina la orden que tiene el identificador indicado.
     *
     * @param id identificador de la orden a eliminar
     * @throws PersistenciaException si no es posible eliminar la orden
     */
    void eliminar(int id);
}