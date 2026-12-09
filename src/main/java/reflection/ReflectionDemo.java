package reflection;

import java.lang.reflect.Field;

public class ReflectionDemo {
    static class Student {
        private String name;
    }

    public static void main(String[] args) throws Exception {
        Class<?> c = Student.class;

        // 1. 必须用 getDeclaredFields() 才能拿到 private 的 name
        Field[] allFields = c.getDeclaredFields();

        // 2. 遍历数组，逐个打印字段名和类型
        for (Field f : allFields) {
            System.out.println("字段: " + f.getName() + ", 类型: " + f.getType().getSimpleName());
        }

    }
}
