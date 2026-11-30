package university.uml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Дополнительные сведения о классе для генератора диаграммы. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface UmlClass {

    /** Например, boundary, control, entity. */
    String stereotype() default "";
}
