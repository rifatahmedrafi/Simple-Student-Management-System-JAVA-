class Student extends Person {
    private String dept;

    public Student(int id, String name, int age, String dept) {
        super(id, name, age);
        this.dept = dept;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    @Override
    public void displayInfo() {
        System.out.println("Type: Student");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Department: " + dept);
        System.out.println("-------------------------");
    }
}
