package university.uml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Класс является ассоциативным (association class). */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface UmlAssociationClass {

    Class<?> left();

    Class<?> right();

    String leftMultiplicity() default "0..*";

    String rightMultiplicity() default "0..*";

    String role() default "";
}
