package com.xdj.myproject.bean;

import java.util.ArrayList;

public class ArrayListTest01 {
    public static void main(String[] args) {

        ArrayList<Student> array=new ArrayList<>();
        Student s1=new Student("林清霞",30,new Student.Address(1,"shenzhen"));
        Student s2=new Student("张曼玉",32,new Student.Address(2,"guangzhou"));
        Student s3=new Student("张三风",50,new Student.Address(3,"jiangxi"));
        s3.setName("柯善桂");
        array.add(s1);
        array.add(s2);
        array.add(s3);
        Student s4= (Student) s1.clone();
        s1.setAddress(11,"jiujiang");
        for(int i=0;i<array.size();i++){
            Student ss = array.get(i);
            System.out.println(ss.getName()+","+ss.getAge()+","+ss.getAddress());
        }
        System.out.println("s4:" + s4.toString());
    }
}
