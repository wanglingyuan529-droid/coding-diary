package oop.abstraction.demo1;

/**
 * 抽象类多态演示：父类引用指向子类对象，调用的是子类重写后的方法。
 */
public class AbstractDemo1Test {

    public static void main(String[] args) {
        Frog f = new Frog();
        f.setName("青蛙");
        f.setAge(2);
        f.eat();
        f.drink();

        Dog d = new Dog();
        d.setAge(2);
        d.setName("大黄");
        d.eat();
        d.drink();

        Sheep s = new Sheep();
        s.setAge(3);
        s.setName("喜羊羊");
        s.eat();
        s.drink();
    }
}
