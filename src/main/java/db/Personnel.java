package db;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "personnel")
public class Personnel extends PanacheEntity {

    @Column(name = "full_name")
    public String fullName;
    public String department;
    public String title;
    public String email;

    public String toString()
    {
        return "Personnel" + "\n" +
                "Name: " + fullName + "\n" +
                "Department: " + department + "\n" +
                "Title: " + title + "\n" +
                "Email: " + email + "\n" ;
    }
}