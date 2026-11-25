package fileio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 练习：序列化与反序列化（IO 流笔记第二篇 §10-§13）。
 * <p>
 * 三个要点：
 * 1. 类要实现 Serializable 才能被序列化，否则抛 NotSerializableException；
 * 2. transient 字段不参与序列化（反序列化后是默认值），适合密码等敏感信息；
 * 3. serialVersionUID 要显式写死，否则类一改（加字段）老数据就反序列化失败。
 */
public class SerializationDemo {

    /** 练习目录。 */
    private static final String DIR = "/tmp/iotest/serialize";

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        File dir = new File(DIR);
        dir.mkdirs();

        singleObject(dir);
        multipleObjects(dir);
        wholeList(dir);
    }

    /** 单个对象：写一个、读一个。 */
    private static void singleObject(File dir) throws IOException, ClassNotFoundException {
        File file = new File(dir, "person.dat");
        Person zhang = new Person("张三", 25, "secret");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(zhang);
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            // readObject 返回 Object，需要强转
            Person read = (Person) ois.readObject();
            System.out.println("① 单个对象反序列化: " + read);
            System.out.println("   文件大小: " + file.length() + " 字节");
            System.out.println("   注意 password 是 null —— 被 transient 排除了\n");
        }
    }

    /** 多个对象：writeObject 会追加，读取时必须按写入顺序读。 */
    private static void multipleObjects(File dir) throws IOException, ClassNotFoundException {
        File file = new File(dir, "list.dat");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new Person("A", 1, "x"));
            oos.writeObject(new Person("B", 2, "y"));
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            System.out.println("② 多个对象逐个读:");
            System.out.println("   读出1: " + ois.readObject());
            System.out.println("   读出2: " + ois.readObject());
        }
        System.out.println();
    }

    /** 数据量大时：把对象放进集合，整体序列化（比逐个写更清晰）。 */
    @SuppressWarnings("unchecked")
    private static void wholeList(File dir) throws IOException, ClassNotFoundException {
        File file = new File(dir, "persons.dat");

        List<Person> persons = new ArrayList<>();
        persons.add(new Person("甲", 10, "p1"));
        persons.add(new Person("乙", 20, "p2"));

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(persons);          // 一次写整个 List
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            // List 本身也是 Serializable，整体读写
            List<Person> read = (List<Person>) ois.readObject();
            System.out.println("③ 整个集合反序列化:");
            for (Person p : read) {
                System.out.println("   " + p);
            }
        }
    }

    /** 可序列化的实体类：serialVersionUID + transient 演示。 */
    static class Person implements Serializable {

        /** 版本号：显式写死，避免类改动后老数据读不出来。 */
        private static final long serialVersionUID = 1L;

        private final String name;
        private final int age;

        /** transient：不参与序列化，反序列化后为 null。 */
        private final transient String password;

        Person(String name, int age, String password) {
            this.name = name;
            this.age = age;
            this.password = password;
        }

        @Override
        public String toString() {
            return name + ":" + age + " password=" + password;
        }
    }
}
