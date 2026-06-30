package api;

import db.Personnel;
import db.User;
import db.Visitor;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;

@ApplicationScoped
public class DatabaseSeeder {

    @Transactional
    void onStart(@Observes StartupEvent ev) {
        // no data check
        if (User.count() > 0) {
            return;
        }

        System.out.println("Veritabanı boş, örnek veriler yükleniyor...");

        // user block
        User admin = new User();
        admin.username = "admin";
        admin.password = "1234";
        admin.role = "ADMIN";
        admin.persist();

        User recept = new User();
        recept.username = "recept";
        recept.password = "1234";
        recept.role = "RECEPT";
        recept.persist();

        // personnel block
        Personnel ahmet = new Personnel();
        ahmet.fullName = "Ahmet Demir";
        ahmet.department = "Yazılım";
        ahmet.title = "Uzman";
        ahmet.email = "ahmet.demir@example.com";
        ahmet.persist();

        Personnel mehmet = new Personnel();
        mehmet.fullName = "Mehmet Can";
        mehmet.department = "İK";
        mehmet.title = "Direktör";
        mehmet.email = "mehmet.can@example.com";
        mehmet.persist();

        Personnel selin = new Personnel();
        selin.fullName = "Selin Ak";
        selin.department = "Pazarlama";
        selin.title = "Uzman";
        selin.email = "selin.ak@example.com";
        selin.persist();

        // vistor block
        Visitor ali = new Visitor();
        ali.fullName = "Ali Yılmaz";
        ali.host = ahmet;
        ali.entryTime = LocalDateTime.now().minusMinutes(15);
        ali.isInside = true;
        ali.persist();

        Visitor ayse = new Visitor();
        ayse.fullName = "Ayşe Nur";
        ayse.host = mehmet;
        ayse.entryTime = LocalDateTime.now().minusMinutes(5);
        ayse.isInside = true;
        ayse.persist();

        System.out.println("Örnek veriler başarıyla eklendi!");
    }
}