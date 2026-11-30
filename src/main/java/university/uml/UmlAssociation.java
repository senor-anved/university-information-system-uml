package university.uml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Метаданные UML-ассоциации для обратного инжиниринга.
 *
 * <p>Аннотация ставится на поле класса-источника. Именно она позволяет
 * генератору диаграммы классов восстановить вид связи (ассоциация,
 * агрегация или композиция) и кратности концов, которые невозможно
 * однозначно вывести только из типов Java.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface UmlAssociation {

    Kind kind() default Kind.ASSOCIATION;

    /** Имя роли на конце источника (обычно совпадает с именем поля). */
    String role() default "";

    /** Кратность у класса-источника. */
    String multiplicity() default "";

    /** Кратность у целевого класса. */
    String targetMultiplicity() default "";

    enum Kind {
        ASSOCIATION,
        AGGREGATION,
        COMPOSITION
    }
}
