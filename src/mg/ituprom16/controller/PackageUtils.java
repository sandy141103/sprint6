package mg.ituprom16.controller;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import mg.ituprom16.annotation.Get;
import mg.ituprom16.annotation.Match;
import mg.ituprom16.utils.Mapping;

public class PackageUtils {

    public static List<Class<?>> getAllClasses(String packageSource) throws Exception {
        File classpathDirectory = new File(packageSource);
        File[] listeFiles = classpathDirectory.listFiles();
        String namePackage = (packageSource.split("classes/")[1]).replace("/", ".");
        List<Class<?>> toReturn = new ArrayList<>();
        if (classpathDirectory.exists()) {
            for (File file : listeFiles) {
                if (file.isFile() && file.getName().endsWith(".class")) {
                    String className = file.getName().substring(0, file.getName().length() - 6);
                    Class<?> clazz = Class.forName(namePackage + className);
                    toReturn.add(clazz);
                }
            }
        }
        return toReturn;
    }

    public static List<Class<?>> getClassesByAnnotation(String packageSource, Class<? extends Annotation> annotationClass)
            throws Exception {
        List<Class<?>> toReturn = new ArrayList<>();
        List<Class<?>> allClasses = getAllClasses(packageSource);
        for (Class<?> tempoClass : allClasses) {
            if (tempoClass.isAnnotationPresent(annotationClass)) {
                toReturn.add(tempoClass);
            }
        }
        return toReturn;
    }

    public static void scan_url(Class<?> annotedClass, HashMap<String, Mapping> map, String key) throws Exception {
        Method[] methods = annotedClass.getDeclaredMethods();
        for (Method method : methods) {
            if (method.isAnnotationPresent(Get.class)) {
                Get annotation = method.getAnnotation(Get.class);
                if (map.containsKey(annotation.url())) {
                    throw new Exception("TOO MUCH CONTROLLER FOUND");
                }
                if (annotation.url().compareTo(key) == 0) {
                    map.put(annotation.url(), new Mapping(annotedClass.getName(), method.getName()));
                }
            }
        }
    }

    public static void scan_all_url(List<Class<?>> listClasses, HashMap<String, Mapping> map, String key)
            throws Exception {
        for (Class<?> clazz : listClasses) {
            scan_url(clazz, map, key);
        }
    }

    public static Method get_method_annoted(Class<?> myClass, String key) {
        Method[] listeMethods = myClass.getDeclaredMethods();
        for (Method method : listeMethods) {
            if (method.isAnnotationPresent(Get.class)) {
                Get annotation = method.getAnnotation(Get.class);
                if (annotation.url().compareTo(key) == 0) {
                    return method;
                }
            }
        }
        return null;
    }

    public static Vector<String> get_params_vector(Map<String, String> map) {
        Set<String> keys = map.keySet();
        Vector<String> toReturn = new Vector<>();
        for (String key : keys) {
            toReturn.add(key);
        }
        return toReturn;
    }

    public static Object invokeMethodObject(Mapping myMap, String cheminRessource, Map<String, String> parameters)
            throws Exception {
        Class<?> myClass = Class.forName(myMap.getClassName());
        Method methodToUse = get_method_annoted(myClass, FrontController.getTheGet(cheminRessource));
        Object myObject = myClass.getDeclaredConstructor().newInstance();

        Parameter[] methodParams = methodToUse.getParameters();
        Object[] methodAttributes = new Object[parameters.size()];
        int count = 0;
        for (Parameter param : methodParams) {
            if (param.isAnnotationPresent(Match.class)) {
                Match annotation = param.getAnnotation(Match.class);
                methodAttributes[count] = parameters.get(annotation.param());
                count++;
            } else if (parameters.containsKey(param.getName())) {
                methodAttributes[count] = parameters.get(param.getName());
                count++;
            }
        }

        return methodToUse.invoke(myObject, methodAttributes);
    }
}
