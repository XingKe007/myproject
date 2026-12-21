package com.xdj.myproject.bean;
public class Student implements Cloneable{
    private String name;
    private  int age;
    private Address address;

    @Override
    public Object clone() {
        try {
            Student clone = (Student) super.clone();
            clone.address= (Address) this.address.clone();
            // TODO: copy mutable state here, so the clone can't change the internals of the original
            return clone;
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            throw new AssertionError();
        }
    }


        static class Address implements Cloneable{
        int id;
        String describe;
        public Address() {
        }

        public Address(int id, String describe) {
            this.id = id;
            this.describe = describe;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getDescribe() {
            return describe;
        }

        public void setDescribe(String describe) {
            this.describe = describe;
        }

        @Override
        public Address clone() {
            try {
                Address clone = (Address) super.clone();
                // TODO: copy mutable state here, so the clone can't change the internals of the original
                return clone;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError();
            }
        }
    }
    public Student() {
    }
    public Student(String name, int age,Address address) {
        this.name=name;
        this.age=age;
        this.address=address;
    }
    public void setName(String name){
        this.name=name;
    }
    public String getName(){
        return name;
    }
    public void setAge(int age){
        this.age=age;
    }
    public int getAge(){
        return age;
    }


    public String getAddress() {
        return address.getDescribe();
    }

    public int getId() {
        return address.getId();
    }

    public void setAddress(int i,String ss) {
        this.address.setId(i);
        this.address.setDescribe(ss);
    }

    @Override
    public String toString() {
        return "Student{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", address=" + address.getId()+","+address.getDescribe() +
                '}';
    }

}
