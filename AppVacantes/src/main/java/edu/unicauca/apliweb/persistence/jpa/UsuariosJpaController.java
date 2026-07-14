/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unicauca.apliweb.persistence.jpa;

import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import edu.unicauca.apliweb.Perfiles;
import java.util.ArrayList;
import java.util.List;
import edu.unicauca.apliweb.Direcciones;
import edu.unicauca.apliweb.Solicitudes;
import edu.unicauca.apliweb.Usuarios;
import edu.unicauca.apliweb.persistence.jpa.exceptions.IllegalOrphanException;
import edu.unicauca.apliweb.persistence.jpa.exceptions.NonexistentEntityException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 *
 * @author Yamile
 */
public class UsuariosJpaController implements Serializable {

    public UsuariosJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Usuarios usuarios) {
        if (usuarios.getPerfilesList() == null) {
            usuarios.setPerfilesList(new ArrayList<Perfiles>());
        }
        if (usuarios.getDireccionesList() == null) {
            usuarios.setDireccionesList(new ArrayList<Direcciones>());
        }
        if (usuarios.getSolicitudesList() == null) {
            usuarios.setSolicitudesList(new ArrayList<Solicitudes>());
        }
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            List<Perfiles> attachedPerfilesList = new ArrayList<Perfiles>();
            for (Perfiles perfilesListPerfilesToAttach : usuarios.getPerfilesList()) {
                perfilesListPerfilesToAttach = em.getReference(perfilesListPerfilesToAttach.getClass(), perfilesListPerfilesToAttach.getId());
                attachedPerfilesList.add(perfilesListPerfilesToAttach);
            }
            usuarios.setPerfilesList(attachedPerfilesList);
            List<Direcciones> attachedDireccionesList = new ArrayList<Direcciones>();
            for (Direcciones direccionesListDireccionesToAttach : usuarios.getDireccionesList()) {
                direccionesListDireccionesToAttach = em.getReference(direccionesListDireccionesToAttach.getClass(), direccionesListDireccionesToAttach.getId());
                attachedDireccionesList.add(direccionesListDireccionesToAttach);
            }
            usuarios.setDireccionesList(attachedDireccionesList);
            List<Solicitudes> attachedSolicitudesList = new ArrayList<Solicitudes>();
            for (Solicitudes solicitudesListSolicitudesToAttach : usuarios.getSolicitudesList()) {
                solicitudesListSolicitudesToAttach = em.getReference(solicitudesListSolicitudesToAttach.getClass(), solicitudesListSolicitudesToAttach.getId());
                attachedSolicitudesList.add(solicitudesListSolicitudesToAttach);
            }
            usuarios.setSolicitudesList(attachedSolicitudesList);
            em.persist(usuarios);
            for (Perfiles perfilesListPerfiles : usuarios.getPerfilesList()) {
                perfilesListPerfiles.getUsuariosList().add(usuarios);
                perfilesListPerfiles = em.merge(perfilesListPerfiles);
            }
            for (Direcciones direccionesListDirecciones : usuarios.getDireccionesList()) {
                Usuarios oldIdUsuarioOfDireccionesListDirecciones = direccionesListDirecciones.getIdUsuario();
                direccionesListDirecciones.setIdUsuario(usuarios);
                direccionesListDirecciones = em.merge(direccionesListDirecciones);
                if (oldIdUsuarioOfDireccionesListDirecciones != null) {
                    oldIdUsuarioOfDireccionesListDirecciones.getDireccionesList().remove(direccionesListDirecciones);
                    oldIdUsuarioOfDireccionesListDirecciones = em.merge(oldIdUsuarioOfDireccionesListDirecciones);
                }
            }
            for (Solicitudes solicitudesListSolicitudes : usuarios.getSolicitudesList()) {
                Usuarios oldIdUsuarioOfSolicitudesListSolicitudes = solicitudesListSolicitudes.getIdUsuario();
                solicitudesListSolicitudes.setIdUsuario(usuarios);
                solicitudesListSolicitudes = em.merge(solicitudesListSolicitudes);
                if (oldIdUsuarioOfSolicitudesListSolicitudes != null) {
                    oldIdUsuarioOfSolicitudesListSolicitudes.getSolicitudesList().remove(solicitudesListSolicitudes);
                    oldIdUsuarioOfSolicitudesListSolicitudes = em.merge(oldIdUsuarioOfSolicitudesListSolicitudes);
                }
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Usuarios usuarios) throws IllegalOrphanException, NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Usuarios persistentUsuarios = em.find(Usuarios.class, usuarios.getId());
            List<Perfiles> perfilesListOld = persistentUsuarios.getPerfilesList();
            List<Perfiles> perfilesListNew = usuarios.getPerfilesList();
            List<Direcciones> direccionesListOld = persistentUsuarios.getDireccionesList();
            List<Direcciones> direccionesListNew = usuarios.getDireccionesList();
            List<Solicitudes> solicitudesListOld = persistentUsuarios.getSolicitudesList();
            List<Solicitudes> solicitudesListNew = usuarios.getSolicitudesList();
            List<String> illegalOrphanMessages = null;
            for (Direcciones direccionesListOldDirecciones : direccionesListOld) {
                if (!direccionesListNew.contains(direccionesListOldDirecciones)) {
                    if (illegalOrphanMessages == null) {
                        illegalOrphanMessages = new ArrayList<String>();
                    }
                    illegalOrphanMessages.add("You must retain Direcciones " + direccionesListOldDirecciones + " since its idUsuario field is not nullable.");
                }
            }
            for (Solicitudes solicitudesListOldSolicitudes : solicitudesListOld) {
                if (!solicitudesListNew.contains(solicitudesListOldSolicitudes)) {
                    if (illegalOrphanMessages == null) {
                        illegalOrphanMessages = new ArrayList<String>();
                    }
                    illegalOrphanMessages.add("You must retain Solicitudes " + solicitudesListOldSolicitudes + " since its idUsuario field is not nullable.");
                }
            }
            if (illegalOrphanMessages != null) {
                throw new IllegalOrphanException(illegalOrphanMessages);
            }
            List<Perfiles> attachedPerfilesListNew = new ArrayList<Perfiles>();
            for (Perfiles perfilesListNewPerfilesToAttach : perfilesListNew) {
                perfilesListNewPerfilesToAttach = em.getReference(perfilesListNewPerfilesToAttach.getClass(), perfilesListNewPerfilesToAttach.getId());
                attachedPerfilesListNew.add(perfilesListNewPerfilesToAttach);
            }
            perfilesListNew = attachedPerfilesListNew;
            usuarios.setPerfilesList(perfilesListNew);
            List<Direcciones> attachedDireccionesListNew = new ArrayList<Direcciones>();
            for (Direcciones direccionesListNewDireccionesToAttach : direccionesListNew) {
                direccionesListNewDireccionesToAttach = em.getReference(direccionesListNewDireccionesToAttach.getClass(), direccionesListNewDireccionesToAttach.getId());
                attachedDireccionesListNew.add(direccionesListNewDireccionesToAttach);
            }
            direccionesListNew = attachedDireccionesListNew;
            usuarios.setDireccionesList(direccionesListNew);
            List<Solicitudes> attachedSolicitudesListNew = new ArrayList<Solicitudes>();
            for (Solicitudes solicitudesListNewSolicitudesToAttach : solicitudesListNew) {
                solicitudesListNewSolicitudesToAttach = em.getReference(solicitudesListNewSolicitudesToAttach.getClass(), solicitudesListNewSolicitudesToAttach.getId());
                attachedSolicitudesListNew.add(solicitudesListNewSolicitudesToAttach);
            }
            solicitudesListNew = attachedSolicitudesListNew;
            usuarios.setSolicitudesList(solicitudesListNew);
            usuarios = em.merge(usuarios);
            for (Perfiles perfilesListOldPerfiles : perfilesListOld) {
                if (!perfilesListNew.contains(perfilesListOldPerfiles)) {
                    perfilesListOldPerfiles.getUsuariosList().remove(usuarios);
                    perfilesListOldPerfiles = em.merge(perfilesListOldPerfiles);
                }
            }
            for (Perfiles perfilesListNewPerfiles : perfilesListNew) {
                if (!perfilesListOld.contains(perfilesListNewPerfiles)) {
                    perfilesListNewPerfiles.getUsuariosList().add(usuarios);
                    perfilesListNewPerfiles = em.merge(perfilesListNewPerfiles);
                }
            }
            for (Direcciones direccionesListNewDirecciones : direccionesListNew) {
                if (!direccionesListOld.contains(direccionesListNewDirecciones)) {
                    Usuarios oldIdUsuarioOfDireccionesListNewDirecciones = direccionesListNewDirecciones.getIdUsuario();
                    direccionesListNewDirecciones.setIdUsuario(usuarios);
                    direccionesListNewDirecciones = em.merge(direccionesListNewDirecciones);
                    if (oldIdUsuarioOfDireccionesListNewDirecciones != null && !oldIdUsuarioOfDireccionesListNewDirecciones.equals(usuarios)) {
                        oldIdUsuarioOfDireccionesListNewDirecciones.getDireccionesList().remove(direccionesListNewDirecciones);
                        oldIdUsuarioOfDireccionesListNewDirecciones = em.merge(oldIdUsuarioOfDireccionesListNewDirecciones);
                    }
                }
            }
            for (Solicitudes solicitudesListNewSolicitudes : solicitudesListNew) {
                if (!solicitudesListOld.contains(solicitudesListNewSolicitudes)) {
                    Usuarios oldIdUsuarioOfSolicitudesListNewSolicitudes = solicitudesListNewSolicitudes.getIdUsuario();
                    solicitudesListNewSolicitudes.setIdUsuario(usuarios);
                    solicitudesListNewSolicitudes = em.merge(solicitudesListNewSolicitudes);
                    if (oldIdUsuarioOfSolicitudesListNewSolicitudes != null && !oldIdUsuarioOfSolicitudesListNewSolicitudes.equals(usuarios)) {
                        oldIdUsuarioOfSolicitudesListNewSolicitudes.getSolicitudesList().remove(solicitudesListNewSolicitudes);
                        oldIdUsuarioOfSolicitudesListNewSolicitudes = em.merge(oldIdUsuarioOfSolicitudesListNewSolicitudes);
                    }
                }
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                Integer id = usuarios.getId();
                if (findUsuarios(id) == null) {
                    throw new NonexistentEntityException("The usuarios with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void destroy(Integer id) throws IllegalOrphanException, NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Usuarios usuarios;
            try {
                usuarios = em.getReference(Usuarios.class, id);
                usuarios.getId();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The usuarios with id " + id + " no longer exists.", enfe);
            }
            List<String> illegalOrphanMessages = null;
            List<Direcciones> direccionesListOrphanCheck = usuarios.getDireccionesList();
            for (Direcciones direccionesListOrphanCheckDirecciones : direccionesListOrphanCheck) {
                if (illegalOrphanMessages == null) {
                    illegalOrphanMessages = new ArrayList<String>();
                }
                illegalOrphanMessages.add("This Usuarios (" + usuarios + ") cannot be destroyed since the Direcciones " + direccionesListOrphanCheckDirecciones + " in its direccionesList field has a non-nullable idUsuario field.");
            }
            List<Solicitudes> solicitudesListOrphanCheck = usuarios.getSolicitudesList();
            for (Solicitudes solicitudesListOrphanCheckSolicitudes : solicitudesListOrphanCheck) {
                if (illegalOrphanMessages == null) {
                    illegalOrphanMessages = new ArrayList<String>();
                }
                illegalOrphanMessages.add("This Usuarios (" + usuarios + ") cannot be destroyed since the Solicitudes " + solicitudesListOrphanCheckSolicitudes + " in its solicitudesList field has a non-nullable idUsuario field.");
            }
            if (illegalOrphanMessages != null) {
                throw new IllegalOrphanException(illegalOrphanMessages);
            }
            List<Perfiles> perfilesList = usuarios.getPerfilesList();
            for (Perfiles perfilesListPerfiles : perfilesList) {
                perfilesListPerfiles.getUsuariosList().remove(usuarios);
                perfilesListPerfiles = em.merge(perfilesListPerfiles);
            }
            em.remove(usuarios);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Usuarios> findUsuariosEntities() {
        return findUsuariosEntities(true, -1, -1);
    }

    public List<Usuarios> findUsuariosEntities(int maxResults, int firstResult) {
        return findUsuariosEntities(false, maxResults, firstResult);
    }

    private List<Usuarios> findUsuariosEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Usuarios.class));
            Query q = em.createQuery(cq);
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public Usuarios findUsuarios(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Usuarios.class, id);
        } finally {
            em.close();
        }
    }

    public int getUsuariosCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Usuarios> rt = cq.from(Usuarios.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
