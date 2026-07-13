package db;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User extends PanacheEntity {

    public String username;
    public String fullName;
    public String password;
    public String role; // e.g., "ADMIN" or "RECEPT"

    public String toString()
    {
        return "Personnel" + "\n" +
                "Name" + fullName + "\n" +
                "User Name: " + username + "\n" +
                "Role: " + role + "\n" ;

    }
}