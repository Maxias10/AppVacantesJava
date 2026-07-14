package edu.unicauca.apliweb;

import edu.unicauca.apliweb.Usuarios;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2024-12-03T17:24:43", comments="EclipseLink-4.0.4.v20240719-r059428cdd2583c46f1f3e50d235854840a6fa9a7")
@StaticMetamodel(Direcciones.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Direcciones_ { 

    public static volatile SingularAttribute<Direcciones, String> ciudad;
    public static volatile SingularAttribute<Direcciones, String> calle;
    public static volatile SingularAttribute<Direcciones, Usuarios> idUsuario;
    public static volatile SingularAttribute<Direcciones, Integer> id;
    public static volatile SingularAttribute<Direcciones, String> pais;

}