package tools;

import university.Course;
import university.Employee;
import university.Faculty;
import university.Institute;
import university.Lecturer;
import university.Project;
import university.ProjectParticipation;
import university.ProjectStatus;
import university.ResearchEmployee;
import university.AdministrativeEmployee;
import university.University;
import university.ui.UniversityConsole;
import university.uml.UmlAssociation;
import university.uml.UmlAssociationClass;
import university.uml.UmlClass;
import university.uml.UmlIgnore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Обратный инжиниринг: генерирует PlantUML-модель диаграммы классов
 * из скомпилированных Java-классов через java.lang.reflect.
 *
 * <p>Запуск:
 * <pre>
 * java -cp build/classes:build/tools tools.ReverseEngineering &gt; models/class-diagram.puml
 * </pre>
 */
public final class ReverseEngineering {

    private static final Class<?>[] MODEL_CLASSES = {
            University.class,
            Faculty.class,
            Institute.class,
            Employee.class,
            ResearchEmployee.class,
            Lecturer.class,
            AdministrativeEmployee.class,
            Project.class,
            ProjectStatus.class,
            ProjectParticipation.class,
            Course.class,
            UniversityConsole.class
    };

    private ReverseEngineering() {
    }

    public static void main(String[] args) {
        StringBuilder out = new StringBuilder();
        out.append("@startuml\n");
        out.append("' Сгенерировано автоматически: tools/java/ReverseEngineering.java\n");
        out.append("' Источник: скомпилированные классы build/classes (java.lang.reflect)\n");
        out.append("title Университетская информационная система — диаграмма классов\n");
        out.append("hide empty members\n");
        out.append("skinparam classAttributeIconSize 0\n");
        out.append("skinparam defaultFontName \"Arial\"\n");
        out.append("skinparam classFontSize 11\n");
        out.append("skinparam classFontStyle bold\n");
        out.append("skinparam nodesep 45\n");
        out.append("skinparam ranksep 55\n");
        out.append("skinparam packageStyle rectangle\n");
        out.append("skinparam shadowing false\n");
        out.append("skinparam roundcorner 8\n");
        out.append('\n');

        for (Class<?> modelClass : MODEL_CLASSES) {
            appendClass(out, modelClass);
        }

        out.append('\n');
        for (Class<?> modelClass : MODEL_CLASSES) {
            appendAssociation(out, modelClass);
        }

        out.append('\n');
        for (Class<?> modelClass : MODEL_CLASSES) {
            appendInheritance(out, modelClass);
        }

        out.append('\n');
        for (Class<?> modelClass : MODEL_CLASSES) {
            appendAssociationClass(out, modelClass);
        }

        out.append('\n');
        out.append("legend right\n");
        out.append("  Диаграмма получена обратным инжинирингом\n");
        out.append("  из скомпилированных классов (reflection).\n");
        out.append("  Модель соответствует коду в src/main/java.\n");
        out.append("endlegend\n");
        out.append("@enduml\n");
        System.out.print(out);
    }

    private static void appendClass(StringBuilder out, Class<?> type) {
        if (type.isEnum()) {
            out.append("enum ").append(type.getSimpleName()).append(" {\n");
            for (Object constant : type.getEnumConstants()) {
                out.append("  ").append(constant).append('\n');
            }
            out.append("}\n\n");
            return;
        }

        String stereotype = "";
        UmlClass umlClass = type.getAnnotation(UmlClass.class);
        if (umlClass != null && !umlClass.stereotype().isBlank()) {
            stereotype = " <<" + umlClass.stereotype() + ">>";
        }

        if (Modifier.isAbstract(type.getModifiers())) {
            out.append("abstract class ").append(type.getSimpleName()).append(stereotype).append(" {\n");
        } else {
            out.append("class ").append(type.getSimpleName()).append(stereotype).append(" {\n");
        }

        List<String> attributes = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (field.isAnnotationPresent(UmlIgnore.class)
                    || field.isAnnotationPresent(UmlAssociation.class)) {
                continue;
            }
            attributes.add("  " + visibility(field.getModifiers()) + " "
                    + typeName(field.getGenericType()) + " " + field.getName());
        }

