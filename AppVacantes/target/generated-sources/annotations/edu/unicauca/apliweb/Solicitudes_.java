package edu.unicauca.apliweb;

import edu.unicauca.apliweb.Usuarios;
import edu.unicauca.apliweb.Vacantes;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.util.Date;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2024-12-03T17:24:43", comments="EclipseLink-4.0.4.v20240719-r059428cdd2583c46f1f3e50d235854840a6fa9a7")
@StaticMetamodel(Solicitudes.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Solicitudes_ { 

    public static volatile SingularAttribute<Solicitudes, Date> fecha;
    public static volatile SingularAttribute<Solicitudes, String> archivo;
    public static volatile SingularAttribute<Solicitudes, Usuarios> idUsuario;
    public static volatile SingularAttribute<Solicitudes, Integer> id;
    public static volatile SingularAttribute<Solicitudes, String> comentarios;
    public static volatile SingularAttribute<Solicitudes, Vacantes> idVacante;

}