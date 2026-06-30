package db;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "visitors")
public class Visitor extends PanacheEntity {

    @Column(name = "full_name")
    public String fullName;

    // Foreign Key (host_id) Personnel
    @ManyToOne
    @JoinColumn(name = "host_id")
    public Personnel host;

    @Column(name = "entry_time")
    public LocalDateTime entryTime;

    @Column(name = "exit_time")
    public LocalDateTime exitTime;

    @Column(name = "is_inside")
    public boolean isInside;

    public String toString()
    {
        return "Personnel" + "\n" +
                "Name: " + fullName + "\n" +
                "Host ID: " + host + "\n" +
                "Entry" + entryTime + "\n" +
                "Exit: " + exitTime + "\n" +
                "is Inside?" + isInside + "\n" ;
    }
}