        List<String> operations = new ArrayList<>();
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.isSynthetic()) {
                continue;
            }
            operations.add("  " + visibility(constructor.getModifiers()) + " "
                    + type.getSimpleName() + "(" + parameters(constructor.getParameters()) + ")");
        }

        List<Method> methods = new ArrayList<>(Arrays.asList(type.getDeclaredMethods()));
        methods.removeIf(method -> method.isSynthetic()
                || method.isBridge()
                || Modifier.isStatic(method.getModifiers())
                || Modifier.isPrivate(method.getModifiers())
                || (!Modifier.isPublic(method.getModifiers())
                    && !Modifier.isProtected(method.getModifiers()))
                || method.isAnnotationPresent(UmlIgnore.class)
                || isObjectMethod(method));
        methods.sort(Comparator
                .comparing((Method method) -> isAccessor(method.getName()))
                .thenComparing(Method::getName)
                .thenComparingInt(method -> method.getParameterCount()));

        for (Method method : methods) {
            operations.add("  " + visibility(method.getModifiers()) + " "
                    + method.getName() + "(" + parameters(method.getParameters()) + ") : "
                    + typeName(method.getGenericReturnType()));
        }

        out.append(String.join("\n", attributes));
        if (!attributes.isEmpty() && !operations.isEmpty()) {
            out.append("\n  --");
        }
        if (!operations.isEmpty()) {
            out.append('\n').append(String.join("\n", operations));
        }
        out.append("\n}\n\n");
    }

    private static void appendAssociation(StringBuilder out, Class<?> type) {
        for (Field field : type.getDeclaredFields()) {
            UmlAssociation association = field.getAnnotation(UmlAssociation.class);
            if (association == null) {
                continue;
            }
            Class<?> target = field.getType();
            if (Iterable.class.isAssignableFrom(target)) {
                target = genericArgument(field);
            }
            String symbol = switch (association.kind()) {
                case COMPOSITION -> "*--";
                case AGGREGATION -> "o--";
                case ASSOCIATION -> "--";
            };
            String role = association.role().isBlank() ? field.getName() : association.role();
            out.append(type.getSimpleName()).append(" \"")
                    .append(association.multiplicity()).append("\" ")
                    .append(symbol).append(" \"")
                    .append(association.targetMultiplicity()).append("\" ")
                    .append(target.getSimpleName()).append(" : ").append(role).append('\n');
        }
    }

    private static void appendInheritance(StringBuilder out, Class<?> type) {
        Class<?> superclass = type.getSuperclass();
        if (superclass != null && superclass != Object.class && isModelClass(superclass)) {
            out.append(superclass.getSimpleName()).append(" <|-- ")
                    .append(type.getSimpleName()).append('\n');
        }
    }

    private static void appendAssociationClass(StringBuilder out, Class<?> type) {
        UmlAssociationClass associationClass = type.getAnnotation(UmlAssociationClass.class);
        if (associationClass == null) {
            return;
        }
        out.append(associationClass.left().getSimpleName()).append(" \"")
                .append(associationClass.leftMultiplicity()).append("\" -- \"")
                .append(associationClass.rightMultiplicity()).append("\" ")
                .append(associationClass.right().getSimpleName()).append(" : ")
                .append(associationClass.role()).append('\n');
        out.append("(").append(associationClass.left().getSimpleName()).append(", ")
                .append(associationClass.right().getSimpleName()).append(") .. ")
                .append(type.getSimpleName()).append('\n');
    }

    private static boolean isModelClass(Class<?> type) {
        return Arrays.asList(MODEL_CLASSES).contains(type);
    }

    private static Class<?> genericArgument(Field field) {
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType parameterizedType) {
            Type argument = parameterizedType.getActualTypeArguments()[0];
            if (argument instanceof Class<?> clazz) {
                return clazz;
            }
        }
        return Object.class;
    }

    private static boolean isObjectMethod(Method method) {
        return switch (method.getName()) {
            case "equals", "hashCode", "toString", "getClass", "wait", "notify", "notifyAll" -> true;
            default -> false;
        };
    }

    private static boolean isAccessor(String name) {
        return name.matches("(get|set|is)[A-Z].*");
    }

    private static String visibility(int modifiers) {
        if (Modifier.isPublic(modifiers)) {
            return "+";
        }
        if (Modifier.isProtected(modifiers)) {
            return "#";
        }
        if (Modifier.isPrivate(modifiers)) {
            return "-";
        }
        return "~";
    }

    private static String parameters(Parameter[] parameters) {
        List<String> result = new ArrayList<>();
        for (Parameter parameter : parameters) {
            result.add(parameter.getName() + " : " + typeName(parameter.getParameterizedType()));
        }
        return String.join(", ", result);
    }

    private static String typeName(Type type) {
        if (type instanceof Class<?> clazz) {
            if (clazz.isArray()) {
                return typeName(clazz.getComponentType()) + "[]";
            }
            return clazz.getSimpleName();
        }
        if (type instanceof ParameterizedType parameterizedType) {
            StringBuilder result = new StringBuilder(typeName(parameterizedType.getRawType()));
            result.append('<');
            Type[] arguments = parameterizedType.getActualTypeArguments();
            for (int i = 0; i < arguments.length; i++) {
                if (i > 0) {
                    result.append(", ");
                }
                result.append(typeName(arguments[i]));
            }
            return result.append('>').toString();
        }
        return type.getTypeName();
    }
}
