package edu.unicauca.apliweb;

import edu.unicauca.apliweb.Direcciones;
import edu.unicauca.apliweb.Perfiles;
import edu.unicauca.apliweb.Solicitudes;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.util.Date;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2024-12-03T17:24:43", comments="EclipseLink-4.0.4.v20240719-r059428cdd2583c46f1f3e50d235854840a6fa9a7")
@StaticMetamodel(Usuarios.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Usuarios_ { 

    public static volatile SingularAttribute<Usuarios, String> password;
    public static volatile ListAttribute<Usuarios, Perfiles> perfilesList;
    public static volatile SingularAttribute<Usuarios, Integer> estatus;
    public static volatile SingularAttribute<Usuarios, Date> fechaRegistro;
    public static volatile SingularAttribute<Usuarios, Integer> id;
    public static volatile ListAttribute<Usuarios, Direcciones> direccionesList;
    public static volatile ListAttribute<Usuarios, Solicitudes> solicitudesList;
    public static volatile SingularAttribute<Usuarios, String> nombre;
    public static volatile SingularAttribute<Usuarios, String> email;
    public static volatile SingularAttribute<Usuarios, String> username;

}